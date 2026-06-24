package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateAiResponse(
        prompt: String, 
        userRole: String, 
        campaigns: List<Campaign> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getMockResponse(prompt, userRole, campaigns)
        }

        val campaignContext = getCampaignContext(campaigns)
        val systemPrompt = getSystemPrompt(userRole, campaignContext)
        val escapedPrompt = escapeJson(prompt)
        val escapedSystemPrompt = escapeJson(systemPrompt)

        val jsonRequest = """
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "$escapedPrompt"
                    }
                  ]
                }
              ],
              "generationConfig": {
                "temperature": 0.7
              },
              "systemInstruction": {
                "parts": [
                  {
                    "text": "$escapedSystemPrompt"
                  }
                ]
              }
            }
        """.trimIndent()

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(jsonRequest.toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext getMockResponse(prompt, userRole, campaigns)
                }
                val bodyString = response.body?.string() ?: return@withContext getMockResponse(prompt, userRole, campaigns)
                val parsedText = extractTextFromGeminiJson(bodyString)
                parsedText ?: getMockResponse(prompt, userRole, campaigns)
            }
        } catch (e: Exception) {
            getMockResponse(prompt, userRole, campaigns)
        }
    }

    private fun escapeJson(input: String): String {
        return input.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    private fun extractTextFromGeminiJson(json: String): String? {
        try {
            val candidateIndex = json.indexOf("\"candidates\"")
            if (candidateIndex == -1) return null
            
            val contentIndex = json.indexOf("\"content\"", candidateIndex)
            if (contentIndex == -1) return null

            val partsIndex = json.indexOf("\"parts\"", contentIndex)
            if (partsIndex == -1) return null

            val textKeyIndex = json.indexOf("\"text\"", partsIndex)
            if (textKeyIndex == -1) return null

            val colonIndex = json.indexOf(":", textKeyIndex)
            if (colonIndex == -1) return null

            val startQuote = json.indexOf("\"", colonIndex)
            if (startQuote == -1) return null

            var endQuote = startQuote + 1
            while (endQuote < json.length) {
                if (json[endQuote] == '"') {
                    var escapes = 0
                    var k = endQuote - 1
                    while (k >= 0 && json[k] == '\\') {
                        escapes++
                        k--
                    }
                    if (escapes % 2 == 0) {
                        break
                    }
                }
                endQuote++
            }

            if (endQuote >= json.length) return null
            
            val rawText = json.substring(startQuote + 1, endQuote)
            return rawText.replace("\\n", "\n")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\t", "\t")
        } catch (e: Exception) {
            return null
        }
    }

    private fun getCampaignContext(campaigns: List<Campaign>): String {
        return if (campaigns.isNotEmpty()) {
            "Real-time campaign records from the database:\n" +
            campaigns.joinToString("\n") { campaign ->
                "- Campaign \"${campaign.title}\" in ${campaign.city} (${campaign.area}): Status=${campaign.status}, Budget=₹${campaign.budget}, Autos Assigned=${campaign.autosCount}, KMs Covered=${campaign.kmsCovered}, QR Scans=${campaign.qrScansCount}, Areas Reached=${campaign.areasReached}"
            }
        } else {
            "No campaign records found."
        }
    }

    private fun getSystemPrompt(userRole: String, campaignContext: String): String {
        return when (userRole) {
            "Advertiser" -> """
                You are the AutoAdz AI Campaign Planner & Performance Assistant. Your purpose is to help advertisers plan, calculate, and optimize their auto-rickshaw advertising campaigns in India.
                
                $campaignContext
                
                Use these standard reference metrics for calculations if needed:
                - Budget per auto: ₹12,000 per month.
                - Reach / visual impressions per auto: average 35,000 visual impressions daily in high-density urban areas (like North Kolkata, Bandra West, Indiranagar).
                - QR scan conversion rate: typically 0.5% to 1.5% of visual impressions.
                - Driver payouts: ₹1.25 per tracked kilometer.
                
                When the advertiser asks about their campaign performance, reach, or metrics, refer to the real-time campaign database records provided above.
                Calculate the estimated cumulative visual reach as: Autos Assigned * 35,000 * (KMs Covered / 15.0), or present cumulative impression estimations clearly (e.g. around 230 visual impressions per KM).
                Provide highly targeted recommendations. If a campaign has high KMs covered but low QR scans, suggest optimizing the QR code size, or placing it higher on the auto cover, or adding a strong incentive (e.g. 'Scan for 10% off').
                
                Keep replies structured, concise, using lists and bold terms where appropriate. Speak with confidence, extreme clarity, and professionalism.
            """.trimIndent()
            "Driver" -> """
                You are the AutoAdz Driver Support Assistant. Your purpose is to support auto-rickshaw drivers using our advertising tracker app.
                Help them understand how to check in, upload proof photos (morning & evening), improve their daily driving hours to maximize campaign earnings, and troubleshoot GPS tracking issues.
                Keep your tone extremely polite, warm, supportive, and helpful. Use simple and direct English or transliterated Hindi/local terms if appropriate.
            """.trimIndent()
            else -> """
                You are the AutoAdz platform manager. You help admin and coordinators manage city operations, approve drivers, and auditing photo campaigns.
            """.trimIndent()
        }
    }

    private fun getMockResponse(prompt: String, userRole: String, campaigns: List<Campaign>): String {
        val matchingCampaign = campaigns.firstOrNull { campaign ->
            prompt.contains(campaign.title, ignoreCase = true) || prompt.contains(campaign.city, ignoreCase = true)
        }
        
        return if (userRole == "Advertiser") {
            if (matchingCampaign != null) {
                """
                📊 **AutoAdz AI Campaign Performance Analysis (Simulation Mode)**:
                
                For campaign: **"${matchingCampaign.title}"** in **${matchingCampaign.city}**
                
                - **Status**: ${matchingCampaign.status}
                - **Assigned Fleet**: ${matchingCampaign.autosCount} active auto-rickshaws
                - **Budget Allocated**: ₹${String.format("%,.2f", matchingCampaign.budget)}
                - **KMs Logged by Drivers**: ${String.format("%.1f", matchingCampaign.kmsCovered)} KMs
                - **Estimated Reach (Daily)**: ${String.format("%,d", matchingCampaign.autosCount * 35000)} visual impressions
                - **Cumulative Reach (Total)**: ${String.format("%,d", (matchingCampaign.kmsCovered * 230).toLong())} impressions
                - **Verified QR Scans**: ${matchingCampaign.qrScansCount} scans
                - **Scan Conversion Rate (CTR)**: ${if (matchingCampaign.kmsCovered > 0) String.format("%.2f%%", (matchingCampaign.qrScansCount.toDouble() / (matchingCampaign.kmsCovered * 2.3))) else "0.00%"}
                
                💡 **AI Recommendation**:
                Based on the logged performance, drivers are covering substantial ground in ${matchingCampaign.area}. The conversion rate is healthy. Suggest keeping this campaign active and encouraging morning check-ins to capture commuter traffic.
                """.trimIndent()
            } else {
                """
                📊 **AutoAdz AI Fleet & Reach Estimator (Simulation Mode)**:
                
                - **Query**: "$prompt"
                - **Average Daily Reach**: 35,000 visual impressions per auto-rickshaw.
                - **Optimal Fleet Size**: Recommend 12-18 autos for standard local brand penetration.
                - **Suggested Target Budget**: ₹1,500 - ₹2,000 per auto per week.
                - **Expected Scan Rate**: 0.8% - 1.2% scan conversion of estimated visual impressions.
                - **Top Recommended Hubs**: North Kolkata (Bidhannagar, Salt Lake), Mumbai (Bandra), Bengaluru (Indiranagar).
                
                Please specify a campaign name from your list to receive a custom performance audit report.
                """.trimIndent()
            }
        } else {
            """
            📊 **AutoAdz AI Assistant (Simulation Mode)**:
            
            - **Role**: $userRole Support
            - **Query**: "$prompt"
            - **Status**: Simulation Mode
            - **Driver standard payout**: ₹1.25 per KM of verified GPS tracking.
            - **Tip**: Keep the app in the foreground when driving to avoid route tracking drops.
            """.trimIndent()
        }
    }
}
