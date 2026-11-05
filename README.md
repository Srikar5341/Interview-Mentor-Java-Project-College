# Interview Mentor 🎯
### Technical Interview Preparation Trainer

Interview Mentor is a Java-based desktop application designed to help Computer Science students prepare for technical interviews through structured, topic-specific quizzes and performance analysis.

The application provides an interactive quiz environment, tracks individual performance, identifies weak areas, and offers detailed explanations to help users understand their mistakes and improve their technical knowledge.

---

## 🚀 Features

### 1. Interactive Dashboard
- Browse available interview categories:
  - Java
  - Data Structures & Algorithms (DSA)
  - Database Management Systems (DBMS)
  - Operating Systems
- View previous quiz performance.
- Track overall accuracy and average quiz duration.
- Access historical quiz attempts.
- Load sample interview questions.

### 2. Interactive Quiz System
- Multiple-choice technical interview questions.
- Difficulty classification: Easy, Medium, and Hard.
- One-question-at-a-time interface.
- Previous and Next navigation.
- Automatic answer preservation when navigating.
- Live quiz timer.
- Question completion progress indicator.
- Confirmation before quiz submission.

### 3. Results & Performance Analysis
- Total questions and correct answers.
- Incorrect and skipped question tracking.
- Accuracy percentage and time taken.
- Detailed question-by-question review.
- Correct answer and selected answer comparison.
- Explanations for individual questions.
- Identification of weak areas.
- Personalized preparation recommendations.

### 4. Performance Tracking
- Persistent quiz attempt history.
- Category-wise performance tracking.
- Overall accuracy calculations.
- Average quiz duration.
- Identification of strong and weak categories.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| GUI Framework | Java Swing |
| Database | MySQL 8.0 |
| Database Connectivity | JDBC |
| Build Tool | Apache Maven |
| Testing Framework | JUnit 5 |
| UI Styling | Custom Swing components |

---

## 🏗️ Application Architecture

Interview Mentor follows a layered architecture to maintain separation of concerns, modularity, and maintainability.

```text
InterviewMentor/
│
├── pom.xml
├── .env.example
├── .gitignore
├── README.md
│
└── src/
    ├── main/
    │   ├── java/com/interviewmentor/
    │   │   │
    │   │   ├── Main.java
    │   │   │
    │   │   ├── database/
    │   │   │   └── DatabaseManager.java
    │   │   │
    │   │   ├── model/
    │   │   │   ├── Category.java
    │   │   │   ├── Question.java
    │   │   │   ├── QuizAttempt.java
    │   │   │   └── QuestionResponse.java
    │   │   │
    │   │   ├── repository/
    │   │   │   ├── CategoryRepository.java
    │   │   │   ├── QuestionRepository.java
    │   │   │   └── ResultRepository.java
    │   │   │
    │   │   ├── service/
    │   │   │   ├── QuizService.java
    │   │   │   └── PerformanceSummary.java
    │   │   │
    │   │   └── ui/
    │   │       ├── UITheme.java
    │   │       ├── MainFrame.java
    │   │       ├── DashboardPanel.java
    │   │       ├── QuizPanel.java
    │   │       └── ResultsPanel.java
    │   │
    │   └── resources/
    │       └── application.properties
    │
    └── test/
        └── java/com/interviewmentor/
            ├── Phase1Test.java
            └── Phase2Test.java
```

### Architectural Layers

- **Presentation Layer:** Java Swing components responsible for the user interface and navigation.
- **Service Layer:** Handles quiz orchestration, performance calculations, and business logic.
- **Repository Layer:** Manages database operations using JDBC and parameterized SQL queries.
- **Model Layer:** Represents application entities and their associated data.
- **Database Layer:** Provides reusable MySQL connectivity and configuration management.

---

## 🗄️ Database Design

The application uses MySQL for persistent storage.

The database is named `interview_mentor` and uses the following tables:

| Table | Purpose |
|---|---|
| `categories` | Stores interview categories |
| `questions` | Stores questions, options, answers, explanations, and difficulty |
| `quiz_attempts` | Stores completed quiz attempts and performance metrics |
| `question_responses` | Stores individual answers and response times |

Quiz attempts and individual responses are persisted so that performance history remains available across application sessions.

---

## ⚙️ Getting Started

### Prerequisites

Ensure the following are installed:

- Java Development Kit (JDK) 17 or later
- Apache Maven
- MySQL Server 8.0 or compatible version
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Srikar5341/Interview-Mentor.git
cd Interview-Mentor
```

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE interview_mentor;
```

Ensure the required tables exist:

- categories
- questions
- quiz_attempts
- question_responses

The application expects the database schema described above.

### 3. Configure Environment Variables

Create a `.env` file in the project root using `.env.example` as a template.

Configure your local database credentials:

```env
DB_URL=jdbc:mysql://localhost:3306/interview_mentor?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USER=your_mysql_username
DB_PASSWORD=your_mysql_password
```

**Important:** Never commit your `.env` file or database credentials to GitHub.

### 4. Build the Project

```bash
mvn clean compile
```

### 5. Run the Application

```bash
mvn exec:java
```

### 6. Run Tests

```bash
mvn clean test
```

---

## 🧪 Testing

The project includes automated unit and integration tests using JUnit 5.

Testing covers:

- Database connectivity and schema validation.
- Repository operations.
- Model encapsulation.
- Performance calculation logic.
- Quiz result persistence and transaction handling.
- Swing UI component initialization.

Run the complete test suite using:

```bash
mvn clean test
```

---

## 🖥️ Application Preview

Screenshots of the application can be added here to demonstrate the dashboard, quiz interface, and performance analysis.

| Dashboard | Quiz Interface |
|---|---|
| Add dashboard screenshot here | Add quiz screenshot here |

| Results & Performance Analysis |
|---|
| Add results screenshot here |

---

## 🎯 Project Objectives

- Apply Java Object-Oriented Programming concepts in a practical application.
- Understand JDBC-based database integration.
- Implement modular software architecture.
- Develop an interactive desktop application using Swing.
- Practise SQL queries and relational database operations.
- Apply data-driven performance analysis.

---

## 👨‍💻 Development

**Project:** Interview Mentor – Technical Interview Preparation Trainer

**Language:** Java

**Department:** Computer Science & Engineering – Cybersecurity

**Institution:** Narsimha Reddy Engineering College

---

## 📜 License

This project was developed for academic and educational purposes.



