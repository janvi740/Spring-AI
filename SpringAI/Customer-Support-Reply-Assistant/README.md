# Customer Support Reply Assistant

An AI-powered customer support application built using **Java, Spring Boot, and Spring AI** that generates context-aware replies to customer complaints using Groq LLMs.

## Features

- **AI Reply Generation:** Generates customer support replies based on customer complaints.
- **Dynamic Prompt Templates:** Uses external system prompts with customer name and tone customization.
- **Response Metadata:** Returns model name, input tokens, output tokens, and finish reason.
- **Streaming Responses:** Supports real-time response streaming using Server-Sent Events (SSE).
- **Multiple Models:** Supports primary and secondary Groq models through provider selection.
- **Automatic Fallback:** Switches to the secondary model if the primary model fails during standard reply generation.
- **Error Handling & Logging:** Handles invalid providers and model failures with appropriate HTTP status codes and logs.

## Tech Stack

- Java
- Spring Boot
- Spring AI
- Groq API
- Maven
- Reactor (Flux)
- Lombok

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/support/reply` | Generate a support reply |
| POST | `/api/v1/support/reply/stream` | Stream a support reply |

Both endpoints support provider selection through query parameters:

- `provider=primary`
- `provider=secondary`

The primary provider is selected by default.

## Sample Request

**POST** `/api/v1/support/reply?provider=primary`

```json
{
  "customerName": "John",
  "complaint": "My order has not been delivered yet.",
  "tone": "empathetic"
}
```

## Configuration

Set your Groq API key as an environment variable:

```properties
GROQ_API_KEY=your_api_key
```

Never commit API keys or other sensitive credentials to GitHub.

## Running Locally

Clone the repository:

```bash
git clone https://github.com/janvi740/Software-Development.git
cd SpringAI/Customer-Support-Reply-Assistant
```

Run the application:

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

**Linux/macOS:**
```bash
./mvnw spring-boot:run
```

The application runs on http://localhost:8080.

Learning Outcomes

Explored Spring AI integration, prompt engineering, ChatClient configuration, LLM response metadata, reactive streaming, provider selection, and exception-based fallback mechanisms.