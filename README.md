# DocuMind AI 📄

### Intelligent Document Question Answering System using Retrieval-Augmented Generation (RAG)

Upload your documents. Ask questions. Get AI-powered answers grounded in your document content.

DocuMind AI is a document question-answering application built with **Java, Spring Boot, Spring AI and Google Gemini**. It allows users to upload PDF and DOCX files and interact with their content through a conversational question-answering interface.

Instead of manually searching through lengthy documents, users can ask questions and receive relevant answers based on the uploaded content.

---

## ✨ Key Features

- **Document Upload:** Upload PDF and DOCX files through a simple web interface.
- **Text Extraction:** Extract textual content from uploaded documents.
- **Text Chunking:** Divide extracted content into smaller chunks while preserving paragraph boundaries.
- **Embedding Generation:** Generate vector embeddings for document chunks using Spring AI.
- **Similarity-Based Retrieval:** Retrieve relevant document chunks using cosine similarity.
- **AI-Powered Question Answering:** Use Google Gemini to generate answers based on retrieved document content.
- **Document Management:** List, view, download and delete uploaded documents.
- **REST APIs:** Backend functionality exposed through RESTful endpoints.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| AI Integration | Spring AI, Google Gemini |
| Database | MySQL |
| Data Access | Spring Data JPA |
| API Architecture | REST APIs |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Development IDE | IntelliJ IDEA |

## 🧠 How It Works

DocuMind AI follows a Retrieval-Augmented Generation (RAG) workflow.

1. **Upload Document:** The user uploads a PDF or DOCX file.
2. **Text Extraction:** The application extracts text from the uploaded document.
3. **Text Chunking:** The extracted text is divided into smaller chunks.
4. **Embedding Generation:** Each chunk is converted into a numerical vector representation called an embedding.
5. **Data Storage:** Document information, chunks and their embeddings are stored in MySQL.
6. **Question Processing:** When the user asks a question, the application generates an embedding for the question.
7. **Relevant Chunk Retrieval:** Cosine similarity is used to identify the most relevant document chunks.
8. **Answer Generation:** The retrieved content is sent to Google Gemini, which generates an answer using the provided document context.

## 🏗️ Project Architecture

```text
                    User
                     |
                     v
              Web Interface
             (HTML, CSS, JS)
                     |
                     v
              Spring Boot API
                     |
          +----------+----------+
          |                     |
          v                     v
    Document Service       RAG Service
          |                     |
          v                     v
    Text Extraction       Embedding Service
          |                     |
          v                     v
    Text Chunking         Similarity Search
          |                     |
          v                     v
    MySQL Database <---- Relevant Chunks
                                |
                                v
                         Gemini Chat Service
                                |
                                v
                         Generated Answer
```

## ⚙️ Getting Started

### Prerequisites

Install the following before running the application locally:

- Java 21
- MySQL 8 or compatible MySQL version
- Maven (or use the included Maven Wrapper)
- Google Gemini API key

### 1. Clone the Repository

```bash
git clone https://github.com/rohankale14/DocuMind-AI.git
```

```bash
cd DocuMind-AI
```

### 2. Create the MySQL Database

Create a database named:

```sql
CREATE DATABASE documind_ai;
```

### 3. Configure Environment Variables

Set the following environment variables in your IDE or operating system:

| Variable | Description |
|---|---|
| `DB_USERNAME` | Your MySQL username |
| `DB_PASSWORD` | Your MySQL password |
| `GEMINI_API_KEY` | Your Google Gemini API key |

Never commit actual credentials or API keys to GitHub.

### 4. Configure Application Properties

The application uses environment variables for database credentials and Gemini API authentication.

The database connection currently uses:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/documind_ai
```

### 5. Run the Application

Using Maven Wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

Or run the main Spring Boot application class from IntelliJ IDEA.

### 6. Open the Application

Visit:

http://localhost:8080

## 🔗 REST API Endpoints

Base URL: `/api/documents`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Check application health |
| POST | `/upload` | Upload a document |
| GET | `/` | Retrieve all documents |
| GET | `/{id}` | Retrieve document details |
| GET | `/{id}/download` | Download a document |
| DELETE | `/{id}` | Delete a document |
| POST | `/{documentId}/ask` | Ask a question about a document |

## 🔐 Security and Configuration

- Database credentials are supplied through environment variables.
- Gemini API authentication uses an environment variable.
- Do not upload personal API keys, passwords or secret configuration files.
- Keep your local environment configuration private.

## 🚀 Future Improvements

- Dockerize the application using Docker Compose.
- Add cloud deployment support.
- Improve document retrieval and answer evaluation.
- Add user authentication and document-level access control.

## 👨‍💻 Author

**Rohan Kale**

- GitHub: [@rohankale14](https://github.com/rohankale14)
- LinkedIn: [Rohan Kale](https://linkedin.com/in/rohan-kale-a86668239)

---

*DocuMind AI — Making document understanding simpler with AI.*
