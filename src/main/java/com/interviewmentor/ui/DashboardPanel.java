package com.interviewmentor.ui;

import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuizAttempt;
import com.interviewmentor.service.PerformanceSummary;
import com.interviewmentor.service.QuizService;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dashboard screen displaying available categories, start quiz action,
 * performance metrics summary, and previous quiz attempts history.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final QuizService quizService;

    // Components to update on data reload
    private JPanel categoriesContainer;
    private JLabel totalQuizzesLabel;
    private JLabel totalQuestionsLabel;
    private JLabel overallAccuracyLabel;
    private JLabel avgTimeLabel;
    private JPanel weakAreasPanel;
    private DefaultTableModel historyTableModel;
    private JLabel historyEmptyLabel;
    private JScrollPane historyScrollPane;

    private Category selectedCategory = null;
    private ButtonGroup categoryButtonGroup = new ButtonGroup();

    public DashboardPanel(MainFrame mainFrame, QuizService quizService) {
        this.mainFrame = mainFrame;
        this.quizService = quizService;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);

        initUI();
    }

    private void initUI() {
        // --- 1. Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY_DARK);
        headerPanel.setBorder(new EmptyBorder(20, 28, 20, 28));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel titleLabel = new JLabel("Interview Mentor");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.WARM_IVORY);

        JLabel subtitleLabel = new JLabel("Technical Interview Preparation Trainer — Computer Science & Engineering");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.SAND_BEIGE);

        titleBlock.add(titleLabel);
        titleBlock.add(subtitleLabel);
        headerPanel.add(titleBlock, BorderLayout.WEST);

        // Header Action: Refresh / Load Sample Questions
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        headerActions.setOpaque(false);

        JButton seedButton = UITheme.createSecondaryButton("Load Sample Questions");
        seedButton.setToolTipText("Populates Java, DSA, DBMS, and OS interview questions if empty");
        seedButton.addActionListener(e -> onSeedSampleData());

        JButton refreshButton = UITheme.createSecondaryButton("Refresh");
        refreshButton.addActionListener(e -> reloadDashboardData());

        headerActions.add(seedButton);
        headerActions.add(refreshButton);
        headerPanel.add(headerActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Main Scrollable Content ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.BG_LIGHT);
        contentPanel.setBorder(new EmptyBorder(20, 28, 28, 28));

        // Section A: Categories & Start Quiz
        contentPanel.add(buildCategoriesSection());
        contentPanel.add(Box.createVerticalStrut(20));

        // Section B: Previous Performance Summary
        contentPanel.add(buildPerformanceSummarySection());
        contentPanel.add(Box.createVerticalStrut(20));

        // Section C: Quiz History
        contentPanel.add(buildHistorySection());

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(UITheme.BG_LIGHT);
        scrollPane.getViewport().setBackground(UITheme.BG_LIGHT);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Section A: Category selection and Start Quiz button
     */
    private JPanel buildCategoriesSection() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(15, 15));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel sectionTitle = new JLabel("Available Interview Categories");
        sectionTitle.setFont(UITheme.FONT_HEADER);
        sectionTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel sectionHint = new JLabel("Select a category to practice topic-specific interview questions");
        sectionHint.setFont(UITheme.FONT_BODY);
        sectionHint.setForeground(UITheme.TEXT_MUTED);

        JPanel labelGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        labelGroup.setOpaque(false);
        labelGroup.add(sectionTitle);
        labelGroup.add(sectionHint);
        topBar.add(labelGroup, BorderLayout.WEST);

        JButton startQuizBtn = UITheme.createPrimaryButton("Start Quiz ▶");
        startQuizBtn.setPreferredSize(new Dimension(150, 42));
        startQuizBtn.addActionListener(e -> onStartQuiz());
        topBar.add(startQuizBtn, BorderLayout.EAST);

        card.add(topBar, BorderLayout.NORTH);

        categoriesContainer = new JPanel(new GridLayout(1, 4, 15, 15));
        categoriesContainer.setOpaque(false);
        card.add(categoriesContainer, BorderLayout.CENTER);

        return card;
    }

    /**
     * Section B: Summary statistics cards & weak areas
     */
    private JPanel buildPerformanceSummarySection() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(15, 15));

        JLabel title = new JLabel("Previous Performance Summary");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        // Stats Grid: 4 Metric Cards
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        statsGrid.setOpaque(false);

        totalQuizzesLabel = new JLabel("0", SwingConstants.CENTER);
        totalQuestionsLabel = new JLabel("0", SwingConstants.CENTER);
        overallAccuracyLabel = new JLabel("0.0%", SwingConstants.CENTER);
        avgTimeLabel = new JLabel("0s", SwingConstants.CENTER);

        statsGrid.add(createMetricCard("Quizzes Taken", totalQuizzesLabel, UITheme.PRIMARY));
        statsGrid.add(createMetricCard("Questions Answered", totalQuestionsLabel, UITheme.TEXT_PRIMARY));
        statsGrid.add(createMetricCard("Overall Accuracy", overallAccuracyLabel, UITheme.MUTED_MUSTARD));
        statsGrid.add(createMetricCard("Avg Duration", avgTimeLabel, UITheme.TEXT_MUTED));

        // Weak Areas and Category Insights Row
        weakAreasPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        weakAreasPanel.setOpaque(false);
        weakAreasPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel summaryBody = new JPanel();
        summaryBody.setLayout(new BoxLayout(summaryBody, BoxLayout.Y_AXIS));
        summaryBody.setOpaque(false);
        summaryBody.add(statsGrid);
        summaryBody.add(Box.createVerticalStrut(10));
        summaryBody.add(weakAreasPanel);

        card.add(summaryBody, BorderLayout.CENTER);

        return card;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel metricCard = new JPanel(new BorderLayout(5, 5));
        metricCard.setBackground(UITheme.CARD_BEIGE_BG);
        metricCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_STAT_NUMBER);
        valueLabel.setForeground(accentColor);

        metricCard.add(titleLabel, BorderLayout.NORTH);
        metricCard.add(valueLabel, BorderLayout.CENTER);
        return metricCard;
    }

    /**
     * Section C: History Table of past attempts
     */
    private JPanel buildHistorySection() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Quiz History & Past Attempts");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        String[] columns = {"Attempt #", "Category", "Date & Time", "Score", "Accuracy", "Duration"};
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable historyTable = new JTable(historyTableModel);
        historyTable.setFont(UITheme.FONT_BODY);
        historyTable.setRowHeight(32);
        historyTable.setBackground(UITheme.CARD_BG);
        historyTable.setForeground(UITheme.TEXT_PRIMARY);
        historyTable.getTableHeader().setFont(UITheme.FONT_BODY_BOLD);
        historyTable.getTableHeader().setBackground(UITheme.SAND_BEIGE);
        historyTable.getTableHeader().setForeground(UITheme.TEXT_PRIMARY);
        historyTable.setShowGrid(true);
        historyTable.setGridColor(UITheme.BORDER_COLOR);
        historyTable.setSelectionBackground(UITheme.ACCENT_BG);
        historyTable.setSelectionForeground(UITheme.TEXT_PRIMARY);

        // Center align columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setBackground(UITheme.CARD_BG);
        centerRenderer.setForeground(UITheme.TEXT_PRIMARY);
        for (int i = 0; i < historyTable.getColumnCount(); i++) {
            historyTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        historyScrollPane = new JScrollPane(historyTable);
        historyScrollPane.setPreferredSize(new Dimension(800, 180));
        historyScrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1, true));
        historyScrollPane.getViewport().setBackground(UITheme.CARD_BG);

        historyEmptyLabel = new JLabel("No quiz attempts yet. Select a category above to take your first quiz!", SwingConstants.CENTER);
        historyEmptyLabel.setFont(UITheme.FONT_BODY);
        historyEmptyLabel.setForeground(UITheme.TEXT_MUTED);
        historyEmptyLabel.setBorder(new EmptyBorder(30, 0, 30, 0));

        JPanel tableWrapper = new JPanel(new CardLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.add(historyScrollPane, "TABLE");
        tableWrapper.add(historyEmptyLabel, "EMPTY");

        card.add(tableWrapper, BorderLayout.CENTER);

        return card;
    }

    /**
     * Reloads data from the database and updates UI components.
     */
    public void reloadDashboardData() {
        // 1. Load Categories
        categoriesContainer.removeAll();
        categoryButtonGroup = new ButtonGroup();
        selectedCategory = null;

        try {
            List<Category> categories = quizService.getAllCategories();

            if (categories.isEmpty()) {
                // Empty state
                categoriesContainer.setLayout(new BorderLayout());
                JPanel emptyMsgPanel = new JPanel(new GridLayout(2, 1, 0, 4));
                emptyMsgPanel.setOpaque(false);
                emptyMsgPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

                JLabel noCatsLabel = new JLabel("Database currently contains 0 categories.", SwingConstants.CENTER);
                noCatsLabel.setFont(UITheme.FONT_BODY_BOLD);
                noCatsLabel.setForeground(UITheme.TEXT_MUTED);

                JLabel hintLabel = new JLabel("Click 'Load Sample Questions' at the top to populate Java, DSA, DBMS, and OS categories.", SwingConstants.CENTER);
                hintLabel.setFont(UITheme.FONT_BODY);
                hintLabel.setForeground(UITheme.PRIMARY);

                emptyMsgPanel.add(noCatsLabel);
                emptyMsgPanel.add(hintLabel);
                categoriesContainer.add(emptyMsgPanel, BorderLayout.CENTER);

            } else {
                categoriesContainer.setLayout(new GridLayout(1, Math.max(4, categories.size()), 15, 15));

                boolean first = true;
                for (Category cat : categories) {
                    List<Question> questions = quizService.getQuestionsForCategory(cat.getId());
                    int questionCount = questions.size();

                    JToggleButton catBtn = createCategoryCard(cat, questionCount);
                    categoryButtonGroup.add(catBtn);
                    categoriesContainer.add(catBtn);

                    if (first) {
                        catBtn.setSelected(true);
                        selectedCategory = cat;
                        first = false;
                    }
                }
            }

            // 2. Load Performance Summary
            PerformanceSummary summary = quizService.getPerformanceSummary();
            totalQuizzesLabel.setText(String.valueOf(summary.getTotalAttempts()));
            totalQuestionsLabel.setText(String.valueOf(summary.getTotalQuestionsAnswered()));
            overallAccuracyLabel.setText(String.format("%.1f%%", summary.getOverallAccuracy()));

            int avgSec = summary.getAverageDurationSeconds();
            if (avgSec >= 60) {
                avgTimeLabel.setText(String.format("%dm %ds", avgSec / 60, avgSec % 60));
            } else {
                avgTimeLabel.setText(avgSec + "s");
            }

            // Weak areas pill update
            weakAreasPanel.removeAll();
            if (summary.getTotalAttempts() == 0) {
                JLabel noDataHint = new JLabel("Performance insights and weak areas will be calculated after completing quizzes.");
                noDataHint.setFont(UITheme.FONT_SMALL);
                noDataHint.setForeground(UITheme.TEXT_MUTED);
                weakAreasPanel.add(noDataHint);
            } else {
                if (!summary.getWeakAreas().isEmpty()) {
                    JLabel weakTitle = new JLabel("Needs Improvement: ");
                    weakTitle.setFont(UITheme.FONT_BODY_BOLD);
                    weakTitle.setForeground(UITheme.DANGER);
                    weakAreasPanel.add(weakTitle);

                    for (String weak : summary.getWeakAreas()) {
                        JLabel pill = createPill(weak, UITheme.DANGER_BG, UITheme.DANGER);
                        weakAreasPanel.add(pill);
                    }
                }

                if (!summary.getStrongAreas().isEmpty()) {
                    JLabel strongTitle = new JLabel("  Strong Areas: ");
                    strongTitle.setFont(UITheme.FONT_BODY_BOLD);
                    strongTitle.setForeground(UITheme.SUCCESS);
                    weakAreasPanel.add(strongTitle);

                    for (String strong : summary.getStrongAreas()) {
                        JLabel pill = createPill(strong, UITheme.SUCCESS_BG, UITheme.SUCCESS);
                        weakAreasPanel.add(pill);
                    }
                }
            }

            // 3. Load Quiz History
            List<QuizAttempt> history = quizService.getQuizHistory();
            historyTableModel.setRowCount(0);

            CardLayout cl = (CardLayout) historyScrollPane.getParent().getLayout();
            if (history.isEmpty()) {
                cl.show(historyScrollPane.getParent(), "EMPTY");
            } else {
                cl.show(historyScrollPane.getParent(), "TABLE");
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

                for (QuizAttempt qa : history) {
                    String dateStr = (qa.getStartedAt() != null) ? qa.getStartedAt().format(dtf) : "N/A";
                    String catName = (qa.getCategoryName() != null) ? qa.getCategoryName() : ("Category #" + qa.getCategoryId());
                    String score = qa.getCorrectAnswers() + " / " + qa.getTotalQuestions();
                    String acc = (qa.getAccuracy() != null) ? String.format("%.1f%%", qa.getAccuracy()) : "N/A";
                    String dur = (qa.getDurationSeconds() != null) ? formatDuration(qa.getDurationSeconds()) : "N/A";

                    historyTableModel.addRow(new Object[]{
                            "#" + qa.getId(),
                            catName,
                            dateStr,
                            score,
                            acc,
                            dur
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database communication error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        revalidate();
        repaint();
    }

    private JToggleButton createCategoryCard(Category cat, int questionCount) {
        JToggleButton btn = new JToggleButton();
        btn.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        btn.setLayout(new BorderLayout(5, 5));
        btn.setBackground(UITheme.CARD_BEIGE_BG);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Border normalBorder = new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        );
        Border selectedBorder = new CompoundBorder(
                new LineBorder(UITheme.MUTED_MUSTARD, 2, true),
                new EmptyBorder(13, 13, 13, 13)
        );

        btn.setBorder(normalBorder);

        JLabel nameLabel = new JLabel(cat.getName(), SwingConstants.CENTER);
        nameLabel.setFont(UITheme.FONT_SUBHEADER);
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(questionCount + " questions", SwingConstants.CENTER);
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(questionCount > 0 ? UITheme.TEXT_MUTED : UITheme.DANGER);

        btn.add(nameLabel, BorderLayout.CENTER);
        btn.add(countLabel, BorderLayout.SOUTH);

        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setBorder(selectedBorder);
                btn.setBackground(UITheme.ACCENT_BG);
                countLabel.setForeground(UITheme.MUTED_MUSTARD);
                selectedCategory = cat;
            } else {
                btn.setBorder(normalBorder);
                btn.setBackground(UITheme.CARD_BEIGE_BG);
                countLabel.setForeground(questionCount > 0 ? UITheme.TEXT_MUTED : UITheme.DANGER);
            }
        });

        return btn;
    }

    private JLabel createPill(String text, Color bgColor, Color textColor) {
        JLabel pill = new JLabel(text);
        pill.setFont(UITheme.FONT_SMALL);
        pill.setForeground(textColor);
        pill.setBackground(bgColor);
        pill.setOpaque(true);
        pill.setBorder(new CompoundBorder(
                new LineBorder(textColor, 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        return pill;
    }

    private String formatDuration(int seconds) {
        if (seconds >= 60) {
            return String.format("%dm %ds", seconds / 60, seconds % 60);
        }
        return seconds + "s";
    }

    private void onStartQuiz() {
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an interview category to begin the quiz.",
                    "No Category Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<Question> questions = quizService.getQuestionsForCategory(selectedCategory.getId());
            if (questions.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "Category '" + selectedCategory.getName() + "' currently has 0 questions in the database.\n" +
                        "Would you like to load default sample interview questions now?",
                        "No Questions Available", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    onSeedSampleData();
                }
                return;
            }

            mainFrame.startQuiz(selectedCategory);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to retrieve questions: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSeedSampleData() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "This will add standard interview categories (Java, DSA, DBMS, Operating Systems) and sample questions\n" +
                "to your database if not already present. No duplicates will be created.\n\nProceed?",
                "Load Sample Data", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            quizService.seedDefaultCategoriesAndQuestions();
            JOptionPane.showMessageDialog(this,
                    "Sample interview questions and categories successfully loaded into MySQL database!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadDashboardData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to seed sample questions: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
