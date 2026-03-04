import kotlinx.serialization.Serializable

@Serializable
data class TestCaseSuggestion(
    val testName: String,
    val description: String,
    val category: String,
    val priority: String,
    val functionName: String,
    val inputs: Map<String, String>,
    val expectedOutput: String
)