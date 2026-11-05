package com.interviewmentor.ui;

import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuizAttempt;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Results screen displayed after submitting a quiz.
 * Shows performance summary, accuracy, time taken, weak areas analysis,
 * and question-by-question review with database explanations.
 */
public class ResultsPanel extends JPanel {

    private final MainFrame mainFrame;

    private QuizAttempt currentAttempt;

    // UI Components
    private JLabel categoryLabel;
    private JLabel totalQValLabel;
    private JLabel correctValLabel;
    private JLabel incorrectValLabel;
    private JLabel accuracyValLabel;
    private JLabel timeValLabel;
    private JPanel weakAreasCard;
    private JPanel reviewCardsContainer;

    public ResultsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);

        initUI();
    }

    private void initUI() {
        // --- 1. Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY_DARK);
        headerPanel.setBorder(new EmptyBorder(20, 28, 20, 28));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel titleLabel = new JLabel("Quiz Results & Performance Analysis");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.WARM_IVORY);

        categoryLabel = new JLabel("Category: General");
        categoryLabel.setFont(UITheme.FONT_BODY);
        categoryLabel.setForeground(UITheme.SAND_BEIGE);

        titleBlock.add(titleLabel);
        titleBlock.add(categoryLabel);
        headerPanel.add(titleBlock, BorderLayout.WEST);

        // Header Actions: Retake & Dashboard
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        headerActions.setOpaque(false);

        JButton retakeBtn = UITheme.createSecondaryButton("Retake Quiz ↺");
        retakeBtn.addActionListener(e -> onRetakeQuiz());

        JButton dashboardBtn = UITheme.createPrimaryButton("Back to Dashboard ⌂");
        dashboardBtn.addActionListener(e -> mainFrame.showDashboard());

        headerActions.add(retakeBtn);
        headerActions.add(dashboardBtn);
        headerPanel.add(headerActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Scrollable Body Content ---
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setBackground(UITheme.BG_LIGHT);
        bodyPanel.setBorder(new EmptyBorder(20, 28, 28, 28));

        // Section A: Metrics Summary Cards
        bodyPanel.add(buildMetricsRow());
        bodyPanel.add(Box.createVerticalStrut(20));

        // Section B: Weak Areas & Performance Feedback Card
        weakAreasCard = buildWeakAreasCard();
        bodyPanel.add(weakAreasCard);
        bodyPanel.add(Box.createVerticalStrut(20));

        // Section C: Detailed Review Section
        bodyPanel.add(buildReviewSection());

        JScrollPane scrollPane = new JScrollPane(bodyPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(UITheme.BG_LIGHT);
        scrollPane.getViewport().setBackground(UITheme.BG_LIGHT);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildMetricsRow() {
        JPanel container = new JPanel(new GridLayout(1, 5, 15, 0));
        container.setOpaque(false);

        totalQValLabel = new JLabel("0", SwingConstants.CENTER);
        correctValLabel = new JLabel("0", SwingConstants.CENTER);
        incorrectValLabel = new JLabel("0", SwingConstants.CENTER);
        accuracyValLabel = new JLabel("0.0%", SwingConstants.CENTER);
        timeValLabel = new JLabel("0s", SwingConstants.CENTER);

        container.add(createResultMetricCard("Total Questions", totalQValLabel, UITheme.TEXT_PRIMARY));
        container.add(createResultMetricCard("Correct Answers", correctValLabel, UITheme.SUCCESS));
        container.add(createResultMetricCard("Incorrect / Skipped", incorrectValLabel, UITheme.DANGER));
        container.add(createResultMetricCard("Accuracy", accuracyValLabel, UITheme.MUTED_MUSTARD));
        container.add(createResultMetricCard("Time Taken", timeValLabel, UITheme.OLIVE_GREEN));

        return container;
    }

    private JPanel createResultMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(UITheme.CARD_BEIGE_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 12, 14, 12)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_STAT_NUMBER);
        valueLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildWeakAreasCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Performance & Weak Areas Analysis");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildReviewSection() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(15, 15));

        JLabel title = new JLabel("Question Explanations & Review");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        reviewCardsContainer = new JPanel();
        reviewCardsContainer.setLayout(new BoxLayout(reviewCardsContainer, BoxLayout.Y_AXIS));
        reviewCardsContainer.setOpaque(false);

        card.add(reviewCardsContainer, BorderLayout.CENTER);
        return card;
    }

    /**
     * Populates the results screen with data from the completed attempt.
     */
    public void displayResults(QuizAttempt attempt, List<Question> questions,
                               Map<Integer, String> userAnswers, Map<Integer, Integer> questionTimes) {
        this.currentAttempt = attempt;

        String catName = attempt.getCategoryName() != null ? attempt.getCategoryName() : ("Category #" + attempt.getCategoryId());
        categoryLabel.setText("Interview Category: " + catName);

        int total = attempt.getTotalQuestions();
        int correct = attempt.getCorrectAnswers();
        int incorrect = total - correct;
        double accuracy = attempt.getAccuracy() != null ? attempt.getAccuracy() : 0.0;
        int duration = attempt.getDurationSeconds() != null ? attempt.getDurationSeconds() : 0;

        totalQValLabel.setText(String.valueOf(total));
        correctValLabel.setText(String.valueOf(correct));
        incorrectValLabel.setText(String.valueOf(incorrect));
        accuracyValLabel.setText(String.format("%.1f%%", accuracy));

        if (duration >= 60) {
            timeValLabel.setText(String.format("%dm %ds", duration / 60, duration % 60));
        } else {
            timeValLabel.setText(duration + "s");
        }

        // --- Populate Weak Areas Analysis ---
        JPanel weakContent = (JPanel) weakAreasCard.getComponent(1);
        weakContent.removeAll();

        List<String> missedDifficulties = new ArrayList<>();
        List<String> missedTopics = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String selected = userAnswers.get(q.getId());
            boolean isCorrect = selected != null && selected.equalsIgnoreCase(q.getCorrectOption());
            if (!isCorrect) {
                String diff = q.getDifficulty() != null ? q.getDifficulty() : "Standard";
                missedDifficulties.add(diff);

                // Extract short summary of question for topic area
                String snippet = q.getQuestionText();
                if (snippet.length() > 65) snippet = snippet.substring(0, 62) + "...";
                missedTopics.add(String.format("Q%d (%s): %s", i + 1, diff, snippet));
            }
        }

        JLabel evaluationLabel = new JLabel();
        evaluationLabel.setFont(UITheme.FONT_SUBHEADER);
        evaluationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        evaluationLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel recommendationLabel = new JLabel();
        recommendationLabel.setFont(UITheme.FONT_BODY);
        recommendationLabel.setForeground(UITheme.TEXT_MUTED);
        recommendationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recommendationLabel.setHorizontalAlignment(SwingConstants.LEFT);

        if (accuracy >= 80.0) {
            evaluationLabel.setText("Status: Interview Ready! Excellent command over " + catName + " concepts.");
            evaluationLabel.setForeground(UITheme.SUCCESS);
            recommendationLabel.setText("Recommendation: Maintain your momentum by reviewing edge cases and exploring advanced interview problems.");
        } else if (accuracy >= 50.0) {
            evaluationLabel.setText("Status: Good Foundation. Moderate proficiency demonstrated in " + catName + ".");
            evaluationLabel.setForeground(UITheme.WARNING);
            recommendationLabel.setText("Recommendation: Review the detailed explanations below for the questions you missed before attempting another test.");
        } else {
            evaluationLabel.setText("Status: Needs Systematic Revision. Foundational gaps identified in " + catName + ".");
            evaluationLabel.setForeground(UITheme.DANGER);
            recommendationLabel.setText("Recommendation: Prioritize core theory and principles of " + catName + " before re-attempting.");
        }

        weakContent.add(evaluationLabel);
        weakContent.add(Box.createVerticalStrut(6));
        weakContent.add(recommendationLabel);

        if (!missedTopics.isEmpty()) {
            weakContent.add(Box.createVerticalStrut(12));
            JLabel missedHeader = new JLabel("Questions Requiring Attention (" + missedTopics.size() + " missed):");
            missedHeader.setFont(UITheme.FONT_BODY_BOLD);
            missedHeader.setForeground(UITheme.TEXT_PRIMARY);
            missedHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            missedHeader.setHorizontalAlignment(SwingConstants.LEFT);
            weakContent.add(missedHeader);
            weakContent.add(Box.createVerticalStrut(6));

            for (String topic : missedTopics) {
                JLabel item = new JLabel("  •  " + topic);
                item.setFont(UITheme.FONT_BODY);
                item.setForeground(UITheme.DANGER);
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setHorizontalAlignment(SwingConstants.LEFT);
                weakContent.add(item);
            }
        }

        // --- Populate Detailed Review Cards ---
        reviewCardsContainer.removeAll();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String selected = userAnswers.get(q.getId());
            boolean isCorrect = selected != null && selected.equalsIgnoreCase(q.getCorrectOption());
            int timeSpent = questionTimes != null ? questionTimes.getOrDefault(q.getId(), 0) : 0;

            reviewCardsContainer.add(createQuestionReviewCard(i + 1, q, selected, isCorrect, timeSpent));
            reviewCardsContainer.add(Box.createVerticalStrut(18));
        }

        revalidate();
        repaint();
    }

    private JPanel createQuestionReviewCard(int qNumber, Question q, String userSelected, boolean isCorrect, int timeSpent) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(UITheme.CARD_BG);
        Color borderColor = isCorrect ? UITheme.SUCCESS : UITheme.DANGER;
        card.setBorder(new CompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));

        // Top Row: Status badge, question title, time
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        String statusText = isCorrect ? "✓ CORRECT" : (userSelected == null ? "✗ SKIPPED" : "✗ INCORRECT");
        JLabel statusBadge = new JLabel(statusText);
        statusBadge.setFont(UITheme.FONT_BODY_BOLD);
        statusBadge.setForeground(isCorrect ? UITheme.SUCCESS : UITheme.DANGER);
        statusBadge.setOpaque(true);
        statusBadge.setBackground(isCorrect ? UITheme.SUCCESS_BG : UITheme.DANGER_BG);
        statusBadge.setBorder(new CompoundBorder(
                new LineBorder(isCorrect ? UITheme.SUCCESS : UITheme.DANGER, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JLabel metaLabel = new JLabel(String.format("Difficulty: %s   |   Time spent: %ds", q.getDifficulty(), timeSpent));
        metaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        metaLabel.setForeground(UITheme.TEXT_MUTED);

        topRow.add(statusBadge, BorderLayout.WEST);
        topRow.add(metaLabel, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        // Center: Question text and options review
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setOpaque(false);

        JLabel qTextLabel = new JLabel(String.format("<html><b>Q%d. %s</b></html>", qNumber, q.getQuestionText()), SwingConstants.LEFT);
        qTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        qTextLabel.setForeground(UITheme.TEXT_PRIMARY);
        qTextLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        qTextLabel.setBorder(new EmptyBorder(8, 0, 10, 0));
        body.add(qTextLabel);

        // Options listing with improved vertical separation
        body.add(createOptionReviewLine("A", q.getOptionA(), q.getCorrectOption(), userSelected));
        body.add(Box.createVerticalStrut(4));
        body.add(createOptionReviewLine("B", q.getOptionB(), q.getCorrectOption(), userSelected));
        body.add(Box.createVerticalStrut(4));
        body.add(createOptionReviewLine("C", q.getOptionC(), q.getCorrectOption(), userSelected));
        body.add(Box.createVerticalStrut(4));
        body.add(createOptionReviewLine("D", q.getOptionD(), q.getCorrectOption(), userSelected));
        body.add(Box.createVerticalStrut(12));

        // Explanation Box
        JPanel expBox = new JPanel(new BorderLayout(6, 6));
        expBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        expBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, expBox.getPreferredSize().height));
        expBox.setBackground(UITheme.CARD_BEIGE_BG);
        expBox.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel expHeader = new JLabel("Explanation:", SwingConstants.LEFT);
        expHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        expHeader.setForeground(UITheme.TEXT_PRIMARY);

        JLabel expText = new JLabel(String.format("<html>%s</html>", q.getExplanation()), SwingConstants.LEFT);
        expText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        expText.setForeground(UITheme.TEXT_PRIMARY);

        expBox.add(expHeader, BorderLayout.NORTH);
        expBox.add(expText, BorderLayout.CENTER);
        body.add(expBox);

        card.add(body, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JLabel createOptionReviewLine(String optionLetter, String optionText, String correctOption, String userSelected) {
        boolean isThisOptionCorrect = optionLetter.equalsIgnoreCase(correctOption);
        boolean isThisOptionUserSelected = optionLetter.equalsIgnoreCase(userSelected);

        String prefix = optionLetter + ". ";
        String suffix = "";
        Color textColor = UITheme.TEXT_PRIMARY;

        if (isThisOptionCorrect) {
            suffix = "   ✔ [Correct Answer]";
            textColor = UITheme.SUCCESS;
        }
        if (isThisOptionUserSelected && !isThisOptionCorrect) {
            suffix = "   ✖ [Your Choice]";
            textColor = UITheme.DANGER;
        } else if (isThisOptionUserSelected && isThisOptionCorrect) {
            suffix = "   ✔ [Your Choice - Correct]";
            textColor = UITheme.SUCCESS;
        }

        JLabel line = new JLabel(prefix + optionText + suffix, SwingConstants.LEFT);
        line.setFont(new Font("Segoe UI", isThisOptionCorrect || isThisOptionUserSelected ? Font.BOLD : Font.PLAIN, 14));
        line.setForeground(textColor);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        if (isThisOptionCorrect) {
            line.setOpaque(true);
            line.setBackground(UITheme.SUCCESS_BG);
            line.setBorder(new CompoundBorder(
                    new LineBorder(UITheme.SUCCESS, 1, true),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        } else if (isThisOptionUserSelected) {
            line.setOpaque(true);
            line.setBackground(UITheme.DANGER_BG);
            line.setBorder(new CompoundBorder(
                    new LineBorder(UITheme.DANGER, 1, true),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        } else {
            line.setOpaque(false);
            line.setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        return line;
    }

    private void onRetakeQuiz() {
        if (currentAttempt != null) {
            Category cat = new Category(currentAttempt.getCategoryId(), currentAttempt.getCategoryName());
            mainFrame.startQuiz(cat);
        }
    }
}

