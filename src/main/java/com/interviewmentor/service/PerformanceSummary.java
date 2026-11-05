package com.interviewmentor.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data transfer object encapsulating aggregated performance metrics across quiz attempts.
 */
public class PerformanceSummary {
    private int totalAttempts;
    private int totalQuestionsAnswered;
    private int totalCorrectAnswers;
    private double overallAccuracy; // 0.0 - 100.0%
    private int averageDurationSeconds;
    private Map<String, CategoryPerformance> categoryBreakdown = new HashMap<>();
    private List<String> weakAreas = new ArrayList<>();
    private List<String> strongAreas = new ArrayList<>();

    public PerformanceSummary() {
    }

    public static class CategoryPerformance {
        private String categoryName;
        private int attemptsCount;
        private int totalQuestions;
        private int correctAnswers;
        private double accuracy;

        public CategoryPerformance(String categoryName) {
            this.categoryName = categoryName;
        }

        public void addAttempt(int questions, int correct) {
            this.attemptsCount++;
            this.totalQuestions += questions;
            this.correctAnswers += correct;
            this.accuracy = (totalQuestions > 0) ? ((double) correctAnswers / totalQuestions) * 100.0 : 0.0;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public int getAttemptsCount() {
            return attemptsCount;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }

        public int getCorrectAnswers() {
            return correctAnswers;
        }

        public double getAccuracy() {
            return accuracy;
        }
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public int getTotalQuestionsAnswered() {
        return totalQuestionsAnswered;
    }

    public void setTotalQuestionsAnswered(int totalQuestionsAnswered) {
        this.totalQuestionsAnswered = totalQuestionsAnswered;
    }

    public int getTotalCorrectAnswers() {
        return totalCorrectAnswers;
    }

    public void setTotalCorrectAnswers(int totalCorrectAnswers) {
        this.totalCorrectAnswers = totalCorrectAnswers;
    }

    public double getOverallAccuracy() {
        return overallAccuracy;
    }

    public void setOverallAccuracy(double overallAccuracy) {
        this.overallAccuracy = overallAccuracy;
    }

    public int getAverageDurationSeconds() {
        return averageDurationSeconds;
    }

    public void setAverageDurationSeconds(int averageDurationSeconds) {
        this.averageDurationSeconds = averageDurationSeconds;
    }

    public Map<String, CategoryPerformance> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(Map<String, CategoryPerformance> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }

    public List<String> getWeakAreas() {
        return weakAreas;
    }

    public void setWeakAreas(List<String> weakAreas) {
        this.weakAreas = weakAreas;
    }

    public List<String> getStrongAreas() {
        return strongAreas;
    }

    public void setStrongAreas(List<String> strongAreas) {
        this.strongAreas = strongAreas;
    }
}

