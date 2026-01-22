const functions = require('firebase-functions');
const admin = require('firebase-admin');
const axios = require('axios');

admin.initializeApp();

// Configuration - In production, use Firebase environment config
// firebase functions:config:set smsir.api_key="YOUR_KEY" smsir.template_id="YOUR_TEMPLATE_ID"
const SMSIR_API_KEY = functions.config().smsir?.api_key || process.env.SMSIR_API_KEY;
const SMSIR_TEMPLATE_ID = functions.config().smsir?.template_id || process.env.SMSIR_TEMPLATE_ID;
const SMSIR_API_URL = 'https://api.sms.ir/v1/send/verify';

// OTP expiration time: 5 minutes
const OTP_EXPIRATION_MS = 5 * 60 * 1000;
const MAX_ATTEMPTS = 5;

/**
 * Generate a random 6-digit OTP code
 */
function generateOTP() {
    return Math.floor(100000 + Math.random() * 900000).toString();
}

/**
 * Send OTP via sms.ir
 * POST /sendOtp
 * Body: { phoneNumber: "09123456789" }
 */
exports.sendOtp = functions.https.onCall(async (data, context) => {
    const { phoneNumber } = data;

    // Validate phone number format (Iranian mobile)
    const phoneRegex = /^09\d{9}$/;
    if (!phoneNumber || !phoneRegex.test(phoneNumber)) {
        throw new functions.https.HttpsError(
            'invalid-argument',
            'شماره موبایل نامعتبر است. فرمت صحیح: 09123456789'
        );
    }

    try {
        // Generate OTP
        const otpCode = generateOTP();
        const expiresAt = Date.now() + OTP_EXPIRATION_MS;

        // Store OTP in Firestore
        await admin.firestore().collection('otpCodes').doc(phoneNumber).set({
            code: otpCode,
            expiresAt,
            attempts: 0,
            createdAt: Date.now(),
        });

        // Send SMS via sms.ir
        const response = await axios.post(
            SMSIR_API_URL,
            {
                mobile: phoneNumber.startsWith('0') ? phoneNumber.substring(1) : phoneNumber,
                templateId: parseInt(SMSIR_TEMPLATE_ID),
                parameters: [
                    {
                        name: 'Code',
                        value: otpCode,
                    },
                ],
            },
            {
                headers: {
                    'x-api-key': SMSIR_API_KEY,
                    'Content-Type': 'application/json',
                },
            }
        );

        console.log('SMS sent successfully:', response.data);

        if (response.data.status !== 1) {
            throw new Error(response.data.message || 'خطای نامشخص از سامانه پیامک');
        }

        return {
            success: true,
            message: 'کد تایید با موفقیت ارسال شد',
            expiresIn: OTP_EXPIRATION_MS / 1000, // seconds
        };
    } catch (error) {
        console.error('Error sending OTP:', error.response?.data || error.message);

        // Check if it's an sms.ir API error (status !== 1 caught above or http error)
        if (error.response || error.message) {
            throw new functions.https.HttpsError(
                'internal',
                `خطا در ارسال پیامک: ${error.response?.data?.message || error.message}`
            );
        }

        throw new functions.https.HttpsError(
            'internal',
            'خطا در ارسال کد تایید. لطفاً دوباره تلاش کنید.'
        );
    }
});

/**
 * Verify OTP and create custom token
 * POST /verifyOtp
 * Body: { phoneNumber: "09123456789", code: "123456" }
 */
exports.verifyOtp = functions.https.onCall(async (data, context) => {
    const { phoneNumber, code } = data;

    // Validate inputs
    const phoneRegex = /^09\d{9}$/;
    if (!phoneNumber || !phoneRegex.test(phoneNumber)) {
        throw new functions.https.HttpsError(
            'invalid-argument',
            'شماره موبایل نامعتبر است'
        );
    }

    if (!code || code.length !== 6) {
        throw new functions.https.HttpsError(
            'invalid-argument',
            'کد تایید باید ۶ رقم باشد'
        );
    }

    try {
        // Fetch OTP document
        const otpDoc = await admin.firestore().collection('otpCodes').doc(phoneNumber).get();

        if (!otpDoc.exists) {
            throw new functions.https.HttpsError(
                'not-found',
                'کد تاییدی برای این شماره یافت نشد. لطفاً ابتدا کد را درخواست کنید.'
            );
        }

        const otpData = otpDoc.data();

        // Check if expired
        const serviceAccount = admin.instanceId().app.options.credential?.accountId || 'unknown (default creds)';
        console.log(`Debug verifyOtp: ServiceAccount='${serviceAccount}'`);

        if (Date.now() > otpData.expiresAt) {
            await otpDoc.ref.delete();
            throw new functions.https.HttpsError(
                'deadline-exceeded',
                'کد تایید منقضی شده است. لطفاً کد جدید درخواست کنید.'
            );
        }

        // Check max attempts
        if (otpData.attempts >= MAX_ATTEMPTS) {
            await otpDoc.ref.delete();
            throw new functions.https.HttpsError(
                'resource-exhausted',
                'تعداد تلاش‌های مجاز تمام شده است. لطفاً کد جدید درخواست کنید.'
            );
        }

        // Verify code
        console.log(`Debug verifyOtp: Stored='${otpData.code}', Received='${code}'`);
        if (otpData.code !== code) {
            // Increment attempts
            await otpDoc.ref.update({
                attempts: admin.firestore.FieldValue.increment(1),
            });

            const remainingAttempts = MAX_ATTEMPTS - (otpData.attempts + 1);
            throw new functions.https.HttpsError(
                'permission-denied',
                `کد تایید اشتباه است. ${remainingAttempts} تلاش باقی مانده است.`
            );
        }

        // OTP is valid! Delete it
        await otpDoc.ref.delete();

        // Create or get user by phone number
        let userRecord;
        try {
            // Try to get existing user
            userRecord = await admin.auth().getUserByPhoneNumber(`+98${phoneNumber.substring(1)}`);
        } catch (error) {
            if (error.code === 'auth/user-not-found') {
                // Create new user
                userRecord = await admin.auth().createUser({
                    phoneNumber: `+98${phoneNumber.substring(1)}`,
                    displayName: phoneNumber, // Default display name, can be updated later
                });
            } else {
                throw error;
            }
        }

        // Create custom token
        const customToken = await admin.auth().createCustomToken(userRecord.uid);

        return {
            success: true,
            token: customToken,
            uid: userRecord.uid,
            message: 'ورود با موفقیت انجام شد',
        };
    } catch (error) {
        // If it's already an HttpsError, rethrow it
        if (error instanceof functions.https.HttpsError) {
            throw error;
        }

        console.error('Error verifying OTP:', error);
        throw new functions.https.HttpsError(
            'internal',
            'خطا در تایید کد. لطفاً دوباره تلاش کنید.'
        );
    }
});
