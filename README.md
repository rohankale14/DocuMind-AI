# DocuMind AI 📄

### Intelligent Document Question Answering System using Retrieval-Augmented Generation (RAG)

Upload your documents. Ask questions. Get AI-powered answers grounded in your document content.

DocuMind AI is a document question-answering application built with **Java, Spring Boot, Spring AI and Google Gemini**. Users can upload PDF and DOCX files and ask questions about their content through a simple chat-style interface.

Instead of manually searching through lengthy documents, users ask a question and get an answer based only on the uploaded document.

---

## ✨ Key Features

- **Document Upload:** Upload PDF and DOCX files through a simple web interface.
- **Text Extraction:** Extract text using Apache PDFBox (PDF) and Apache POI (DOCX).
- **Smart Chunking:** Split text into ~1000-character chunks while keeping paragraphs and sentences intact.
- **Embedding Generation:** Generate embeddings for each chunk using Spring AI and Google Gemini.
- **Similarity-Based Retrieval:** Find the most relevant chunks using cosine similarity.
- **Grounded Answers:** Gemini answers only from the retrieved document content. If nothing relevant is found, the app says so instead of guessing.
- **Document Management:** List, view, download and delete uploaded documents.
- **Dockerized Setup:** Run the app and MySQL together with a single Docker Compose command.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| AI Integration | Spring AI, Google Gemini |
| Document Parsing | Apache PDFBox, Apache POI |
| Database | MySQL |
| Data Access | Spring Data JPA |
| API Architecture | REST APIs |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |

## 🏗️ System Architecture

```mermaid
flowchart TB
    U([👤 User]) --> UI[🖥️ Web Interface<br/>HTML · CSS · JavaScript]
    UI -->|REST API calls| C[🎯 DocumentController<br/>/api/documents]

    C --> DS[📁 Document Service]
    C --> RS[🧠 RAG Service]

    DS --> P[📄 Document Parser<br/>PDFBox · Apache POI]
    P --> CH[✂️ Chunking Service]
    CH --> ES[🔢 Embedding Service<br/>Spring AI]

    RS --> ES
    RS --> GS[💬 Gemini Chat Service<br/>Spring AI ChatClient]

    ES <-->|embeddings| G[(☁️ Google Gemini API)]
    GS <-->|prompt + answer| G

    DS --> DB[(🗄️ MySQL<br/>documents · document_chunks)]
    CH --> DB
    RS -->|load chunks| DB

    classDef ui fill:#e3f2fd,stroke:#1e88e5,color:#0d47a1
    classDef svc fill:#ede7f6,stroke:#5e35b1,color:#311b92
    classDef ext fill:#fff3e0,stroke:#fb8c00,color:#e65100
    classDef db fill:#e8f5e9,stroke:#43a047,color:#1b5e20
    class U,UI ui
    class C,DS,RS,P,CH,ES,GS svc
    class G ext
    class DB db
```

## 🧠 How It Works

DocuMind AI works in two phases: **indexing** (when a document is uploaded) and **question answering** (when a user asks something).

### Phase 1: Document Upload & Indexing

```mermaid
flowchart LR
    A[📤 Upload<br/>PDF / DOCX] --> B[✅ Validate<br/>file type]
    B --> C[📄 Extract Text<br/>PDFBox / POI]
    C --> D[✂️ Split into<br/>Chunks]
    D --> E[🔢 Generate<br/>Embeddings]
    E --> F[(🗄️ Save Chunks +<br/>Embeddings in MySQL)]

    style A fill:#e3f2fd,stroke:#1e88e5
    style F fill:#e8f5e9,stroke:#43a047
```

### Phase 2: Question Answering (RAG)

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant API as Spring Boot API
    participant RAG as RAG Service
    participant DB as MySQL
    participant AI as Google Gemini

    User->>API: Ask a question about a document
    API->>RAG: askQuestion(documentId, question)
    RAG->>AI: Generate embedding for the question
    AI-->>RAG: Question embedding
    RAG->>DB: Load chunks of this document
    DB-->>RAG: Chunks + embeddings
    RAG->>RAG: Cosine similarity → top 3 chunks (score ≥ 0.5)
    alt Relevant chunks found
        RAG->>AI: Question + relevant chunks
        AI-->>RAG: Answer based on document
        RAG-->>User: ✅ Grounded answer
    else No relevant chunk
        RAG-->>User: ℹ️ "The document does not contain this information."
    end
```

## 🗄️ Database Design

```mermaid
erDiagram
    DOCUMENT ||--o{ DOCUMENT_CHUNK : "has many"
    DOCUMENT {
        Long id PK
        String fileName
        String contentType
        LONGBLOB fileData
        LONGTEXT extractedText
        DateTime uploadAt
    }
    DOCUMENT_CHUNK {
        Long id PK
        LONGTEXT chunkText
        Integer chunkIndex
        BLOB embedding
        Long document_id FK
    }
```

## ⚙️ Getting Started

### Option 1: Run with Docker (Recommended)

**Prerequisites:** Docker Desktop and a Google Gemini API key.

**1. Clone the repository**

```bash
git clone https://github.com/rohankale14/DocuMind-AI.git
cd DocuMind-AI
```

**2. Create a `.env` file** by copying `.env.example` and filling in your values:

```env
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
MYSQL_ROOT_PASSWORD=your_mysql_root_password
GEMINI_API_KEY=your_gemini_api_key
```

**3. Start the app and MySQL**

```bash
docker compose up --build
```

**4. Open** http://localhost:8080

To stop: `docker compose down`

### Option 2: Run Locally

**Prerequisites:** Java 21, MySQL 8, Maven (or the included Maven Wrapper), Google Gemini API key.

**1. Create the database**

```sql
CREATE DATABASE documind_ai;
```

**2. Set environment variables** in your IDE or operating system:

| Variable | Description |
|---|---|
| `DB_USERNAME` | Your MySQL username |
| `DB_PASSWORD` | Your MySQL password |
| `GEMINI_API_KEY` | Your Google Gemini API key |

**3. Run the application**

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

**4. Open** http://localhost:8080

## 🔗 REST API Endpoints

Base URL: `/api/documents`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Check application health |
| POST | `/upload` | Upload a PDF or DOCX document |
| GET | `/` | Get all documents |
| GET | `/{id}` | Get document details |
| GET | `/{id}/download` | Download a document |
| DELETE | `/{id}` | Delete a document |
| POST | `/{documentId}/ask` | Ask a question about a document |

## 🔐 Security and Configuration

- Database credentials and the Gemini API key are supplied through environment variables.
- The `.env` file is ignored by Git; only `.env.example` is committed.
- Never commit real passwords or API keys to GitHub.

## 🚀 Future Improvements

- Use a vector database (e.g. pgvector) for faster search on large document sets.
- Add user authentication and document-level access control.
- Support chat history and follow-up questions.
- Add cloud deployment.

## 👨‍💻 Author

**Rohan Kale**

- GitHub: [@rohankale14](https://github.com/rohankale14)
- LinkedIn: [Rohan Kale](https://linkedin.com/in/rohan-kale-a86668239)

---

*DocuMind AI — Making document understanding simpler with AI.*
