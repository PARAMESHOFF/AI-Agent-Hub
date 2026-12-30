# AI Agent Hub

An AI-powered web application built using Java Spring Boot and Google Gemini API. AI Agent Hub provides specialized AI assistants for HR queries, document question answering, and content generation through a single platform.

## Features

### 1. HR Assistant
- Answers employee-related HR questions.
- Provides assistance with leave, attendance, onboarding, and payroll-related queries.
- Maintains conversation context for follow-up questions.

### 2. Document Q&A
- Upload PDF documents.
- Extract text from uploaded PDFs.
- Ask questions based on document content.
- Get AI-generated answers using the uploaded document as context.

### 3. Content Generator
- Generate professional emails.
- Create social media posts.
- Generate blog articles and product descriptions.
- Revise existing content based on user instructions.

### 4. User Authentication
- User registration and login.
- Password encryption using BCrypt.
- Session-based authentication.
- Logout functionality.

### 5. Additional Features
- Real-time AI response streaming.
- Markdown-formatted AI responses.
- Conversation history during chat sessions.
- Responsive interface for desktop and mobile devices.
- Clear Chat functionality.

## Technologies Used

| Category | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt |
| AI Integration | Google Gemini API |
| PDF Processing | Apache PDFBox |
| Build Tool | Maven |
| IDE | Spring Tool Suite |

## Project Structure

```text
AI-Agent-Hub/
├── src/
│   ├── main/
│   │   ├── java/com/parameshwar/aiAgentHub/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Prerequisites

Before running the application, install:

- Java Development Kit (JDK) 17
- MySQL 8 or compatible version
- Git
- Google Gemini API key

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/PARAMESHOFF/AI-Agent-Hub.git
```

### 2. Open the Project

Import the cloned project into Spring Tool Suite as an existing Maven project.

### 3. Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE ai_agent_hub;
```

### 4. Configure Environment Variables

The application uses environment variables to protect database credentials and the Gemini API key.

Configure these variables in Windows PowerShell:

```powershell
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
$env:MY_KEY="your_gemini_api_key"
```

Replace the example values with your own credentials.

### 5. Run the Application

From the project directory, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, run the main Spring Boot application class from Spring Tool Suite.

### 6. Open the Application

Visit:

```text
http://localhost:8080
```

Register a new account and log in to access the AI Agent Hub.

## Security Notes

- Never commit actual API keys or database passwords.
- Configure credentials through environment variables.
- Do not share your Gemini API key publicly.

## Future Improvements

- Persistent conversation history.
- Support for additional document formats.
- More specialized AI agents.
- Cloud deployment.
- Enhanced user and conversation management.

## Author

**Parameshwar S.**

- GitHub: https://github.com/PARAMESHOFF
- LinkedIn: https://linkedin.com/in/paramesh0811

---

*Built as a Java Spring Boot project to explore AI integration, backend development, and practical application design.*