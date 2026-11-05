package com.interviewmentor;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuestionResponse;
import com.interviewmentor.model.QuizAttempt;
import com.interviewmentor.repository.CategoryRepository;
import com.interviewmentor.repository.QuestionRepository;
import com.interviewmentor.repository.ResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class Phase1Test {

    @Test
    @DisplayName("Verify Database Connection can be established")
    public void testDatabaseConnection() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");
            assertEquals("interview_mentor", conn.getCatalog(), "Catalog should be interview_mentor");
        }
    }

    @Test
    @DisplayName("Verify Schema contains all four required tables")
    public void testRequiredTablesExist() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            Set<String> tableNames = new HashSet<>();

            try (ResultSet rs = metaData.getTables("interview_mentor", null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tableNames.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }

            assertTrue(tableNames.contains("categories"), "categories table must exist");
            assertTrue(tableNames.contains("questions"), "questions table must exist");
            assertTrue(tableNames.contains("quiz_attempts"), "quiz_attempts table must exist");
            assertTrue(tableNames.contains("question_responses"), "question_responses table must exist");
        }
    }

    @Test
    @DisplayName("Verify CategoryRepository retrieves categories without SQL error")
    public void testCategoryRepositoryRetrieval() throws SQLException {
        CategoryRepository repo = new CategoryRepository();
        List<Category> categories = repo.getAllCategories();
        assertNotNull(categories, "Retrieved categories list should not be null");
    }

    @Test
    @DisplayName("Verify QuestionRepository queries without SQL error")
    public void testQuestionRepositoryQueries() throws SQLException {
        QuestionRepository repo = new QuestionRepository();
        List<Question> questions = repo.getQuestionsByCategoryId(1);
        assertNotNull(questions, "Questions list should not be null");

        Question question = repo.getQuestionById(1);
        if (question != null) {
            assertEquals(1, question.getId(), "Retrieved question ID should match requested ID");
        }
    }

    @Test
    @DisplayName("Verify ResultRepository getQuizAttempts query executes cleanly")
    public void testResultRepositoryRetrieval() throws SQLException {
        ResultRepository repo = new ResultRepository();
        List<QuizAttempt> attempts = repo.getQuizAttempts();
        assertNotNull(attempts, "Quiz attempts list should not be null");
    }

    @Test
    @DisplayName("Verify Model encapsulation and constructors")
    public void testModelClasses() {
        Category category = new Category(1, "Core Java");
        assertEquals(1, category.getId());
        assertEquals("Core Java", category.getName());

        Question question = new Question(1, 1, "What is JVM?", "A", "B", "C", "D", "A", "JVM is Java Virtual Machine", "Easy");
        assertEquals(1, question.getId());
        assertEquals(1, question.getCategoryId());
        assertEquals("A", question.getCorrectOption());
        assertEquals("Easy", question.getDifficulty());

        LocalDateTime now = LocalDateTime.now();
        QuizAttempt attempt = new QuizAttempt(1, 1, now, now.plusMinutes(5), 10, 8, 80.0, 300);
        assertEquals(10, attempt.getTotalQuestions());
        assertEquals(8, attempt.getCorrectAnswers());
        assertEquals(80.0, attempt.getAccuracy());

        QuestionResponse response = new QuestionResponse(1, 1, 1, "A", true, 15);
        assertEquals("A", response.getSelectedOption());
        assertTrue(response.isCorrect());
        assertEquals(15, response.getResponseTimeSeconds());
    }
}

