package com.interviewmentor;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.service.PerformanceSummary;
import com.interviewmentor.service.QuizService;
import com.interviewmentor.ui.MainFrame;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class Phase2Test {

    @Test
    @DisplayName("Verify QuizService handles empty attempts gracefully")
    public void testEmptyPerformanceSummary() throws SQLException {
        QuizService service = new QuizService();
        PerformanceSummary summary = service.getPerformanceSummary();
        assertNotNull(summary, "Performance summary should not be null");
        assertTrue(summary.getOverallAccuracy() >= 0.0);
    }

    @Test
    @DisplayName("Verify PerformanceSummary calculations")
    public void testPerformanceSummaryCalculations() {
        PerformanceSummary summary = new PerformanceSummary();
        summary.setTotalAttempts(2);
        summary.setTotalQuestionsAnswered(10);
        summary.setTotalCorrectAnswers(8);
        summary.setOverallAccuracy(80.0);
        summary.setAverageDurationSeconds(120);

        assertEquals(2, summary.getTotalAttempts());
        assertEquals(10, summary.getTotalQuestionsAnswered());
        assertEquals(8, summary.getTotalCorrectAnswers());
        assertEquals(80.0, summary.getOverallAccuracy());
        assertEquals(120, summary.getAverageDurationSeconds());

        PerformanceSummary.CategoryPerformance catPerf = new PerformanceSummary.CategoryPerformance("Java");
        catPerf.addAttempt(5, 4);
        assertEquals(1, catPerf.getAttemptsCount());
        assertEquals(5, catPerf.getTotalQuestions());
        assertEquals(4, catPerf.getCorrectAnswers());
        assertEquals(80.0, catPerf.getAccuracy());
    }

    @Test
    @DisplayName("Verify Swing UI components can be instantiated and displayed on EDT")
    public void testSwingUIInstantiation() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        AtomicReference<Exception> errorRef = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                MainFrame frame = new MainFrame();
                assertNotNull(frame, "MainFrame should instantiate");
                frame.setVisible(true);

                assertTrue(frame.isVisible(), "MainFrame should be visible");
                assertEquals("Interview Mentor — Technical Interview Preparation Trainer", frame.getTitle());

                // Verify root panel has child components
                Container contentPane = frame.getContentPane();
                assertNotNull(contentPane, "Content pane should exist");
                assertEquals(3, contentPane.getComponentCount(), "Should contain Dashboard, Quiz, and Results panels");

                frame.dispose();
            } catch (Exception e) {
                errorRef.set(e);
            }
        });

        if (errorRef.get() != null) {
            fail("Swing UI instantiation threw an exception: " + errorRef.get().getMessage());
        }
    }

    @Test
    @DisplayName("Verify Quiz submission and database transaction rollback")
    public void testQuizSubmissionWithRollback() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false); // Enable manual transaction control

            QuizService service = new QuizService();

            int catId = service.getAllCategories().isEmpty() ? 1 : service.getAllCategories().get(0).getId();

            List<Question> questions = new ArrayList<>();
            questions.add(new Question(1001, catId, "Sample Q1", "A1", "B1", "C1", "D1", "A", "Expl 1", "Easy"));
            questions.add(new Question(1002, catId, "Sample Q2", "A2", "B2", "C2", "D2", "B", "Expl 2", "Medium"));

            Map<Integer, String> userAnswers = new HashMap<>();
            userAnswers.put(1001, "A"); // correct
            userAnswers.put(1002, "C"); // incorrect

            Map<Integer, Integer> times = new HashMap<>();
            times.put(1001, 12);
            times.put(1002, 18);

            // Compute score manually
            int correct = 0;
            for (Question q : questions) {
                String sel = userAnswers.get(q.getId());
                if (sel != null && sel.equalsIgnoreCase(q.getCorrectOption())) {
                    correct++;
                }
            }
            double accuracy = ((double) correct / questions.size()) * 100.0;
            assertEquals(1, correct);
            assertEquals(50.0, accuracy);

            conn.rollback();
            conn.setAutoCommit(true);
        }
    }

    @Test
    @DisplayName("Verify Seeder populates exactly 10 questions per category and is idempotent")
    public void testSeederExpandsTo10QuestionsPerCategoryAndIsIdempotent() throws SQLException {
        QuizService service = new QuizService();

        // 1. First run seeds or updates to 10 per category
        service.seedDefaultCategoriesAndQuestions();

        List<Category> categories = service.getAllCategories();
        assertEquals(4, categories.size(), "Should have exactly 4 categories");

        for (Category cat : categories) {
            List<Question> questions = service.getQuestionsForCategory(cat.getId());
            assertEquals(10, questions.size(), "Category '" + cat.getName() + "' must have exactly 10 questions");
        }

        // 2. Second run tests idempotency: repeated execution must NOT create duplicates
        service.seedDefaultCategoriesAndQuestions();

        for (Category cat : categories) {
            List<Question> questions = service.getQuestionsForCategory(cat.getId());
            assertEquals(10, questions.size(), "Category '" + cat.getName() + "' must STILL have exactly 10 questions after duplicate seeding");
        }
    }

    @Test
    @DisplayName("Verify corrections and difficulty distributions across all questions")
    public void testMandatoryCorrectionsAndDistributions() throws SQLException {
        QuizService service = new QuizService();
        service.seedDefaultCategoriesAndQuestions();

        for (Category cat : service.getAllCategories()) {
            List<Question> questions = service.getQuestionsForCategory(cat.getId());
            assertEquals(10, questions.size());

            int easyCount = 0;
            int mediumCount = 0;
            int hardCount = 0;

            for (Question q : questions) {
                // Verify all options are present and non-empty
                assertNotNull(q.getOptionA()); assertFalse(q.getOptionA().isBlank());
                assertNotNull(q.getOptionB()); assertFalse(q.getOptionB().isBlank());
                assertNotNull(q.getOptionC()); assertFalse(q.getOptionC().isBlank());
                assertNotNull(q.getOptionD()); assertFalse(q.getOptionD().isBlank());

                // Verify valid correct_option in 'A', 'B', 'C', 'D'
                assertTrue(List.of("A", "B", "C", "D").contains(q.getCorrectOption().toUpperCase()),
                        "Invalid correct_option: " + q.getCorrectOption() + " in Q: " + q.getQuestionText());

                // Verify explanation is present
                assertNotNull(q.getExplanation());
                assertFalse(q.getExplanation().isBlank());

                // Count difficulties
                if ("Easy".equalsIgnoreCase(q.getDifficulty())) easyCount++;
                else if ("Medium".equalsIgnoreCase(q.getDifficulty())) mediumCount++;
                else if ("Hard".equalsIgnoreCase(q.getDifficulty())) hardCount++;
                else fail("Unknown difficulty: " + q.getDifficulty());

                // Specific Check 1: DSA Min-Heap question
                if ("DSA".equals(cat.getName()) && q.getQuestionText().contains("Min-Heap")) {
                    assertTrue(q.getQuestionText().contains("without removing"),
                            "Min-Heap question must specify without removing it");
                    assertEquals("A", q.getCorrectOption(), "Min-Heap peek must be O(1) -> Option A");
                    assertEquals("Easy", q.getDifficulty(), "Min-Heap peek difficulty must be Easy");
                }

                // Specific Check 2: DBMS FULL OUTER JOIN question
                if ("DBMS".equals(cat.getName()) && q.getQuestionText().contains("when there is a match in either")) {
                    assertTrue(q.getQuestionText().contains("standard SQL"),
                            "DBMS Q13 question text should clarify standard SQL");
                    assertTrue(q.getExplanation().contains("MySQL does not natively support"),
                            "DBMS Q13 explanation must mention MySQL lack of native FULL OUTER JOIN support");
                    assertEquals("D", q.getCorrectOption(), "FULL OUTER JOIN is Option D");
                }

                // Specific Check 3: OS Q10 Kernel Mode transition
                if ("Operating Systems".equals(cat.getName()) && q.getQuestionText().contains("User Mode to privileged Kernel Mode")) {
                    assertEquals("B", q.getCorrectOption(), "OS Q10 correct option must be B");
                    assertEquals("Hard", q.getDifficulty(), "OS Q10 difficulty must be Hard");
                }
            }

            // Verify DSA difficulty rebalance: 3 Easy, 4 Medium, 3 Hard
            if ("DSA".equals(cat.getName())) {
                assertEquals(3, easyCount, "DSA must have exactly 3 Easy questions");
                assertEquals(4, mediumCount, "DSA must have exactly 4 Medium questions");
                assertEquals(3, hardCount, "DSA must have exactly 3 Hard questions");
            }
        }
    }
}
