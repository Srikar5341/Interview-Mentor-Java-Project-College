package com.interviewmentor.ui;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuizAttempt;
import com.interviewmentor.service.QuizService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Main application window for Interview Mentor desktop application.
 * Utilizes CardLayout to navigate seamlessly between Dashboard, Quiz, and Results screens.
 */
public class MainFrame extends JFrame {

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_QUIZ = "QUIZ";
    public static final String CARD_RESULTS = "RESULTS";

    private final QuizService quizService;
    private final CardLayout cardLayout;
    private final JPanel rootCardPanel;

    private final DashboardPanel dashboardPanel;
    private final QuizPanel quizPanel;
    private final ResultsPanel resultsPanel;

    public MainFrame() {
        super("Interview Mentor — Technical Interview Preparation Trainer");

        // Set modern Look and Feel
        setupLookAndFeel();

        this.quizService = new QuizService();
        this.cardLayout = new CardLayout();
        this.rootCardPanel = new JPanel(cardLayout);

        // Instantiate screens
        this.dashboardPanel = new DashboardPanel(this, quizService);
        this.quizPanel = new QuizPanel(this, quizService);
        this.resultsPanel = new ResultsPanel(this);

        rootCardPanel.add(dashboardPanel, CARD_DASHBOARD);
        rootCardPanel.add(quizPanel, CARD_QUIZ);
        rootCardPanel.add(resultsPanel, CARD_RESULTS);

        setContentPane(rootCardPanel);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 750);
        setMinimumSize(new Dimension(940, 640));
        setLocationRelativeTo(null);

        // Clean database thread shutdown on window close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseManager.shutdown();
            }
        });

        // Initialize dashboard view
        showDashboard();
    }

    private void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored2) {
            }
        }
    }

    /**
     * Navigates back to Dashboard and refreshes performance and category data.
     */
    public void showDashboard() {
        dashboardPanel.reloadDashboardData();
        cardLayout.show(rootCardPanel, CARD_DASHBOARD);
    }

    /**
     * Initiates a new quiz session for the specified category.
     *
     * @param category selected interview category
     */
    public void startQuiz(Category category) {
        try {
            List<Question> questions = quizService.getQuestionsForCategory(category.getId());
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No questions found for " + category.getName() + " in database.",
                        "Empty Category", JOptionPane.WARNING_MESSAGE);
                return;
            }

            quizPanel.startQuiz(category, questions);
            cardLayout.show(rootCardPanel, CARD_QUIZ);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading quiz questions: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Navigates to Results screen upon quiz submission.
     */
    public void showResults(QuizAttempt attempt, List<Question> questions,
                            Map<Integer, String> userAnswers, Map<Integer, Integer> questionTimes) {
        resultsPanel.displayResults(attempt, questions, userAnswers, questionTimes);
        cardLayout.show(rootCardPanel, CARD_RESULTS);
    }
}

