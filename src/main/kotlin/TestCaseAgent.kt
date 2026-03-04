import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.AIAgent.Companion.State.Starting
import ai.koog.agents.core.agent.config.AIAgentConfig.Companion.withSystemPrompt
import ai.koog.agents.core.agent.config.AIAgentConfigBase
import kotlinx.serialization.json.Json

class CodeTestGraphAgent(
    private val gemini: GeminiExecutor,
    override val id: String,
    override val agentConfig: AIAgentConfigBase = withSystemPrompt(prompt = "NOT_USED"),
) : AIAgent<List<String>, List<TestCaseSuggestion>> {
    private lateinit var state: AIAgent.Companion.State<List<TestCaseSuggestion>>
    override suspend fun getState() = state

    override suspend fun run(agentInput: List<String>): List<TestCaseSuggestion> {
        state = Starting()

        val analyzedStructures = agentInput.map { input ->
            val analyzePrompt = """
                    You are a senior backend architect.
                    
                    Analyze the following codebase and provide:
                    
                    1. Core domain entities
                    2. Business rules
                    3. Critical invariants
                    4. State transitions
                    5. External dependencies
                    
                    Be concise but thorough.
                    
                    SOURCE CODE:
                    $input
            """.trimIndent()

            gemini.call(analyzePrompt)
        }

        val generatedTests = analyzedStructures.map {
            val generatePrompt = """
                Based on this code structure, generate test cases as JSON array including:
                - testName
                - description
                - category
                - priority
                - functionName
                - inputs (JSON example)
                - expectedOutput
            """.trimIndent()
            gemini.call(generatePrompt)
        }

        val refinedTests = generatedTests.flatMap { rawJson ->
            val refinePrompt = """
                Refine these test cases for clarity and correctness:
                $rawJson
            """.trimIndent()
            val refinedJson = gemini.call(refinePrompt)
            Json.decodeFromString<List<TestCaseSuggestion>>(refinedJson)
        }
        state = AIAgent.Companion.State.Finished(refinedTests)
        return refinedTests
    }

    override suspend fun close() {
        gemini.close()
    }
}