<img width="1911" height="923" alt="Screenshot from 2026-04-29 03-18-57" src="https://github.com/user-attachments/assets/783bf7b1-b121-4ebd-8993-a5e9150d684e" /><div align="center">

# 💡 Lumina Learning Platform

**A smart, AI-powered web learning platform that makes education engaging and intelligent.**

[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Ollama](https://img.shields.io/badge/Ollama-AI-black?style=for-the-badge)](https://ollama.com/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven)](https://maven.apache.org/)

[Features](#-features) • [Screenshots](#-screenshots) • [Getting Started](#-getting-started) • [API](#-api-overview) • [Project Structure](#-project-structure)

</div>

---

## ✨ Features

### 🎓 Structured Learning System
Read essays and take quizzes across **5 subjects** at **3 difficulty levels**. Score 7/10 or higher to unlock the next level.

| Subject | Levels Available |
|---|---|
| 📐 Math | Easy → Medium → Hard |
| 📖 History | Easy → Medium → Hard |
| 🧬 Biology | Easy → Medium → Hard |
| 🌍 Geography | Easy → Medium → Hard |
| ✏️ English | Easy → Medium → Hard |

### 🤖 AI-Powered PDF Assistant
Upload any PDF and Lumina will instantly:
- Detect the **subject** and **difficulty level** automatically
- Generate a clean **summary** of the content
- Create **10 practice questions** based on the material
- Let you **chat with your document** in a persistent conversation

### 📊 Score Tracking
Every quiz attempt is saved and tied to your account — view your full history at any time.

### 🔐 Secure Authentication
Session-based login with **BCrypt** password hashing. No plain-text passwords, ever.

---

## 📸 Screenshots

### 🏠 Home / Login Screen
![Home Screen](<img width="1911" height="923" alt="Screenshot from 2026-04-29 03-18-57" src="https://github.com/user-attachments/assets/18c8da93-1f78-41bc-9143-56bbd06aed4a" />
)

### 📚 Subject Selection
![Subject Selection](<img width="1911" height="920" alt="Screenshot from 2026-04-29 03-19-47" src="https://github.com/user-attachments/assets/7ba10bad-0a92-4623-a0e4-ca4428f2d992" />
)

### 📝 Quiz Interface
![Quiz Interface](<img width="1910" height="919" alt="Screenshot from 2026-04-29 03-20-35" src="https://github.com/user-attachments/assets/248f2881-c363-4b4b-a233-0dde9c509dbf" />
)

### 🤖 PDF Chat Assistant
![PDF Assistant](<img width="1839" height="694" alt="image" src="https://github.com/user-attachments/assets/8990972a-0009-4e56-b4ca-807529f49180" />
<img width="1854" height="399" alt="image" src="https://github.com/user-attachments/assets/a5a0b69d-b209-4526-a1c7-39217553a340" />
<img width="1862" height="774" alt="image" src="https://github.com/user-attachments/assets/21e67a33-6ab5-4482-aacc-9dc9f7813391" />


)

### 📊 Score Dashboard
![Score Dashboard](<img width="1909" height="925" alt="Screenshot from 2026-04-29 03-21-03" src="https://github.com/user-attachments/assets/25a4b07c-768a-4200-8e9d-a0619cfe19ae" />)

---

## 🚀 Getting Started

### Prerequisites

Before you begin, make sure you have the following installed:

- ☕ **Java 21+**
- 📦 **Maven 3.8+**
- 🐬 **MySQL 8+**
- 🤖 **[Ollama](https://ollama.com)** (for AI features)

---

### 1. Clone the Repository

```bash
git clone https://github.com/3eka3/lumina.git
cd lumina
```

### 2. Set Up the Database

Run this in your MySQL client — the app will create all tables automatically on first launch:

```sql
CREATE DATABASE lumina_db;
```

### 3. Configure the Application

Open `src/main/resources/application.properties` and update your credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lumina_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YourPasswordHere
```

### 4. Set Up Ollama (AI Features)

Pull the default model and start the server:

```bash
ollama pull phi3:mini
ollama serve
```

> 💡 You can use a different model by changing `ollama.model` in `application.properties`. Larger models give better results but are slower.

### 5. Run the App

```bash
mvn spring-boot:run
```

Open your browser and go to **[http://localhost:8080](http://localhost:8080)** 🎉

---

## 🗂️ Project Structure

```
lumina/
├── src/main/java/com/lumina/
│   ├── config/
│   │   ├── DataSeeder.java          # Seeds all essays & questions on startup
│   │   └── SecurityConfig.java      # Spring Security setup
│   ├── controller/
│   │   ├── AuthController.java      # Register, login, logout
│   │   ├── LearningController.java  # Essays, quizzes, submission
│   │   ├── PdfController.java       # PDF upload, summary, chat
│   │   └── ScoreController.java     # Score history
│   ├── dto/                         # Request body classes
│   ├── model/                       # JPA entities
│   │   ├── User.java
│   │   ├── Essay.java
│   │   ├── Question.java
│   │   ├── Score.java
│   │   ├── PdfSummary.java
│   │   └── PdfChatMessage.java
│   ├── repository/                  # Spring Data JPA repositories
│   └── service/
│       ├── AiService.java           # Ollama API integration
│       ├── AuthService.java         # Auth logic + BCrypt
│       ├── LearningService.java     # Quiz evaluation & progression
│       ├── PdfService.java          # PDF extraction + AI summarization
│       ├── QuestionService.java
│       ├── EssayService.java
│       └── ScoreService.java
├── src/main/resources/
│   ├── application.properties
│   └── static/
│       ├── index.html               # Single-page frontend
│       ├── js/app.js
│       └── css/style.css
└── pom.xml
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.4.3 |
| **Database** | MySQL 8 + Spring Data JPA |
| **Security** | Spring Security (session-based) + BCrypt |
| **AI** | Ollama (local LLM) via Spring WebFlux `WebClient` |
| **PDF Processing** | Apache PDFBox 3.0.1 |
| **Frontend** | Vanilla HTML / CSS / JavaScript |
| **Build** | Maven |

---

## 📡 API Overview

### 🔐 Auth — `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/register` | Create a new account |
| `POST` | `/login` | Log in and start a session |
| `POST` | `/logout` | End the current session |
| `GET` | `/me` | Get the currently logged-in user |

### 📚 Learning — `/api/learning`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/subjects` | List all available subjects |
| `GET` | `/essay/{subject}/{level}` | Fetch the essay for a subject/level |
| `GET` | `/quiz/{subject}/{level}` | Get 10 randomized questions |
| `POST` | `/quiz/submit` | Submit answers and receive a score |

### 🤖 PDF — `/api/pdf`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/upload` | Upload a PDF (max 20 MB) |
| `GET` | `/history` | List all your uploaded PDFs |
| `GET` | `/{id}` | Get a specific PDF summary |
| `POST` | `/{id}/chat` | Send a message about a PDF |
| `GET` | `/{id}/chat` | Get chat history for a PDF |
| `DELETE` | `/{id}/chat` | Clear the chat history |
| `GET` | `/status` | Check if Ollama is running |

---

## ⚙️ Configuration Reference

```properties
# Server
server.port=8080

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/lumina_db
spring.datasource.username=root
spring.datasource.password=YourPassword

# JPA
spring.jpa.hibernate.ddl-auto=update

# Session
server.servlet.session.timeout=30m

# Ollama AI
ollama.url=http://localhost:11434
ollama.model=phi3:mini

# PDF Upload Limit
spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=20MB
```

---

## ⚠️ Known Limitations

- **Scanned PDFs** (image-only) are not supported — text must be digitally embedded
- **Encrypted / password-protected PDFs** will be rejected at upload
- PDF chat context is capped at **4,000 characters** to keep local AI responses fast
- AI response time depends on your hardware and the Ollama model you choose

---

## 🔮 Future Enhancements

- [ ] Add more subjects (Physics, Chemistry, Computer Science)
- [ ] Leaderboard and achievements system
- [ ] Spaced repetition algorithm for quiz scheduling
- [ ] Dark / light theme toggle
- [ ] Export scores to PDF or Excel
- [ ] Support for multiple AI model selection in the UI
- [ ] Admin dashboard for content management

---

## 🤝 Contributing

Contributions are welcome! Feel free to open an issue or submit a pull request.

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

---

## 📬 Contact

**Abdelrhman Ahmed** — [abdelrhmanalsweed@gmail.com](mailto:abdelrhmanalsweed@gmail.com)

GitHub: [@3eka3](https://github.com/3eka3)

---

<div align="center">

Made with ❤️ by Abdelrhman

</div>
