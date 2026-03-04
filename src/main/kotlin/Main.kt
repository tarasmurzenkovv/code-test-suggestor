import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import kotlinx.cli.required
import kotlinx.coroutines.runBlocking
import java.io.File


fun main(args: Array<String>) = runBlocking {
    val parser = ArgParser("KoogGeminiTestGenerator")
    val path by parser.option(ArgType.String, shortName = "p", description = "Path to code file or directory")
        .required()
    val apiKey by parser.option(ArgType.String, shortName = "k", description = "Google Gemini API Key").required()
    parser.parse(args)

    val files = File(path).walkTopDown()
        .filter { it.isFile && it.extension in listOf("kt", "java") }
        .map { it.readText() }
        .toList()

    val gemini = GeminiExecutor("gemini-1.5", apiKey)
    val agent = CodeTestGraphAgent(gemini, id = "Test generator")

    val testCases = agent.run(files)
    println("Generated ${testCases.size} test cases")
    testCases.forEach { println(it) }
}