# Interview Mentor — Technical Interview Preparation Trainer

Interview Mentor is a college-level desktop application developed in Java with MySQL JDBC and Java Swing.

## Project Structure

```
InterviewMentor/
├── pom.xml                                                 # Maven configuration with MySQL Connector/J & JUnit 5
├── README.md                                               # Documentation, architecture, setup & execution guide
├── .gitignore                                              # Excludes target/, .env, credentials, IDE artifacts
├── .env.example                                            # Template for local environment configuration
├── .env                                                    # Local credentials (ignored by git)
└── src/
    ├── main/
    │   ├── java/com/interviewmentor/
    │   │   ├── Main.java                                   # Application entry point (Swing GUI & CLI fallback)
    │   │   ├── database/
    │   │   │   └── DatabaseManager.java                    # Reusable JDBC manager with .env loader
    │   │   ├── model/
    │   │   │   ├── Category.java                           # Model for categories table
    │   │   │   ├── Question.java                           # Model for questions table
    │   │   │   ├── QuizAttempt.java                        # Model for quiz_attempts table
    │   │   │   └── QuestionResponse.java                   # Model for question_responses table
    │   │   ├── repository/
    │   │   │   ├── CategoryRepository.java                 # Category queries and insertion
    │   │   │   ├── QuestionRepository.java                 # Question queries and insertion
    │   │   │   └── ResultRepository.java                   # Quiz attempts & responses persistence
    │   │   ├── service/
    │   │   │   ├── QuizService.java                        # Business logic, statistics, quiz session handling
    │   │   │   └── PerformanceSummary.java                 # Aggregated metrics & weak areas DTO
    │   │   └── ui/
    │   │       ├── UITheme.java                            # Color palette, custom fonts, styled button helpers
    │   │       ├── MainFrame.java                          # Top-level window with CardLayout navigation
    │   │       ├── DashboardPanel.java                     # Dashboard (categories, stats, history)
    │   │       ├── QuizPanel.java                          # Interactive quiz runner (1 Q at a time, timer)
    │   │       └── ResultsPanel.java                       # Results, score, explanations, weak areas analysis
    │   └── resources/
    │       └── application.properties                      # Default configuration fallback
    └── test/
        └── java/com/interviewmentor/
            ├── Phase1Test.java                             # Phase 1 integration and schema tests
            └── Phase2Test.java                             # Phase 2 service, calculations & UI tests
```

## Technology Stack

- **Java 17+** (Target release: 17)
- **Java Swing** (Clean, modern desktop interface with `CardLayout`)
- **Maven** (Build and dependency management)
- **MySQL Connector/J 8.3.0** (JDBC driver)
- **MySQL Server 8.0**
- **JUnit 5** (Comprehensive unit and integration testing)

---

## Phase 2 GUI Features

### 1. Modern Dashboard (`DashboardPanel`)
- **Header**: Application title ("Interview Mentor") with subtitle, connection state, and action buttons.
- **Available Interview Categories**: Grid display of available categories (`Java`, `DSA`, `DBMS`, `Operating Systems`) showing real-time question counts.
- **Start Quiz**: Prominently styled action button to initiate the quiz for the selected category.
- **Graceful Empty State**: If the database is initially empty, displays an informative prompt with a "Load Sample Questions" button that safely populates categories and curated interview questions without duplicates.
- **Previous Performance Summary**: 4 metric cards displaying Quizzes Taken, Questions Answered, Overall Accuracy %, and Average Duration.
- **Weak Areas & Insights**: Identifies categories needing improvement (< 60% accuracy) and highlights strong areas.
- **Quiz History Table**: Scrollable JTable displaying past attempts (Attempt ID, Category, Date/Time, Score, Accuracy, Duration).

### 2. Interactive Quiz Interface (`QuizPanel`)
- **One Question at a Time**: Centered card layout with difficulty badges (Easy, Medium, Hard).
- **Four Multiple-Choice Options**: Clear radio button selection with immediate visual highlight.
- **Question Progress Indicator**: "Question X of Y" label with synchronized JProgressBar.
- **Live Response Timer**: Per-second elapsed timer badge (e.g. `⏱️ 01:24`) and tracks exact per-question response times.
- **Navigation**: "Previous" and "Next" buttons with automatic boundary disabling.
- **Submission with Confirmation**: Warns if questions remain unanswered before saving.

### 3. Results & Performance Review (`ResultsPanel`)
- **Performance Overview Cards**: Total Questions, Correct Answers, Incorrect/Skipped, Accuracy %, Time Taken.
- **Weak Areas Analysis**: Dynamically analyzes missed questions, highlights difficult concepts requiring attention, and gives actionable preparation advice.
- **Detailed Question Review**: Comprehensive scrollable review cards displaying:
  - User's selected option vs Correct answer with ✓ / ✗ visual cues.
  - Detailed database-stored explanation for every question.
- **Quick Actions**: "Retake Quiz" (starts fresh quiz in same category) or "Back to Dashboard" (refreshes dashboard stats).

---

## How to Build and Run

### 1. Compile the Project
```bash
mvn clean compile
```

### 2. Run All Unit & Integration Tests (10 tests)
```bash
mvn test
```

### 3. Launch Desktop GUI Application
```bash
mvn compile exec:java
```

### 4. Run Console Verification Mode (Headless / CLI)
```bash
mvn compile exec:java -Dexec.args="--cli"
```


