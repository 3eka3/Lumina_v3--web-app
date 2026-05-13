# ✦ Lumina — Smart Learning Platform

> A full-stack student learning platform built with Spring Boot, MySQL, and a local AI engine powered by Ollama. Students study subject essays, take randomized quizzes, and track their progress. Teachers manage content through a dedicated dashboard. PDFs can be uploaded for instant AI-generated summaries and quizzes.

---

## Screenshots

[Login]<img width="1909" height="920" alt="image" src="https://github.com/user-attachments/assets/10a530e0-f4b7-4cbe-81f5-f1e70b98a1d4" />
[Dashboard]<img width="1919" height="922" alt="image" src="https://github.com/user-attachments/assets/5460a845-3d9e-43cc-8f60-d2e3ecc25619" />
[Quiz]<img width="1916" height="923" alt="image" src="https://github.com/user-attachments/assets/e3823797-4b70-4978-9db9-42bccfc67a1e" />
[Teacher]<img width="1916" height="923" alt="image" src="https://github.com/user-attachments/assets/31ee35d1-9fc4-4f69-ae2b-8b9f5b88e6af" />

## Features

### Student
- 5 subjects — Math, History, Biology, Geography, English
- 3 difficulty levels per subject — Easy, Medium, Hard
- Randomized quizzes (10 questions each, `ORDER BY RAND()`)
- Pass threshold: 7/10 to unlock the next level
- Progress map showing which levels are beaten
- Daily streak tracker
- Global leaderboard
- Personal scores with percentage bars
- Settings page — change password, delete account
- PDF upload — AI summary, auto subject/difficulty detection, 10 quiz questions

### Teacher
- Dedicated dashboard with live stats
- Add, edit and delete questions
- Subject/level filter and search on question manager
- View full student score history

### AI (PDF Tool)
- Upload any text-based PDF (up to 20MB)
- Extractive compression — pure Java TF-IDF algorithm reduces large docs before sending to AI
- Local AI via Ollama — no cloud, no API key, no cost
- Auto-detects subject and difficulty level
- Generates structured 3-paragraph summary
- Generates 10 quiz questions with Easy/Medium/Hard tags
- Chat with your PDF — ask questions, AI answers from document content
- Full chat history saved per PDF

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.4 |
| Database | MySQL 8, Hibernate JPA |
| Security | Spring Security 6, BCrypt |
| AI | Ollama (local), phi3:mini model |
| PDF | Apache PDFBox 3.x |
| HTTP Client | Spring WebFlux (WebClient) |
| Frontend | Vanilla JS SPA, HTML5, CSS3 |
| Templates | Thymeleaf |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/lumina/
├── config/
│   ├── SecurityConfig.java          # Spring Security — roles, sessions, CSRF
│   ├── DataSeeder.java              # Seeds 75 questions + 15 essays on startup
│   └── GlobalExceptionHandler.java  # Custom 404/500 error pages
├── model/
│   ├── User.java                    # Users with roles (STUDENT, TEACHER, ADMIN)
│   ├── Question.java                # Quiz questions with subject/level/answer
│   ├── Essay.java                   # Reading material per subject/level
│   ├── Score.java                   # Quiz attempt records
│   ├── PdfSummary.java              # Uploaded PDF metadata + AI output
│   └── PdfChatMessage.java          # Chat history per PDF
├── repository/
│   ├── UserRepository.java
│   ├── QuestionRepository.java      # ORDER BY RAND() for randomized quizzes
│   ├── EssayRepository.java
│   ├── ScoreRepository.java         # Leaderboard, streak, progress queries
│   ├── PdfSummaryRepository.java
│   └── PdfChatRepository.java
├── service/
│   ├── AuthService.java             # Registration, login, BCrypt hashing
│   ├── LearningService.java         # Pass/fail logic, level progression
│   ├── QuestionService.java         # Random question fetching
│   ├── EssayService.java            # Essay fetching
│   ├── ScoreService.java            # Scores, streaks, leaderboard, progress
│   ├── AiService.java               # Ollama WebClient wrapper
│   ├── PdfService.java              # PDF processing pipeline
│   └── EmailService.java            # Optional email (disabled by default)
├── controller/
│   ├── ApiAuthController.java       # POST /api/auth/login|register|logout
│   ├── RegisterController.java      # POST /register (form-based)
│   ├── ViewController.java          # Page routing, role-based redirect
│   ├── LearningController.java      # GET /api/learning/essay|quiz, POST /submit
│   ├── ScoreController.java         # GET /api/scores, /leaderboard, /progress
│   ├── PdfController.java           # POST /api/pdf/upload, chat endpoints
│   ├── TeacherController.java       # GET /api/teacher/stats
│   ├── AdminQuestionController.java # CRUD /teacher/questions
│   └── SettingsController.java      # Password change, account deletion
└── LuminaApplication.java           # Entry point
```

---

## Prerequisites

- Java 21+
- Maven 3.8+
- MySQL 8+
- [Ollama](https://ollama.com) (for PDF AI features)

---

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/your-username/lumina.git
cd lumina
```

### 2. Configure the database

Open `src/main/resources/application.properties` and update these 3 lines:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lumina_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Create a teacher account (after first run)

After the app starts for the first time, run this SQL in MySQL Workbench:

```sql
USE lumina_db;
UPDATE users SET role = 'TEACHER' WHERE username = 'your_username';
```

### 4. Run the application

```bash
mvn spring-boot:run
```

First run will:
- Auto-create all database tables via Hibernate
- Seed 75 questions (15 per subject per level)
- Seed 15 essays (1 per subject per level)

Open your browser at **http://localhost:8080**

---

## AI / PDF Setup (Optional)

The PDF feature requires Ollama running locally.

### Install Ollama (Linux)

```bash
curl -fsSL https://ollama.com/install.sh | sh
ollama pull phi3:mini
ollama serve
```

### Configure Ollama as a service (recommended)

```bash
sudo nano /etc/systemd/system/ollama.service
```

Add under `[Service]`:
```
Environment="OLLAMA_KEEP_ALIVE=60m"
Environment="OLLAMA_GPU_LAYERS=-1"
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable ollama
sudo systemctl start ollama
```

### Install Ollama (Windows/Mac)

Download from [ollama.com](https://ollama.com) and run:
```bash
ollama pull phi3:mini
```

---

## Default Accounts

| Role | How to create |
|------|--------------|
| Student | Register at `/register` |
| Teacher | Register then run the SQL above to set role |

---

## Database Schema

Tables are auto-created by Hibernate on first run:

```
users              — id, username, password (BCrypt), role, created_at
questions          — id, subject, level, prompt, answer
essays             — id, subject, level, title, content
scores             — id, username, subject, level, score, total, attempted_at
pdf_summaries      — id, username, file_name, summary, generated_questions,
                     detected_subject, detected_difficulty, word_count,
                     page_count, extracted_text, created_at
pdf_chat_messages  — id, summary_id, username, role, content, created_at
```

---

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new student |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/logout` | Logout |
| GET  | `/api/auth/me` | Get current session user |

### Learning
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/learning/subjects` | List all subjects |
| GET | `/api/learning/essay/{subject}/{level}` | Get essay |
| GET | `/api/learning/quiz/{subject}/{level}` | Get 10 random questions |
| POST | `/api/learning/quiz/submit` | Submit answers, get score |

### Scores
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/scores` | Personal score history |
| GET | `/api/scores/progress` | Progress map + streak |
| GET | `/api/scores/leaderboard` | Top 10 users |

### PDF
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/pdf/upload` | Upload PDF, returns summary + questions |
| GET  | `/api/pdf/history` | All uploads for current user |
| POST | `/api/pdf/{id}/chat` | Send chat message about a PDF |
| GET  | `/api/pdf/{id}/chat` | Get chat history |
| GET  | `/api/pdf/status` | Check if Ollama is running |

### Teacher (requires TEACHER or ADMIN role)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/teacher/stats` | Dashboard stats |
| POST | `/teacher/questions/create` | Add question |
| POST | `/teacher/questions/{id}/update` | Edit question |
| POST | `/teacher/questions/{id}/delete` | Delete question |

---


## License

This project is for educational purposes.
