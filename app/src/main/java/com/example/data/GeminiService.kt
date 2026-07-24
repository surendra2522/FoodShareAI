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
    val prediction: String,
    val confidence: Double,
    val explanation: String,
    val suggestedAction: String,
    val predictedSurplusMeals: Int,
    val surplusPercentage: Int,
    val recommendation: String
)

data class FreshnessResult(
    val status: String, // "Fresh", "Medium Risk", "Expired"
    val confidence: Double,
    val explanation: String,
    val suggestedAction: String,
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

    fun isKeyValid(): Boolean {
        return apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY" && !apiKey.startsWith("YOUR_")
    }

    suspend fun getSurplusPrediction(eventType: String, expectedGuests: Int): PredictionResult = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            throw Exception("Google Gemini API is unavailable: API key is missing or invalid. Please configure your GEMINI_API_KEY inside the AI Studio Secrets panel.")
        }

        val prompt = """
            You are an expert food waste reduction algorithm. Predict surplus food for:
            Event Type: $eventType
            Expected Guests: $expectedGuests
            
            Respond STRICTLY with a raw JSON object containing these keys:
            - "prediction" (string, summary e.g. "Over-preparation of staple foods by 15-20 portions expected")
            - "confidence" (double, e.g. 0.92 representing 92% confidence level)
            - "explanation" (string, detail on attendance curves and prep metrics)
            - "suggestedAction" (string, specific waste mitigation tactic)
            - "predictedSurplusMeals" (integer, expected count of surplus meals)
            - "surplusPercentage" (integer, expected percent leftover of total prepped food)
            Do not include any markdown formatting or comments.
        """.trimIndent()

        try {
            val responseText = makeApiCall(prompt)
            val cleanJson = responseText.replace("```json", "").replace("```", "").trim()
            val json = JSONObject(cleanJson)
            val pred = json.optString("prediction", "${(expectedGuests * 0.15).toInt()} meals leftover")
            val conf = json.optDouble("confidence", 0.90)
            val expl = json.optString("explanation", "Based on normal turnout curves for $eventType.")
            val action = json.optString("suggestedAction", "Portion buffet items into smaller plates to curb plate-waste.")
            val surplusVal = json.optInt("predictedSurplusMeals", (expectedGuests * 0.15).toInt())
            val percentVal = json.optInt("surplusPercentage", (conf * 100).toInt())
            
            PredictionResult(
                prediction = pred,
                confidence = conf,
                explanation = expl,
                suggestedAction = action,
                predictedSurplusMeals = surplusVal,
                surplusPercentage = percentVal,
                recommendation = "$pred | Explanation: $expl | Suggested Action: $action"
            )
        } catch (e: Exception) {
            Log.e("GeminiService", "Prediction failed", e)
            throw Exception("Surplus Prediction Model Failed: ${e.localizedMessage ?: "Network Timeout"}")
        }
    }

    suspend fun getFreshnessAnalysis(foodType: String): FreshnessResult = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            throw Exception("Google Gemini API is unavailable: API key is missing or invalid. Please configure your GEMINI_API_KEY inside the AI Studio Secrets panel.")
        }

        val prompt = """
            Analyze food decay risk / freshness parameters for:
            Food Category: $foodType
            
            Respond STRICTLY with a raw JSON object containing:
            - "status" (string, choose exactly one: "Fresh", "Medium Risk", "Expired")
            - "confidence" (double, e.g. 0.95 representing 95% confidence level)
            - "explanation" (string, detailed biochemical safety audit context)
            - "suggestedAction" (string, standard refrigeration or container lock rules)
            - "freshnessPercentage" (integer, between 0 and 100)
            Do not include any markdown formatting or comments.
        """.trimIndent()

        try {
            val responseText = makeApiCall(prompt)
            val cleanJson = responseText.replace("```json", "").replace("```", "").trim()
            val json = JSONObject(cleanJson)
            FreshnessResult(
                status = json.optString("status", "Fresh"),
                confidence = json.optDouble("confidence", 0.95),
                explanation = json.optString("explanation", "The item has strong preservation integrity when refrigerated."),
                suggestedAction = json.optString("suggestedAction", "Store at < 5°C and transport via coolbox."),
                freshnessPercentage = json.optInt("freshnessPercentage", 90)
            )
        } catch (e: Exception) {
            Log.e("GeminiService", "Freshness detection failed", e)
            throw Exception("Freshness Analysis Model Failed: ${e.localizedMessage ?: "Network Timeout"}")
        }
    }

    suspend fun getDonationSummary(
        eventName: String,
        foodCategory: String,
        surplusMeals: Int,
        freshness: String,
        location: String
    ): String = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            throw Exception("Google Gemini API is unavailable: API key is missing or invalid. Please configure your GEMINI_API_KEY inside the AI Studio Secrets panel.")
        }

        val prompt = """
            Create a professional, highly polished 2-sentence summary of the following donation listing:
            Event/Donation Name: $eventName
            Food Category: $foodCategory
            Expected Surplus: $surplusMeals portions
            Certified Freshness: $freshness
            Location: $location
            
            Keep the tone warm, respectful, and focused on redistribution impact.
        """.trimIndent()

        try {
            makeApiCall(prompt)
        } catch (e: Exception) {
            throw Exception("Donation Summary generation failed: ${e.localizedMessage}")
        }
    }

    suspend fun getAiRecommendations(
        eventType: String,
        foodCategory: String,
        expectedGuests: Int
    ): String = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            throw Exception("Google Gemini API is unavailable: API key is missing or invalid. Please configure your GEMINI_API_KEY inside the AI Studio Secrets panel.")
        }

        val prompt = """
            Give 3 custom expert recommendation bullet points for managing food waste or donation packaging, specifically tailored for:
            Event Type: $eventType
            Food Category: $foodCategory
            Guests Attending: $expectedGuests
            
            Keep points concise, practical, and action-oriented.
        """.trimIndent()

        try {
            makeApiCall(prompt)
        } catch (e: Exception) {
            throw Exception("AI Recommendations generation failed: ${e.localizedMessage}")
        }
    }

    suspend fun getChatbotResponse(history: List<Pair<String, Boolean>>, message: String): String = withContext(Dispatchers.IO) {
        if (!isKeyValid()) {
            throw Exception("Google Gemini API is unavailable: API key is missing or invalid. Please configure your GEMINI_API_KEY inside the AI Studio Secrets panel.")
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
            
            for (turn in history) {
                val turnObj = JSONObject()
                val partsArray = JSONArray()
                val partObj = JSONObject().put("text", turn.first)
                partsArray.put(partObj)
                turnObj.put("role", if (turn.second) "user" else "model")
                turnObj.put("parts", partsArray)
                contentsArray.put(turnObj)
            }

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
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("Unsuccessful response: ${response.code} ${response.message}")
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
            throw Exception("Chat Assistant Connection Failed: ${e.localizedMessage}")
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
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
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
}
