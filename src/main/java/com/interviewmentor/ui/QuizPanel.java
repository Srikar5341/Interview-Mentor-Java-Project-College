package com.interviewmentor.ui;

import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuizAttempt;
import com.interviewmentor.service.QuizService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Quiz taking screen displaying one question at a time with a live response timer,
 * progress bar, option selection, and navigation controls.
 */
public class QuizPanel extends JPanel {

    private final MainFrame mainFrame;
    private final QuizService quizService;

    // Quiz Session State
    private Category currentCategory;
    private List<Question> questions;
    private int currentIndex = 0;
    private final Map<Integer, String> userAnswers = new HashMap<>(); // questionId -> "A", "B", "C", "D"
    private final Map<Integer, Integer> questionTimes = new HashMap<>(); // questionId -> time spent in seconds
    private int currentQuestionElapsedSeconds = 0;
    private int totalElapsedSeconds = 0;
    private LocalDateTime startedAt;
    private Timer quizTimer;

    // UI Components
    private JLabel categoryTitleLabel;
    private JLabel progressTextLabel;
    private JProgressBar progressBar;
    private JLabel timerLabel;

    private JLabel difficultyBadge;
    private JTextArea questionTextArea;

    private JRadioButton optionARadio;
    private JRadioButton optionBRadio;
    private JRadioButton optionCRadio;
    private JRadioButton optionDRadio;
    private ButtonGroup optionsGroup;

    private JButton prevButton;
    private JButton nextButton;
    private JButton submitButton;

    public QuizPanel(MainFrame mainFrame, QuizService quizService) {
        this.mainFrame = mainFrame;
        this.quizService = quizService;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);

        initUI();
    }

    private void initUI() {
        // --- 1. Top Header Bar ---
        JPanel topBar = new JPanel(new BorderLayout(15, 10));
        topBar.setBackground(UITheme.PRIMARY_DARK);
        topBar.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel leftHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        leftHeader.setOpaque(false);

        categoryTitleLabel = new JLabel("Interview Quiz — Category");
        categoryTitleLabel.setFont(UITheme.FONT_HEADER);
        categoryTitleLabel.setForeground(UITheme.WARM_IVORY);

        progressTextLabel = new JLabel("Question 1 of 1");
        progressTextLabel.setFont(UITheme.FONT_BODY);
        progressTextLabel.setForeground(UITheme.SAND_BEIGE);

        leftHeader.add(categoryTitleLabel);
        leftHeader.add(progressTextLabel);
        topBar.add(leftHeader, BorderLayout.WEST);

        // Timer Badge on Right (Olive Green with Muted Mustard accent)
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeader.setOpaque(false);

        timerLabel = new JLabel("⏱️ 00:00", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        timerLabel.setForeground(UITheme.WARM_IVORY);
        timerLabel.setBackground(new Color(0x3E, 0x48, 0x20));
        timerLabel.setOpaque(true);
        timerLabel.setBorder(new CompoundBorder(
                new LineBorder(UITheme.MUTED_MUSTARD, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));

        JButton quitButton = UITheme.createSecondaryButton("Exit Quiz");
        quitButton.addActionListener(e -> onExitQuiz());

        rightHeader.add(timerLabel);
        rightHeader.add(quitButton);
        topBar.add(rightHeader, BorderLayout.EAST);

        // Progress bar running across bottom of topBar (Muted mustard progress indicator)
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progressBar.setForeground(UITheme.MUTED_MUSTARD);
        progressBar.setBackground(new Color(0x3E, 0x48, 0x20));
        progressBar.setBorder(new LineBorder(new Color(0x35, 0x3E, 0x1B), 1));
        progressBar.setPreferredSize(new Dimension(800, 22));

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.add(topBar, BorderLayout.CENTER);
        headerWrapper.add(progressBar, BorderLayout.SOUTH);
        add(headerWrapper, BorderLayout.NORTH);

        // --- 2. Main Question Card Area ---
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(UITheme.BG_LIGHT);
        centerWrapper.setBorder(new EmptyBorder(16, 24, 20, 24));

        JPanel questionCard = UITheme.createCardPanel();
        questionCard.setLayout(new BorderLayout(16, 16));

        // Question Header: Difficulty Badge
        JPanel qHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        qHeader.setOpaque(false);

        difficultyBadge = new JLabel("Difficulty: Easy");
        difficultyBadge.setFont(UITheme.FONT_SMALL);
        difficultyBadge.setOpaque(true);
        difficultyBadge.setBorder(new CompoundBorder(
                new LineBorder(UITheme.SUCCESS, 1, true),
                new EmptyBorder(5, 12, 5, 12)
        ));
        difficultyBadge.setBackground(UITheme.SUCCESS_BG);
        difficultyBadge.setForeground(UITheme.SUCCESS);
        qHeader.add(difficultyBadge);
        questionCard.add(qHeader, BorderLayout.NORTH);

        // Question Text (increased font size)
        questionTextArea = new JTextArea();
        questionTextArea.setFont(new Font("Segoe UI", Font.BOLD, 17));
        questionTextArea.setForeground(UITheme.TEXT_PRIMARY);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setEditable(false);
        questionTextArea.setOpaque(false);
        questionTextArea.setBorder(new EmptyBorder(6, 6, 12, 6));

        JScrollPane qScrollPane = new JScrollPane(questionTextArea);
        qScrollPane.setBorder(null);
        qScrollPane.setOpaque(false);
        qScrollPane.getViewport().setOpaque(false);

        // Options Panel: 4 Radio options grouped vertically with consistent, moderate spacing
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);

        optionsGroup = new ButtonGroup();
        optionARadio = createOptionRadioButton("A");
        optionBRadio = createOptionRadioButton("B");
        optionCRadio = createOptionRadioButton("C");
        optionDRadio = createOptionRadioButton("D");

        optionsGroup.add(optionARadio);
        optionsGroup.add(optionBRadio);
        optionsGroup.add(optionCRadio);
        optionsGroup.add(optionDRadio);

        optionsPanel.add(optionARadio);
        optionsPanel.add(optionBRadio);
        optionsPanel.add(optionCRadio);
        optionsPanel.add(optionDRadio);

        // Content panel anchoring question and options to the top
        JPanel contentTop = new JPanel();
        contentTop.setLayout(new BoxLayout(contentTop, BoxLayout.Y_AXIS));
        contentTop.setOpaque(false);
        contentTop.add(qScrollPane);
        contentTop.add(Box.createVerticalStrut(14));
        contentTop.add(optionsPanel);

        JPanel cardBody = new JPanel(new BorderLayout());
        cardBody.setOpaque(false);
        cardBody.add(contentTop, BorderLayout.NORTH);

        questionCard.add(cardBody, BorderLayout.CENTER);

        // --- 3. Bottom Navigation Controls inside Card ---
        JPanel navPanel = new JPanel(new BorderLayout(15, 0));
        navPanel.setOpaque(false);
        navPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        prevButton = UITheme.createSecondaryButton("◀ Previous");
        prevButton.setPreferredSize(new Dimension(140, 42));
        prevButton.addActionListener(e -> onPreviousQuestion());

        nextButton = UITheme.createPrimaryButton("Next ▶");
        nextButton.setPreferredSize(new Dimension(140, 42));
        nextButton.addActionListener(e -> onNextQuestion());

        submitButton = UITheme.createPrimaryButton("Submit Quiz ✔");
        submitButton.setPreferredSize(new Dimension(160, 42));
        submitButton.addActionListener(e -> onSubmitQuiz());

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtons.setOpaque(false);
        rightButtons.add(nextButton);
        rightButtons.add(submitButton);

        navPanel.add(prevButton, BorderLayout.WEST);
        navPanel.add(rightButtons, BorderLayout.EAST);
        questionCard.add(navPanel, BorderLayout.SOUTH);

        centerWrapper.add(questionCard, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JRadioButton createOptionRadioButton(String optionKey) {
        JRadioButton rb = new JRadioButton();
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        rb.setForeground(UITheme.TEXT_PRIMARY);
        rb.setBackground(UITheme.CARD_BG);
        rb.setFocusPainted(false);
        rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rb.setOpaque(true);
        rb.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        rb.addItemListener(e -> {
            if (rb.isSelected()) {
                rb.setBackground(UITheme.SUCCESS_BG);
                rb.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.OLIVE_GREEN, 2, true),
                        new EmptyBorder(11, 15, 11, 15)
                ));
                rb.setFont(new Font("Segoe UI", Font.BOLD, 15));
                saveCurrentSelection(optionKey);
            } else {
                rb.setBackground(UITheme.CARD_BG);
                rb.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.BORDER_COLOR, 1, true),
                        new EmptyBorder(12, 16, 12, 16)
                ));
                rb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            }
        });
        return rb;
    }

    /**
     * Initializes a fresh quiz session for the given category.
     */
    public void startQuiz(Category category, List<Question> questionList) {
        this.currentCategory = category;
        this.questions = questionList;
        this.currentIndex = 0;
        this.userAnswers.clear();
        this.questionTimes.clear();
        this.currentQuestionElapsedSeconds = 0;
        this.totalElapsedSeconds = 0;
        this.startedAt = LocalDateTime.now();

        categoryTitleLabel.setText("Interview Quiz — " + category.getName());
        progressBar.setMinimum(0);
        progressBar.setMaximum(questions.size());
        progressBar.setValue(1);
        progressBar.setString(String.format("Question 1 of %d  (%.0f%% Completed)", questions.size(), (100.0 / questions.size())));

        if (quizTimer != null && quizTimer.isRunning()) {
            quizTimer.stop();
        }

        // Live 1-second response timer
        quizTimer = new Timer(1000, e -> {
            totalElapsedSeconds++;
            currentQuestionElapsedSeconds++;
            int mins = totalElapsedSeconds / 60;
            int secs = totalElapsedSeconds % 60;
            timerLabel.setText(String.format("⏱️ %02d:%02d", mins, secs));
        });
        quizTimer.start();

        displayQuestion(0);
    }

    private void displayQuestion(int index) {
        if (questions == null || index < 0 || index >= questions.size()) {
            return;
        }

        // Record time spent on previous question before moving
        if (currentIndex < questions.size()) {
            Question prevQ = questions.get(currentIndex);
            int prevTime = questionTimes.getOrDefault(prevQ.getId(), 0);
            questionTimes.put(prevQ.getId(), prevTime + currentQuestionElapsedSeconds);
        }
        currentQuestionElapsedSeconds = 0;
        currentIndex = index;

        Question q = questions.get(index);

        int currentNum = index + 1;
        int totalNum = questions.size();
        progressTextLabel.setText(String.format("Question %d of %d", currentNum, totalNum));
        progressBar.setValue(currentNum);
        progressBar.setString(String.format("Question %d of %d  (%.0f%% Completed)", currentNum, totalNum, (currentNum * 100.0) / totalNum));

        // Difficulty badge styling
        String diff = q.getDifficulty() != null ? q.getDifficulty() : "Standard";
        difficultyBadge.setText("Difficulty: " + diff);
        if ("Easy".equalsIgnoreCase(diff)) {
            difficultyBadge.setForeground(UITheme.SUCCESS);
            difficultyBadge.setBackground(UITheme.SUCCESS_BG);
            difficultyBadge.setBorder(new CompoundBorder(new LineBorder(UITheme.SUCCESS, 1, true), new EmptyBorder(4, 10, 4, 10)));
        } else if ("Medium".equalsIgnoreCase(diff)) {
            difficultyBadge.setForeground(UITheme.WARNING);
            difficultyBadge.setBackground(UITheme.WARNING_BG);
            difficultyBadge.setBorder(new CompoundBorder(new LineBorder(UITheme.WARNING, 1, true), new EmptyBorder(4, 10, 4, 10)));
        } else {
            difficultyBadge.setForeground(UITheme.DANGER);
            difficultyBadge.setBackground(UITheme.DANGER_BG);
            difficultyBadge.setBorder(new CompoundBorder(new LineBorder(UITheme.DANGER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        }

        questionTextArea.setText(q.getQuestionText());

        // Update Option Texts
        optionsGroup.clearSelection();
        optionARadio.setText("A.  " + q.getOptionA());
        optionBRadio.setText("B.  " + q.getOptionB());
        optionCRadio.setText("C.  " + q.getOptionC());
        optionDRadio.setText("D.  " + q.getOptionD());

        // Restore previously selected option if any
        String existingAnswer = userAnswers.get(q.getId());
        if (existingAnswer != null) {
            switch (existingAnswer.toUpperCase()) {
                case "A": optionARadio.setSelected(true); break;
                case "B": optionBRadio.setSelected(true); break;
                case "C": optionCRadio.setSelected(true); break;
                case "D": optionDRadio.setSelected(true); break;
            }
        }

        // Navigation button states
        prevButton.setEnabled(currentIndex > 0);
        nextButton.setEnabled(currentIndex < questions.size() - 1);
    }

    private void saveCurrentSelection(String optionKey) {
        if (questions != null && currentIndex < questions.size()) {
            Question q = questions.get(currentIndex);
            userAnswers.put(q.getId(), optionKey);
        }
    }

    private void onPreviousQuestion() {
        if (currentIndex > 0) {
            displayQuestion(currentIndex - 1);
        }
    }

    private void onNextQuestion() {
        if (currentIndex < questions.size() - 1) {
            displayQuestion(currentIndex + 1);
        }
    }

    private void onSubmitQuiz() {
        // Record final question time
        if (currentIndex < questions.size()) {
            Question currentQ = questions.get(currentIndex);
            int prevTime = questionTimes.getOrDefault(currentQ.getId(), 0);
            questionTimes.put(currentQ.getId(), prevTime + currentQuestionElapsedSeconds);
        }

        int answeredCount = userAnswers.size();
        int total = questions.size();
        int unanswered = total - answeredCount;

        String confirmMessage;
        if (unanswered > 0) {
            confirmMessage = String.format("You have %d unanswered question(s) out of %d.\nAre you sure you want to submit the quiz now?",
                    unanswered, total);
        } else {
            confirmMessage = "Are you sure you want to submit your answers?";
        }

        int choice = JOptionPane.showConfirmDialog(this, confirmMessage, "Confirm Quiz Submission", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // Stop timer
        if (quizTimer != null) {
            quizTimer.stop();
        }

        LocalDateTime completedAt = LocalDateTime.now();

        try {
            QuizAttempt attempt = quizService.submitQuiz(
                    currentCategory.getId(),
                    startedAt,
                    completedAt,
                    totalElapsedSeconds,
                    questions,
                    userAnswers,
                    questionTimes
            );
            attempt.setCategoryName(currentCategory.getName());

            // Navigate to Results Screen
            mainFrame.showResults(attempt, questions, userAnswers, questionTimes);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save quiz attempt: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExitQuiz() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to leave? Your quiz attempt will not be saved.",
                "Exit Quiz", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            if (quizTimer != null) {
                quizTimer.stop();
            }
            mainFrame.showDashboard();
        }
    }
}

