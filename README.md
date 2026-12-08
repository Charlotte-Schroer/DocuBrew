# ☕ DocuBrew

**Ask questions about your PDFs, in Java.**

DocuBrew is a Spring Boot REST application that lets you upload a PDF and ask questions about its content in plain language. It uses **LangChain4j** and a local language model through **Ollama**, with **Retrieval-Augmented Generation (RAG)**: every answer is based on your document, and DocuBrew shows the passages it used, so you can check it.

Project for the course **Java Advanced** at **Erasmushogeschool Brussel**.

---

## How it works

DocuBrew does two things:

**1. Indexing (when you upload a PDF)**

```
PDF → read the text → split into chunks → turn each chunk into an embedding → store in the embedding store
```

**2. Asking (when you ask a question)**

```
question → find the most relevant chunks → send question + chunks to the LLM → answer + sources
```

An **embedding** is a list of numbers that represents the *meaning* of a piece of text. Texts with a similar meaning get similar numbers, so DocuBrew can find the right passages even when your question uses different words than the document.

The language model never reads the whole PDF. It only receives your question plus the most relevant chunks, with the instruction to answer only from that content and to say "I don't know" when the answer isn't there.

---

## Tech stack

| Technology | Role |
|---|---|
| Java 21+ | Language |
| Spring Boot 4.2 | Web application and REST endpoints |
| LangChain4j | LLM integration: AI Services, RAG, chat memory |
| LangChain4j Easy RAG | PDF parsing (Apache Tika), chunking and a built-in embedding model |
| Ollama + Llama 3.2 | Local language model |
| JUnit 5 | Tests |

---

## Requirements

- **JDK 21 or later** (developed with JDK 25)
- **Maven** (IntelliJ IDEA includes it)
- **[Ollama](https://ollama.com)**, installed and running

Download the model once:

```
ollama pull llama3.2
```

On a slower laptop, you can use the smaller model `llama3.2:1b` instead. Change `model-name` in `application.properties` accordingly.

---

## Running the application

1. Make sure Ollama is running (on Windows: the llama icon in the taskbar).
2. Start `DocuBrewApplication` from IntelliJ, or run:

```
mvn spring-boot:run
```

The application runs on `http://localhost:8080`.

---

## Usage

On Windows PowerShell, use `curl.exe` instead of `curl`.

### Upload a PDF

```
curl -F "file=@mydocument.pdf" http://localhost:8080/api/documents
```

Response:

```
Indexed mydocument.pdf
```

### Ask a question

```
curl -X POST http://localhost:8080/api/ask -H "Content-Type: text/plain" -d "What is this document about?"
```

Response (JSON):

```json
{
  "answer": "The document is about ...",
  "sources": [
    "First passage from the PDF that was used ...",
    "Second passage ..."
  ]
}
```

Follow-up questions work too, because DocuBrew remembers the last 10 messages.

---

## Endpoints

| Method | Path | Body | Description |
|---|---|---|---|
| `POST` | `/api/documents` | form-data, field `file` | Uploads and indexes a PDF |
| `POST` | `/api/ask` | plain text | Asks a question; returns the answer and its sources |

Uploading an empty file returns `400 Bad Request`.

---

## Configuration

All settings are in `src/main/resources/application.properties`:

| Property | Default | Meaning |
|---|---|---|
| `langchain4j.ollama.chat-model.base-url` | `http://localhost:11434` | Where Ollama runs |
| `langchain4j.ollama.chat-model.model-name` | `llama3.2` | Which model to use |
| `langchain4j.ollama.chat-model.timeout` | `120s` | How long to wait for an answer |
| `spring.servlet.multipart.max-file-size` | `20MB` | Maximum upload size |

To see the full prompt sent to the model, including the retrieved chunks, enable:

```properties
langchain4j.ollama.chat-model.log-requests=true
langchain4j.ollama.chat-model.log-responses=true
```

Because LangChain4j abstracts the model provider, DocuBrew could switch to a cloud model (such as OpenAI) by changing the starter dependency and these properties, without changing the Java code.

---

## Project structure

```
src/main/java/be/ehb/docubrew
├── DocuBrewApplication.java     Spring Boot entry point
├── ai
│   └── DocuBrewAssistant.java   AI Service: an interface LangChain4j implements at startup
├── config
│   └── RagConfig.java           Beans: embedding store, content retriever, chat memory
├── service
│   └── DocumentService.java     Parses an uploaded file and indexes it
└── web
    └── DocuBrewController.java  REST endpoints /api/documents and /api/ask
```

---

## Tests

```
mvn test
```

The tests don't need Ollama. `DocumentServiceTest` checks that:

- an empty upload is rejected;
- indexed text can be found again with a question that uses different words, which shows that the embeddings search on meaning.

---

## Limitations and future work

- Documents are stored **in memory**: after a restart, you need to upload them again. A persistent vector store (such as PostgreSQL with pgvector) would solve this.
- All uploaded documents share one store, and the chat memory is shared by all users.
- Possible extensions: a web frontend, managing multiple documents, and tool calling (for example, generating a quiz from a document).

---

## Notes

The local model runs fully offline: uploaded documents and questions never leave your computer. Language models can still make mistakes, which is why DocuBrew always returns the source passages with each answer.