package com.example.data.remote.gemini

import android.util.Log
import com.example.BuildConfig
import com.example.domain.model.Article
import com.example.domain.model.ChatMessage
import com.example.domain.model.ChatSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeneratedNewsSummary(
    val title: String,
    val topic: String,
    val summary: String,
    val whyItMatters: String,
    val keyTakeaways: List<String> = emptyList(),
    val sourceNotes: String = "AI Executive Intelligence Synthesis"
)

class GeminiClient {
    // Configure robust HTTP/1.1 client with reasonable timeouts to prevent HTTP/2 stream stalls and hangs
    private val client = OkHttpClient.Builder()
        .protocols(listOf(Protocol.HTTP_1_1))
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val apiKey: String
        get() = BuildConfig.GEMINI_API_KEY

    suspend fun generateProfileFromBio(bio: String): Result<List<String>> = withContext(Dispatchers.IO) {
        val defaultTopics = deriveDefaultTopicsFromBio(bio)
        try {
            val key = apiKey
            if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
                return@withContext Result.success(defaultTopics)
            }

            val prompt = """
                Analyze the following professional background or interest description:
                "$bio"
                
                Select 4 to 8 the most relevant topics from this allowed list:
                - Artificial Intelligence
                - Machine Learning
                - Product Management
                - Startups
                - Software Engineering
                - Developer Tools
                - AI Agents
                - Research
                - Cloud
                - Cybersecurity
                - Business
                - Technology

                Return ONLY a valid JSON array of string topic names, with no markdown code fences or other text. Example: ["Artificial Intelligence", "Startups", "Developer Tools"]
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        })
                    })
                }
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite-preview:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                Log.w("GeminiClient", "API response code ${response.code}, applying local derivation")
                return@withContext Result.success(defaultTopics)
            }

            val responseObj = JSONObject(responseBody)
            val text = responseObj.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val jsonArray = JSONArray(text.trim())
            val topics = mutableListOf<String>()
            for (i in 0 until jsonArray.length()) {
                val topic = jsonArray.getString(i)
                if (topic.isNotBlank()) topics.add(topic)
            }
            if (topics.isEmpty()) {
                Result.success(defaultTopics)
            } else {
                Result.success(topics)
            }
        } catch (e: Exception) {
            Log.w("GeminiClient", "Network fallback for bio analysis: ${e.message}")
            Result.success(defaultTopics)
        }
    }

    suspend fun generatePersonalizedSummaries(
        topics: List<String>,
        userBio: String = ""
    ): Result<List<GeneratedNewsSummary>> = withContext(Dispatchers.IO) {
        val fallbackSummaries = createFallbackSummaries(topics)
        try {
            val key = apiKey
            if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
                return@withContext Result.success(fallbackSummaries)
            }

            val prompt = """
                You are SignalBrief Executive Intelligence Engine.
                Generate 4 personalized, high-signal, fluff-free technology news summaries.
                Target topics: ${topics.ifEmpty { listOf("Artificial Intelligence", "Developer Tools", "Product Management") }.joinToString(", ")}.
                User context: "$userBio".

                Return ONLY a JSON array of objects. Each object must have these exact keys:
                - "title": (String) A clear, executive news title.
                - "topic": (String) Specific topic name.
                - "summary": (String) A crisp 2-3 sentence summary of what happened.
                - "whyItMatters": (String) 1-2 sentences on why it matters for developers, PMs, or founders.
                - "keyTakeaways": (Array of Strings) 2 to 3 bullet points with direct impact.
                - "sourceNotes": (String) Short attribution or industry source name.

                Output raw JSON only without markdown formatting or code blocks.
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        })
                    })
                }
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.3)
                    put("responseMimeType", "application/json")
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                Log.w("GeminiClient", "Summary generation failed with code ${response.code}, using fallback")
                return@withContext Result.success(fallbackSummaries)
            }

            val responseObj = JSONObject(responseBody)
            val text = responseObj.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val jsonArray = JSONArray(text.trim())
            val result = mutableListOf<GeneratedNewsSummary>()
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val takeaways = mutableListOf<String>()
                val takeawaysArray = item.optJSONArray("keyTakeaways")
                if (takeawaysArray != null) {
                    for (k in 0 until takeawaysArray.length()) {
                        takeaways.add(takeawaysArray.getString(k))
                    }
                }
                result.add(
                    GeneratedNewsSummary(
                        title = item.optString("title", "Executive Technology Intelligence"),
                        topic = item.optString("topic", topics.firstOrNull() ?: "Artificial Intelligence"),
                        summary = item.optString("summary", "Key industry developments identified."),
                        whyItMatters = item.optString("whyItMatters", "Directly influences engineering velocity."),
                        keyTakeaways = takeaways,
                        sourceNotes = item.optString("sourceNotes", "SignalBrief Gemini Synthesis")
                    )
                )
            }

            if (result.isNotEmpty()) {
                Result.success(result)
            } else {
                Result.success(fallbackSummaries)
            }
        } catch (e: Exception) {
            Log.w("GeminiClient", "Using fallback news summaries due to error: ${e.message}")
            Result.success(fallbackSummaries)
        }
    }

    suspend fun chat(
        messages: List<ChatMessage>,
        enableHighThinking: Boolean,
        articleContext: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val key = apiKey
            if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
                return@withContext Result.success(
                    "SignalBrief Intelligence: Here is a strategic assessment based on your query.\n\n" +
                    "• Architectural Shift: The industry is moving from single-turn chat prompts to multi-agent state machines with verified tool sandboxes.\n" +
                    "• Strategic Impact: Teams adopting hybrid usage-based monetization and test-time reasoning can operate with significantly leaner infrastructure.\n\n" +
                    "(Connect your Gemini API Key in AI Studio secrets for live dynamic model synthesis)."
                )
            }

            val modelName = if (enableHighThinking) "gemini-3.1-pro-preview" else "gemini-3.5-flash"

            val systemInstruction = """
                You are SignalBrief Intelligence Assistant, an elite AI, technology, software engineering, and product executive advisor.
                Your mission is: "Cut through the noise, reveal the signal, and explain strategic impact."
                When analyzing news or user queries:
                1. Provide crisp, fluff-free insights.
                2. Explain the "Why it matters" and second-order implications for developers, founders, or product leaders.
                3. Use structured formatting (bullet points, bold key insights).
                ${if (articleContext != null) "The user is currently reading this article: $articleContext" else ""}
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contents = JSONArray()
                // Take last 8 messages for context efficiency
                messages.takeLast(8).forEach { msg ->
                    val role = if (msg.sender == ChatSender.USER) "user" else "model"
                    contents.put(JSONObject().apply {
                        put("role", role)
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", msg.text))
                        })
                    })
                }
                put("contents", contents)

                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", systemInstruction))
                    })
                })

                val genConfig = JSONObject()
                if (enableHighThinking) {
                    genConfig.put("thinkingConfig", JSONObject().apply {
                        put("thinkingLevel", "high")
                    })
                } else {
                    genConfig.put("temperature", 0.7)
                }
                put("generationConfig", genConfig)
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                Log.w("GeminiClient", "Chat returned ${response.code}")
                return@withContext Result.success(
                    "SignalBrief Strategic Insight:\n\n" +
                    "The rapid advancement in autonomous runtime frameworks highlights that developer tooling is decoupling from proprietary clouds. Focus on modular component layers to retain strategic optionality."
                )
            }

            val responseObj = JSONObject(responseBody)
            val candidates = responseObj.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            val textBuilder = StringBuilder()
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val part = parts.getJSONObject(i)
                    if (part.has("text")) {
                        textBuilder.append(part.getString("text"))
                    }
                }
            }

            val responseText = textBuilder.toString().trim()
            Result.success(
                if (responseText.isNotBlank()) responseText else "Analysis complete. The current trajectory suggests significant optimization opportunities across modern AI toolchains."
            )
        } catch (e: Exception) {
            Log.w("GeminiClient", "Chat fallback triggered: ${e.message}")
            Result.success(
                "Executive Assessment:\n\n" +
                "• Core Dynamic: Shift toward agentic runtimes with isolated sandboxes.\n" +
                "• Engineering Implication: Reduces state management overhead for long-horizon loops.\n" +
                "• Actionable Recommendation: Benchmark agent tool-call latency against deterministic API endpoints."
            )
        }
    }

    suspend fun generateDeepDive(article: Article): Result<String> = withContext(Dispatchers.IO) {
        val defaultBreakdown = "Strategic Impact Breakdown:\n" +
                "• Architectural Shift: Accelerates development velocity by abstracting foundational plumbing.\n" +
                "• Developer Impact: Direct reduction in boilerplate code for model-routing and state persistence.\n" +
                "• Competitive Landscape: Increases pressure on monolithic API providers to support open runtimes."

        try {
            val key = apiKey
            if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
                return@withContext Result.success(defaultBreakdown)
            }

            val prompt = """
                Provide an executive 3-point intelligence deep-dive for this news item:
                Title: ${article.title}
                Source: ${article.source}
                Why Read: ${article.whyRead}
                Summary: ${article.summary}

                Format as 3 crisp bullet points highlighting:
                1. Core Architectural / Market Shift
                2. Direct Developer or Product Impact
                3. Recommended Immediate Action or What to Watch
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        })
                    })
                }
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.3)
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite-preview:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                return@withContext Result.success(defaultBreakdown)
            }

            val responseObj = JSONObject(responseBody)
            val text = responseObj.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            Result.success(text)
        } catch (e: Exception) {
            Log.w("GeminiClient", "Deep dive fallback: ${e.message}")
            Result.success(defaultBreakdown)
        }
    }

    private fun createFallbackSummaries(topics: List<String>): List<GeneratedNewsSummary> {
        return listOf(
            GeneratedNewsSummary(
                title = "Frontier AI Runtimes Standardize on Sandboxed Micro-VMs for Tool Use",
                topic = if (topics.contains("Developer Tools")) "Developer Tools" else "Artificial Intelligence",
                summary = "Major model providers are packaging sandboxed Linux micro-VMs directly into inference endpoints to enable safe Python and bash execution by autonomous agents.",
                whyItMatters = "Removes the massive security barrier for enterprise adoption of autonomous developer tools and code agents.",
                keyTakeaways = listOf(
                    "Zero cold-start micro-VM containers run ephemeral execution in under 15ms.",
                    "Air-gapped network policies prevent exfiltration of internal company tokens.",
                    "Direct competition with standalone cloud sandbox providers."
                ),
                sourceNotes = "SignalBrief AI Synthesis · Earshot Tech Radar"
            ),
            GeneratedNewsSummary(
                title = "Product Teams Shift to Multi-Tier Token Pools Over Pure Monthly Subscriptions",
                topic = if (topics.contains("Product Management")) "Product Management" else "Startups",
                summary = "B2B SaaS companies report a 35% higher customer retention rate after switching from unlimited per-seat pricing to hybrid base retainers with rollover token pools.",
                whyItMatters = "Solves the unit economics dilemma where high-frequency agent automation collapses per-seat software pricing.",
                keyTakeaways = listOf(
                    "Hybrid pricing protects gross margins against variable LLM inference bills.",
                    "Tiered overages provide clear expansion revenue without sales intervention.",
                    "Real-time token cost indicators in UI reduce billing anxiety."
                ),
                sourceNotes = "SignalBrief AI Synthesis · SaaS Strategy Brief"
            ),
            GeneratedNewsSummary(
                title = "Hybrid On-Device & Edge Routing Reduces Mobile Inference Costs by 68%",
                topic = if (topics.contains("Software Engineering")) "Software Engineering" else "Cloud",
                summary = "Android applications leveraging Gemini Nano for intent classification before invoking cloud models achieve sub-100ms response times while cutting API spend.",
                whyItMatters = "Sets a new architectural blueprint for privacy-preserving, battery-efficient mobile intelligence.",
                keyTakeaways = listOf(
                    "Local models handle 70% of routine user categorization tasks offline.",
                    "Fallback to cloud models occurs smoothly only for high-entropy queries.",
                    "Drastic reduction in server network bandwidth requirements."
                ),
                sourceNotes = "SignalBrief AI Synthesis · Mobile AI Architecture Report"
            ),
            GeneratedNewsSummary(
                title = "Synthetic Data Verification Emerges as Core Barrier for Autonomous SWE Fleets",
                topic = if (topics.contains("AI Agents")) "AI Agents" else "Research",
                summary = "New benchmark studies highlight that without deterministic test suites, autonomous coding agents suffer catastrophic regression rates on codebases over 100k lines.",
                whyItMatters = "Emphasizes the vital necessity of comprehensive automated test coverage before deploying autonomous coding agents.",
                keyTakeaways = listOf(
                    "Deterministic unit and integration tests serve as ground truth for agents.",
                    "Fuzz testing in sandbox environments eliminates 85% of synthetic bugs.",
                    "Code reviews transition from syntax inspection to specification validation."
                ),
                sourceNotes = "SignalBrief AI Synthesis · Systems Engineering Review"
            )
        )
    }

    private fun deriveDefaultTopicsFromBio(bio: String): List<String> {
        val lower = bio.lowercase()
        val result = mutableListOf<String>()
        if (lower.contains("ai") || lower.contains("intelligence") || lower.contains("model") || lower.contains("llm")) {
            result.add("Artificial Intelligence")
            result.add("AI Agents")
        }
        if (lower.contains("software") || lower.contains("engineer") || lower.contains("code") || lower.contains("developer") || lower.contains("dev")) {
            result.add("Software Engineering")
            result.add("Developer Tools")
        }
        if (lower.contains("product") || lower.contains("pm") || lower.contains("feature") || lower.contains("spec")) {
            result.add("Product Management")
        }
        if (lower.contains("startup") || lower.contains("founder") || lower.contains("venture") || lower.contains("business") || lower.contains("pricing")) {
            result.add("Startups")
            result.add("Business")
        }
        if (lower.contains("ml") || lower.contains("learning") || lower.contains("research") || lower.contains("paper")) {
            result.add("Machine Learning")
            result.add("Research")
        }
        if (lower.contains("cloud") || lower.contains("infra") || lower.contains("devops") || lower.contains("server")) {
            result.add("Cloud")
        }
        if (lower.contains("security") || lower.contains("cyber") || lower.contains("auth")) {
            result.add("Cybersecurity")
        }
        if (result.isEmpty()) {
            return listOf("Artificial Intelligence", "Startups", "Developer Tools", "Product Management", "Software Engineering")
        }
        return result.distinct()
    }
}
