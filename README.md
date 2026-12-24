# ⚒️ SpecForge AI — Backend

> From ideas to engineering clarity.

SpecForge AI is an AI-powered Software Requirements Specification (SRS)
generation platform that transforms unstructured project descriptions
into structured, evidence-backed software requirements documents.

It uses a multi-agent architecture to automate requirement extraction,
requirement analysis, stakeholder clarification, document generation,
and quality evaluation.

The system combines local LLM inference with deterministic validation
to improve the reliability and traceability of AI-generated requirements.

## ✨ Features

- Multi-agent AI workflow orchestration
- Automated functional requirement extraction
- Requirement analysis and business rule identification
- Gap detection and stakeholder clarification
- Evidence-backed requirement traceability
- Automated SRS generation, evaluation, and revision
- Asynchronous workflow execution and progress tracking
- Automated UML use case diagram generation
- Markdown and PDF document exporting
- Workflow execution metrics and error monitoring
- Local LLM inference through Ollama

## 🧠 Engineering Concepts

### AI Engineering

- Multi-agent systems
- Prompt engineering
- Structured LLM outputs using JSON Schema
- Evidence grounding
- Human-in-the-loop workflows
- AI output validation
- Self-correction and bounded retries
- LLM-based evaluation

### Backend Engineering

- RESTful API design
- Dependency injection
- Layered architecture
- Asynchronous programming
- Thread pools and concurrency
- Thread safety and synchronization
- Workflow state management
- Exception handling
- DTOs and Java Records
- Strategy and Repository design patterns
- Unit testing and defensive programming

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Spring Boot | Backend framework |
| Maven | Dependency and build management |
| Ollama | Local LLM inference |
| Qwen3 8B | Language model |
| Jackson | JSON serialization and deserialization |
| JSON Schema | Structured AI responses |
| PlantUML | UML diagram generation |
| CommonMark | Markdown processing |
| OpenHTMLtoPDF | PDF generation |
| JUnit 5 | Unit testing |
| SLF4J | Application logging |

## 🔄 System Workflow

```mermaid
flowchart TD
    A[Project Description] --> B[Extraction Agent]
    B --> C[Requirement Analyst Agent]
    C --> D[Gap Analysis Agent]
    D --> E{Clarification Required?}
    E -->|Yes| F[Stakeholder Clarification]
    F --> B
    E -->|No| G[SRS Writer Agent]
    G --> H[SRS Critic Agent]
    H --> I{Revision Required?}
    I -->|Yes| J[SRS Revision]
    J --> H
    I -->|No or Revision Limit Reached| K[Diagram Generation]
    K --> L[SRS Document]
    L --> M[Preview and Export]
```

## 🚀 Getting Started

### Prerequisites

Ensure the following are installed:

- Java 21 or the version specified in `pom.xml`
- Maven
- Ollama
- Graphviz, if required by the PlantUML renderer
- Git

### 1. Clone the repository

```bash
git clone <repository-url>
cd specforge-backend
```

### 2. Download the language model

```bash
ollama pull qwen3:8b
```

### 3. Start Ollama

```bash
ollama serve
```

Skip this step if Ollama is already running.

### 4. Configure the application

Update `src/main/resources/application.properties`
with your Ollama configuration.

```properties
ollama.base-url=http://localhost:11434
ollama.model=qwen3:8b
server.port=8080
```

### 5. Run the backend

```bash
mvn spring-boot:run
```

The backend will be available at:

http://localhost:8080

### 6. Test the API

Use Postman or another REST API client.

Submit a new workflow:

```http
POST /api/workflow/run
Content-Type: application/json
```

Example request:

```json
{
  "description": "A university tutoring platform where students book sessions with available mentors."
}
```

Use the returned workflow ID to monitor the workflow,
submit clarifications, and retrieve the generated document.

## 🧪 Running Tests

```bash
mvn test
```

## 📌 Project Status

SpecForge AI is an actively developed MVP focused on exploring
AI engineering, reliable multi-agent workflows, and modern
software engineering practices.

Current limitations include local LLM performance,
AI response accuracy, and in-memory workflow storage.

