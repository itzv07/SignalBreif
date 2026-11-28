package com.example.data.remote

import com.example.domain.model.Article

object MockNewsSource {
    fun getInitialArticles(): List<Article> {
        val now = System.currentTimeMillis()
        return listOf(
            Article(
                id = "art-001",
                title = "OpenAI announces a new developer platform for agentic runtime execution",
                source = "OpenAI",
                url = "https://openai.com/blog",
                category = "AI",
                topics = listOf("Artificial Intelligence", "Developer Tools", "AI Agents", "APIs"),
                summary = "OpenAI today unveiled an end-to-end runtime platform engineered specifically for autonomous agent hosting, secure tool calling, and stateful multi-model orchestration. The platform abstracts sandbox container management and introduces native telemetry for hallucination monitoring.",
                whyRead = "Could significantly change how developers build and integrate production-grade AI-powered applications without building custom agent harnesses.",
                keyTakeaways = listOf(
                    "Standardized isolated sandbox execution for untrusted AI agent tool calls.",
                    "Built-in state persistence across multi-hour agentic task loops.",
                    "Direct reduction in developer infrastructure boilerplate by up to 60%."
                ),
                importanceScore = 96,
                relevanceScore = 95,
                noveltyScore = 92,
                publishedAt = "2 min ago",
                publishedTimestamp = now - 2 * 60 * 1000,
                isBreaking = true,
                isTodayImportant = true,
                readTimeMinutes = 3,
                relevanceReason = "Top match for your Developer Tools & AI profile"
            ),
            Article(
                id = "art-002",
                title = "Google introduces a new unified AI agent framework for Android & Cloud",
                source = "Google AI",
                url = "https://developers.googleblog.com",
                category = "AI",
                topics = listOf("Artificial Intelligence", "AI Agents", "Software Engineering", "Cloud"),
                summary = "Google has introduced an open cross-platform agent framework bridging on-device Gemini Nano execution with scalable cloud model fallbacks. It features declarative tool routing, native Android Intent hooks, and structured memory trees.",
                whyRead = "Highly relevant to mobile engineers and architects building autonomous, low-latency AI workflows across device edges.",
                keyTakeaways = listOf(
                    "Hybrid inference routing switches seamlessly between on-device and cloud backends.",
                    "First-party Android Intent integration enables apps to be driven autonomously by user goals.",
                    "Zero-overhead memory graph serialization for offline context preservation."
                ),
                importanceScore = 93,
                relevanceScore = 94,
                noveltyScore = 88,
                publishedAt = "18 min ago",
                publishedTimestamp = now - 18 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = true,
                readTimeMinutes = 4,
                relevanceReason = "Because you follow Software Engineering & AI Agents"
            ),
            Article(
                id = "art-003",
                title = "AI startups are shifting toward hybrid usage-based and outcome-based pricing",
                source = "SaaS Capital",
                url = "https://saascapital.com",
                category = "Product",
                topics = listOf("Product Management", "Startups", "Business"),
                summary = "An exhaustive benchmark of 240 enterprise AI startups reveals that pure per-seat subscriptions have plummeted by 45%. Companies are pivoting to hybrid models combining base platform retainers with compute consumption and successful output units.",
                whyRead = "Essential for understanding modern AI SaaS unit economics, pricing roadmaps, and gross margin protection.",
                keyTakeaways = listOf(
                    "Pure seat licenses fail when software performs tasks previously requiring multiple FTEs.",
                    "Outcome-based SLAs are emerging as the preferred contract structure for enterprise buyers.",
                    "Gross margins stabilize at 72% once caching and token thrift practices are factored into billing."
                ),
                importanceScore = 88,
                relevanceScore = 91,
                noveltyScore = 86,
                publishedAt = "42 min ago",
                publishedTimestamp = now - 42 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = false,
                readTimeMinutes = 4,
                relevanceReason = "Because you follow Product Management & Startups"
            ),
            Article(
                id = "art-004",
                title = "Cognition secures Series C to scale Devin autonomous software engineering fleets",
                source = "TechCrunch",
                url = "https://techcrunch.com",
                category = "Startups",
                topics = listOf("Startups", "Software Engineering", "Developer Tools", "AI Agents"),
                summary = "Autonomous software engineering startup Cognition has closed an expanded round valuing the company at over \$4B. The funding will accelerate enterprise self-hosted deployments and long-context codebase refactoring engines.",
                whyRead = "Signals sustained capital velocity in AI code automation and the growing enterprise reliance on synthetic developer bandwidth.",
                keyTakeaways = listOf(
                    "Enterprise migration teams report 3x faster legacy code upgrades (e.g. Java 8 to 21).",
                    "Security validation modules now run automated sandbox fuzzing on every synthetic PR.",
                    "Rapid expansion into on-premises air-gapped banking and healthcare tech stacks."
                ),
                importanceScore = 89,
                relevanceScore = 88,
                noveltyScore = 84,
                publishedAt = "1 hr ago",
                publishedTimestamp = now - 60 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = true,
                readTimeMinutes = 3,
                relevanceReason = "High interest match for Startups & Engineering"
            ),
            Article(
                id = "art-005",
                title = "DeepMind publishes reasoning scaling laws for test-time compute allocation",
                source = "DeepMind Research",
                url = "https://deepmind.google/research",
                category = "Research",
                topics = listOf("Research", "Machine Learning", "Artificial Intelligence"),
                summary = "A landmark research paper mathematically models the trade-off between pre-training parameters and inference-time thinking tokens. Findings prove that dynamic test-time search can outperform models 10x larger on rigorous reasoning tasks.",
                whyRead = "Provides foundational clarity on why reasoning models (like Gemini Pro Thinking) are the future of complex problem solving.",
                keyTakeaways = listOf(
                    "Inference compute scaling exhibits logarithmic returns that eclipse standard prompt engineering.",
                    "Optimal test-time compute allocation varies dynamically based on problem ambiguity.",
                    "Architectures with internal verifiers reduce verification compute by 70%."
                ),
                importanceScore = 95,
                relevanceScore = 90,
                noveltyScore = 96,
                publishedAt = "2 hr ago",
                publishedTimestamp = now - 2 * 60 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = false,
                readTimeMinutes = 5,
                relevanceReason = "Matches your Machine Learning & Research interests"
            ),
            Article(
                id = "art-006",
                title = "Bun 2.0 brings native WebAssembly sandboxes and local ONNX model runtime",
                source = "Bun Engineering",
                url = "https://bun.sh/blog",
                category = "Software",
                topics = listOf("Software Engineering", "Developer Tools", "Technology"),
                summary = "The Bun runtime team has shipped version 2.0, adding zero-copy WASM isolation and a built-in lightweight neural runtime for embedding models. Full TypeScript compilation is now 40% faster.",
                whyRead = "Drastically cuts down cold-start latencies and operational overhead for backend microservices doing local token embedding.",
                keyTakeaways = listOf(
                    "Sub-millisecond cold starts for serverless JavaScript/TypeScript containers.",
                    "Native embedding generation without spawning separate Python worker processes.",
                    "Drop-in Node.js compatibility across all major database drivers."
                ),
                importanceScore = 86,
                relevanceScore = 89,
                noveltyScore = 82,
                publishedAt = "3 hr ago",
                publishedTimestamp = now - 3 * 60 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = false,
                readTimeMinutes = 3,
                relevanceReason = "Recommended for Developer Tools"
            ),
            Article(
                id = "art-007",
                title = "Linear announces Spec-to-PR integration: Closing the product feedback loop",
                source = "Linear Blog",
                url = "https://linear.app/blog",
                category = "Product",
                topics = listOf("Product Management", "Developer Tools", "Software Engineering"),
                summary = "Linear has unveiled automated spec validation that links Figma mocks, PRDs, and pull request verification. AI agents inspect code diffs against acceptance criteria directly within the issue tracker.",
                whyRead = "Redefines modern software project management by ensuring engineering output directly reflects product specifications.",
                keyTakeaways = listOf(
                    "Automated verification highlights missed edge cases before QA review.",
                    "Instant synchronization between Figma design tokens and component props.",
                    "Drastic reduction in specification ambiguity meetings."
                ),
                importanceScore = 87,
                relevanceScore = 93,
                noveltyScore = 85,
                publishedAt = "4 hr ago",
                publishedTimestamp = now - 4 * 60 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = false,
                readTimeMinutes = 3,
                relevanceReason = "Directly matches Product Management & Developer Tools"
            ),
            Article(
                id = "art-008",
                title = "Sovereign Cloud AI networks emerge to counter data residency regulations",
                source = "Cloud Security Alliance",
                url = "https://cloudsecurityalliance.org",
                category = "Cloud",
                topics = listOf("Cloud", "Cybersecurity", "Business", "Technology"),
                summary = "New European and APAC sovereign AI infrastructure clusters ensure enterprise LLM inference never leaves regional jurisdictions, offering hardware-enforced cryptographic attestations.",
                whyRead = "Critical knowledge for architects navigating strict compliance, healthcare privacy, and cross-border financial data flows.",
                keyTakeaways = listOf(
                    "Hardware enclave attestation provides verifiable proof of model execution integrity.",
                    "Eliminates vendor lock-in with standard confidential computing primitives.",
                    "Major compliance unlock for fintech and public sector enterprise adoption."
                ),
                importanceScore = 84,
                relevanceScore = 81,
                noveltyScore = 80,
                publishedAt = "5 hr ago",
                publishedTimestamp = now - 5 * 60 * 60 * 1000,
                isBreaking = false,
                isTodayImportant = false,
                readTimeMinutes = 4,
                relevanceReason = "Relevant to Cloud & Enterprise Security"
            )
        )
    }

    fun calculateScores(article: Article, userTopics: List<String>): Article {
        // Recommendation System Formula:
        // Final Score = 40% Personal Relevance + 25% Importance + 20% Recency + 15% Novelty
        val matchingTopicsCount = article.topics.count { topic ->
            userTopics.any { it.equals(topic, ignoreCase = true) }
        }
        val calculatedRelevance = if (userTopics.isEmpty()) {
            article.relevanceScore
        } else {
            val ratio = (matchingTopicsCount.toFloat() / article.topics.size.coerceAtLeast(1)).coerceIn(0f, 1f)
            (60 + (ratio * 38)).toInt().coerceIn(50, 99)
        }

        // Recency score (decays over hours)
        val hoursOld = ((System.currentTimeMillis() - article.publishedTimestamp) / (1000 * 60 * 60)).coerceAtLeast(0)
        val recencyScore = (100 - (hoursOld * 5)).coerceIn(40, 100).toFloat()

        val finalScore = (0.40f * calculatedRelevance) +
                (0.25f * article.importanceScore) +
                (0.20f * recencyScore) +
                (0.15f * article.noveltyScore)

        val reason = when {
            matchingTopicsCount >= 2 -> "Matches ${matchingTopicsCount} of your followed topics"
            article.topics.isNotEmpty() -> "Because you follow ${article.topics.first()}"
            else -> "Highly ranked for today's briefing"
        }

        return article.copy(
            relevanceScore = calculatedRelevance,
            finalScore = finalScore,
            relevanceReason = reason
        )
    }
}
