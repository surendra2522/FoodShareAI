package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class PredictionResult(
    val predictedSurplusMeals: Int,
    val surplusPercentage: Int,
    val recommendation: String
)

data class FreshnessResult(
    val status: String, // "Fresh", "Medium Risk", "Expired"
    val confidence: Double,
    val freshnessPercentage: Int
)

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiKey: String = try {
        BuildConfig.GEMINI_API_KEY
    } catch (e: Exception) {
        "MY_GEMINI_API_KEY"
    }

    private fun isKeyValid(): Boolean {
        return apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY" && !apiKey.startsWith("YOUR_")
    }

    suspend fun getSurplusPrediction(eventType: String, expectedGuests: Int): PredictionResult = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            return@withContext getSimulatedSurplusPrediction(eventType, expectedGuests)
        }

        val prompt = """
            You are an expert food waste reduction algorithm. Predict surplus food for:
            Event Type: $eventType
            Expected Guests: $expectedGuests
            
            Respond STRICTLY with a raw JSON object containing these keys:
            - "predictedSurplusMeals" (integer)
            - "surplusPercentage" (integer, 0 to 100)
            - "recommendation" (string, expert tips on how to portion food at $eventType to avoid waste, and recommend redistribution details).
            Do not include any markdown framing.
        """.trimIndent()

        try {
            val responseText = makeApiCall(prompt)
            val cleanJson = responseText.replace("```json", "").replace("```", "").trim()
            val json = JSONObject(cleanJson)
            PredictionResult(
                predictedSurplusMeals = json.optInt("predictedSurplusMeals", (expectedGuests * 0.15).toInt()),
                surplusPercentage = json.optInt("surplusPercentage", 15),
                recommendation = json.optString("recommendation", "Consider buffet monitoring every 30 minutes.")
            )
        } catch (e: Exception) {
            Log.e("GeminiService", "Prediction failed, fallback active", e)
            getSimulatedSurplusPrediction(eventType, expectedGuests)
        }
    }

    suspend fun getFreshnessAnalysis(foodType: String): FreshnessResult = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            return@withContext getSimulatedFreshnessAnalysis(foodType)
        }

        val prompt = """
            Analyze food decay risk / freshness for:
            Food Category: $foodType
            
            Respond STRICTLY with a raw JSON object containing:
            - "status" (string, choose exactly one: "Fresh", "Medium Risk", "Expired")
            - "confidence" (double between 0.0 and 1.0)
            - "freshnessPercentage" (integer, 0 to 100)
            Do not include any markdown formatting.
        """.trimIndent()

        try {
            val responseText = makeApiCall(prompt)
            val cleanJson = responseText.replace("```json", "").replace("```", "").trim()
            val json = JSONObject(cleanJson)
            FreshnessResult(
                status = json.optString("status", "Medium Risk"),
                confidence = json.optDouble("confidence", 0.85),
                freshnessPercentage = json.optInt("freshnessPercentage", 75)
            )
        } catch (e: Exception) {
            Log.e("GeminiService", "Freshness detection failed, fallback active", e)
            getSimulatedFreshnessAnalysis(foodType)
        }
    }

    suspend fun getChatbotResponse(history: List<Pair<String, Boolean>>, message: String): String = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            return@withContext getSimulatedChatbotResponse(message)
        }

        val systemPrompt = """
            You are the FoodShare AI Smart Assistant. You specialize in:
            - Giving guidance to food donors (restaurants, corporate parties, weddings)
            - Outlining food safety regulations and redistribution best practices
            - Helping NGOs collect, transport, and distribute surplus food safely
            - Answering questions about surplus prediction and freshness indicators
            Keep answers helpful, encouraging, and detailed but scannable.
        """.trimIndent()

        try {
            val contentsArray = JSONArray()
            
            // System instruction inside request or prepended to structure
            for (turn in history) {
                val turnObj = JSONObject()
                val partsArray = JSONArray()
                val partObj = JSONObject().put("text", turn.first)
                partsArray.put(partObj)
                turnObj.put("role", if (turn.second) "user" else "model")
                turnObj.put("parts", partsArray)
                contentsArray.put(turnObj)
            }

            // Append current message
            val currentTurn = JSONObject()
            val partsArray = JSONArray()
            partsArray.put(JSONObject().put("text", message))
            currentTurn.put("role", "user")
            currentTurn.put("parts", partsArray)
            contentsArray.put(currentTurn)

            val requestJson = JSONObject().apply {
                put("contents", contentsArray)
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("Unsuccessful: ${response.code} ${response.message}")
                }
                val bodyText = response.body?.string() ?: throw Exception("Empty body")
                val jsonRes = JSONObject(bodyText)
                val candidates = jsonRes.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val responseContent = firstCandidate.getJSONObject("content")
                val responseParts = responseContent.getJSONArray("parts")
                responseParts.getJSONObject(0).getString("text")
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Chat API call failed", e)
            "Error: could not connect to Gemini API. Falling back to assistant prediction: ${getSimulatedChatbotResponse(message)}"
        }
    }

    private fun makeApiCall(prompt: String): String {
        val requestJson = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    }
                    put("parts", partsArray)
                }
                put(contentObj)
            }
            put("contents", contentsArray)
        }

        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("API Failed with HTTP code ${response.code}")
            }
            val bodyText = response.body?.string() ?: throw Exception("Empty response body")
            val jsonRes = JSONObject(bodyText)
            val candidates = jsonRes.getJSONArray("candidates")
            val content = candidates.getJSONObject(0).getJSONObject("content")
            val parts = content.getJSONArray("parts")
            return parts.getJSONObject(0).getString("text")
        }
    }

    // --- High Fidelity Simulations for demo when API key is missing ---

    private fun getSimulatedSurplusPrediction(eventType: String, expectedGuests: Int): PredictionResult {
        val standardPortionRatio = when (eventType.lowercase()) {
            "wedding" -> 0.28
            "party" -> 0.22
            "restaurant" -> 0.14
            "corporate event" -> 0.18
            "hostel" -> 0.12
            else -> 0.15
        }
        val predictedMeals = (expectedGuests * standardPortionRatio).toInt()
        val percentage = (standardPortionRatio * 100).toInt()
        val recommendation = when (eventType.lowercase()) {
            "wedding" -> "⚡ High waste risk! Wedded events typically over-prepare desserts and main entrees by 25%. We recommend deploying a buffet temperature controller, and notifying NGOs 2 hours before the session ends."
            "party" -> "🎉 Moderate waste risk. Appetizers are often left over. Portion cookies or finger foods rather than styling heavy boards."
            "restaurant" -> "🍽️ Low-to-medium waste risk. Regular customer flow is predictable, but weekend dinner rushes see high prep surplus. Switch to custom single-use boxes for easy takeout."
            "corporate event" -> "💼 Corporate catering often sees a 20% no-show rate. Suggest packaging lunchboxes individually so that unclaimed meals can immediately shift to clean cold storage."
            else -> "🌾 Standard waste risk. Suggest tracking plate waste for a week to portion staple sides correctly."
        }
        return PredictionResult(predictedMeals, percentage, recommendation)
    }

    private fun getSimulatedFreshnessAnalysis(foodType: String): FreshnessResult {
        return when (foodType.lowercase()) {
            "cooked meals", "rice", "curry" -> FreshnessResult("Medium Risk", 0.92, 75)
            "vegetables & fruits", "salads" -> FreshnessResult("Fresh", 0.88, 90)
            "bakery", "breads", "cakes" -> FreshnessResult("Fresh", 0.95, 95)
            "dairy", "milk", "cheese" -> FreshnessResult("Expired", 0.78, 20)
            else -> FreshnessResult("Fresh", 0.85, 80)
        }
    }

    private fun getSimulatedChatbotResponse(message: String): String {
        val msg = message.lowercase()
        return when {
            msg.contains("hi") || msg.contains("hello") || msg.contains("hey") -> {
                "Hello there! I am your FoodShare AI assistant. 🌟 How can I help you today? I can guide you on donating surplus food, help you with freshness detection, predict surplus metrics, or give you food safety advice."
            }
            msg.contains("safety") || msg.contains("spoil") || msg.contains("fresh") -> {
                "⚠️ **Food Safety Guidelines**:\n\n1. **The 2-Hour Rule**: Keep cooked surplus food out of the danger zone (40°F - 140°F) for no more than 2 hours.\n2. **Clean Packaging**: Always use food-grade, leak-proof aluminum container packs.\n3. **Labeling**: Mark each donation with the preparation date and category to ensure safe distribution."
            }
            msg.contains("donor") || msg.contains("how to donate") || msg.contains("create") -> {
                "✍️ **How to Donate Surplus Food**:\n\n1. In your dashboard, click **'Create Donation'**.\n2. Fill in the title, expected surplus, and expiration timing.\n3. Upload an optional food photo for freshness verification.\n4. NGOs nearby will receive a real-time notification to schedule a quick pickup!"
            }
            msg.contains("ngo") || msg.contains("accept") || msg.contains("pickup") -> {
                "🤝 **NGO Operations guide**:\n\nIf you are logged in as an NGO user, you'll see a map and list of **'Available Donations'**.\nSimply click on an item, click **'Accept Donation'**, track the progress, and mark it **'Collected'** once you complete the pickup!"
            }
            msg.contains("surplus") || msg.contains("predict") -> {
                "📈 **AI Surplus Prediction**:\n\nOur system predicts surplus food by analyzing past event profiles. Weddings and corporate lunches usually over-cater by 18-35%. You can input expected guest counts to preview the waste forecast and manage portions accordingly."
            }
            else -> {
                "I appreciate your question! Real-time redistribution systems like **FoodShare AI** save tons of precious meal supplies from landfills. Did you know that every saved meal offsets roughly **2.5 kg of CO2**? Let's reduce food waste together! Is there anything specific from that list I can explain?"
            }
        }
    }
}
