import Foundation

enum GeminiError: Error {
    case invalidURL
    case networkError(Error)
    case invalidResponse
    case apiError(String)
    case noCandidates
    case parsingError
}

class GeminiService {
    static let shared = GeminiService()
    
    // Cloudflare Worker URL from Android app
    private let workerUrl = "https://youfitproxy.ataeii.workers.dev"
    
    // Model Constants
    private let temperature = 0.7
    private let topK = 40
    private let topP = 0.95
    private let maxOutputTokens = 16384
    
    private init() {}
    
    func generateWorkout(profile: UserProfile) async throws -> [String: Any] {
        guard let url = URL(string: workerUrl) else {
            throw GeminiError.invalidURL
        }
        
        print("GeminiService: Generating workout for \(profile.name)")
        
        // 1. Construct the Prompt
        // 1. Construct the Prompt
        let equipment = profile.equipment.isEmpty ? "No Equipment (Bodyweight)" : profile.equipment.joined(separator: ", ")
        let injuries = profile.injuries.isEmpty ? "None" : profile.injuries
        
        let prompt = """
        You are a Persian fitness trainer. Create a workout plan in Farsi/Persian language.
        
        User Info:
        - Name: \(profile.name)
        - Gender: \(profile.gender), Age: \(profile.getAge()), Weight: \(profile.weightKg)kg, Height: \(profile.heightCm)cm
        - Goal: \(profile.primaryGoal)
        - Experience: \(profile.experience)
        - Days per week: \(profile.daysPerWeek)
        - Equipment Available: \(equipment)
        - Injuries/Limitations: \(injuries)
        
        CRITICAL INSTRUCTIONS:
        1. Adaptation: Strictly adapt exercises to the 'Equipment Available'. If 'No Equipment', do NOT use machines or dumbbells.
        2. Safety: If User has 'Injuries', avoid exercises that aggravate them.
        3. Language: Return ONLY valid JSON. NO explanations. NO greetings.
        4. Links: Use Aparat.com for video links whenever possible.
        
        Return exactly this structure with 1 week, 1 day, 5 exercises in Persian:
        
        {"name":"برنامه تمرینی","description":"توضیحات برنامه","targetAudience":"مخاطب هدف","weeks":[{"weekNumber":1,"days":[{"dayNumber":1,"dayName":"روز ۱","workouts":[{"name":"نام حرکت","nameEn":"Exercise Name","description":"توضیح حرکت","videoUrl":"","sets":3,"reps":"10","restSeconds":60,"commonMistakes":["اشتباه ۱"],"injuryWarnings":["هشدار ۱"]}]}]}]}
        """
        
        print("GeminiService: Prompt constructed")
        
        // 2. Build Request Body
        let requestBody: [String: Any] = [
            "contents": [
                [
                    "parts": [
                        ["text": prompt]
                    ]
                ]
            ],
            "generationConfig": [
                "temperature": temperature,
                "topK": topK,
                "topP": topP,
                "maxOutputTokens": maxOutputTokens
            ]
        ]
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.addValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONSerialization.data(withJSONObject: requestBody)
        
        // Custom Session with Long Timeout (60s) for slow networks
        // Using ephemeral configuration to avoid -1005 "Network connection lost" errors in Simulator
        let config = URLSessionConfiguration.ephemeral
        config.timeoutIntervalForRequest = 45 // 45s timeout
        config.timeoutIntervalForResource = 45
        config.waitsForConnectivity = false
        let session = URLSession(configuration: config)
        
        // 3. Execute Request with Retry Logic
        var lastError: Error?
        for attempt in 1...2 { // Max 2 attempts
            do {
                print("GeminiService: Sending request to \(workerUrl) (Attempt \(attempt)/3)...")
                let (data, response) = try await session.data(for: request)
                
                if let httpResponse = response as? HTTPURLResponse {
                    print("GeminiService: Response Code: \(httpResponse.statusCode)")
                }
                
                guard let httpResponse = response as? HTTPURLResponse, httpResponse.statusCode == 200 else {
                    let errorMsg = String(data: data, encoding: .utf8) ?? "Unknown Error"
                    print("GeminiService: API Error: \(errorMsg)")
                    throw GeminiError.apiError("Status: \((response as? HTTPURLResponse)?.statusCode ?? 0), Body: \(errorMsg)")
                }
                
                // 4. Parse Response
                let jsonResponse = try JSONSerialization.jsonObject(with: data) as? [String: Any]
                
                guard let candidates = jsonResponse?["candidates"] as? [[String: Any]],
                      let firstCandidate = candidates.first,
                      let content = firstCandidate["content"] as? [String: Any],
                      let parts = content["parts"] as? [[String: Any]],
                      let firstPart = parts.first,
                      let text = firstPart["text"] as? String else {
                    print("GeminiService: No candidates found in response")
                    throw GeminiError.noCandidates
                }
                
                print("GeminiService: Received candidate text. Length: \(text.count)")
                
                // 5. Clean and Parse JSON from Text
                let cleanJsonString = text
                    .replacingOccurrences(of: "```json", with: "")
                    .replacingOccurrences(of: "```", with: "")
                    .trimmingCharacters(in: .whitespacesAndNewlines)
                
                guard let jsonData = cleanJsonString.data(using: .utf8),
                      let workoutPlan = try JSONSerialization.jsonObject(with: jsonData) as? [String: Any] else {
                    print("GeminiService: JSON Parsing failed. Clean string: \(cleanJsonString)")
                    throw GeminiError.parsingError
                }
                
                print("GeminiService: Successfully parsed workout plan")
                return ["plan": workoutPlan, "timestamp": Date().timeIntervalSince1970]
                
            } catch {
                print("GeminiService: Attempt \(attempt) failed: \(error.localizedDescription)")
                lastError = error
                if attempt < 3 {
                    try await Task.sleep(nanoseconds: 2 * 1_000_000_000) // Wait 2s before retry
                }
            }
        }
        
        throw lastError ?? GeminiError.apiError("Failed after 3 attempts")
    }
}
