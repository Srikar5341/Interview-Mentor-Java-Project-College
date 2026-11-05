package com.interviewmentor.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Model representing a user's quiz attempt.
 */
public class QuizAttempt {
    private int id;
    private int categoryId;
    private String categoryName;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private int totalQuestions;
    private int correctAnswers;
    private Double accuracy; // percentage, e.g. 80.00%
    private Integer durationSeconds;

    public QuizAttempt() {
    }

    public QuizAttempt(int categoryId, LocalDateTime startedAt, LocalDateTime completedAt,
                       int totalQuestions, int correctAnswers, Double accuracy, Integer durationSeconds) {
        this.categoryId = categoryId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.accuracy = accuracy;
        this.durationSeconds = durationSeconds;
    }

    public QuizAttempt(int id, int categoryId, LocalDateTime startedAt, LocalDateTime completedAt,
                       int totalQuestions, int correctAnswers, Double accuracy, Integer durationSeconds) {
        this.id = id;
        this.categoryId = categoryId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.accuracy = accuracy;
        this.durationSeconds = durationSeconds;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public Double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(Double accuracy) {
        this.accuracy = accuracy;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuizAttempt that = (QuizAttempt) o;
        return id == that.id &&
                categoryId == that.categoryId &&
                totalQuestions == that.totalQuestions &&
                correctAnswers == that.correctAnswers &&
                Objects.equals(startedAt, that.startedAt) &&
                Objects.equals(completedAt, that.completedAt) &&
                Objects.equals(accuracy, that.accuracy) &&
                Objects.equals(durationSeconds, that.durationSeconds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, categoryId, startedAt, completedAt, totalQuestions,
                correctAnswers, accuracy, durationSeconds);
    }

    @Override
    public String toString() {
        return "QuizAttempt{" +
                "id=" + id +
                ", categoryId=" + categoryId +
                ", startedAt=" + startedAt +
                ", completedAt=" + completedAt +
                ", totalQuestions=" + totalQuestions +
                ", correctAnswers=" + correctAnswers +
                ", accuracy=" + accuracy + "%" +
                ", durationSeconds=" + durationSeconds +
                '}';
    }
}

