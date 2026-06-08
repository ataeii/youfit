# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve line number information for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Remove debug logs but keep warnings and errors
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Keep data classes used for JSON parsing
-keep class com.hadi.youfit.UserStats { *; }
-keep class com.hadi.youfit.WeeklyPlan { *; }
-keep class com.hadi.youfit.Week { *; }
-keep class com.hadi.youfit.Day { *; }
-keep class com.hadi.youfit.Exercise { *; }
-keep class com.hadi.youfit.WorkoutPlan { *; }

# Keep SMS.ir network models (Retrofit+Gson need generic type info in release builds)
-keep class com.hadi.youfit.network.** { *; }
-keepattributes InnerClasses
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# OkHttp
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
-dontwarn javax.annotation.**

# Retrofit — full R8/AGP-8 rules (must be explicit; AAR consumer rules don't cover all R8 full-mode cases)
# R8 full mode sees no subtypes of Retrofit proxy interfaces and eliminates them — prevent that.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
# R8 full mode strips generic signatures from return types.
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowobfuscation,allowshrinking interface <1>
# Kotlin suspend functions compile to Continuation<? super T>; R8 full mode erases the generic
# to a raw Class, causing the ClassCastException in HttpServiceMethod.
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault, EnclosingMethod

# Keep Kotlin metadata for reflection
-keep class kotlin.Metadata { *; }

# Keep coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.** {
    volatile <fields>;
}

# Keep Jetpack Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep application class
-keep class com.hadi.youfit.MainActivity { *; }
-keep class com.hadi.youfit.WorkoutGenerator { *; }

# Keep all UI screens (Composables)
-keep class com.hadi.youfit.*Screen* { *; }

# General Android rules
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep custom views
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Firebase rules
# Keep all Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firebase Authentication
-keep class com.google.firebase.auth.** { *; }
-keepclassmembers class com.google.firebase.auth.** { *; }

# Firestore
-keep class com.google.firebase.firestore.** { *; }
-keepclassmembers class com.google.firebase.firestore.** { *; }
-keep class com.google.firestore.** { *; }

# Google Play Services
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Keep Firebase model classes (if we create any)
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName *;
}

# Prevent obfuscation of Firebase-related annotations
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# Keep Google Sign-In classes
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.common.api.** { *; }