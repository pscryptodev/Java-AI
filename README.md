# Java Gemini sample

This is a minimal Java (Maven) example that sends a user query to Google's Generative Language (Gemini) API and prints the response.

Prerequisites
- Java 17+ installed
- Maven installed
- A Google API key with access to the Generative Language API, set as environment variable `GOOGLE_API_KEY`.

Build

```bash
# from the repository root
mvn -f /workspaces/Java-AI/pom.xml package
```

Run

```bash
# set your API key (example)
export GOOGLE_API_KEY="ya29..."
# run the program (from project root)
java -cp /workspaces/Java-AI/target/java-gemini-sample-0.1.0.jar com.example.GeminiClient
# then type a question and press Enter
```

Notes
- If your environment uses OAuth/service account tokens, replace the `?key=...` usage with an Authorization: Bearer <ACCESS_TOKEN> header in the code.
- Adjust the `MODEL` constant in `GeminiClient` to a model name available to your project.
# Java-AI