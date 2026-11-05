package com.interviewmentor.model;

import java.util.Objects;

/**
 * Model representing an individual question response in a quiz attempt.
 */
public class QuestionResponse {
    private int id;
    private int attemptId;
    private int questionId;
    private String selectedOption; // "A", "B", "C", "D" or null
    private boolean isCorrect;
    private int responseTimeSeconds;

    public QuestionResponse() {
    }

    public QuestionResponse(int attemptId, int questionId, String selectedOption,
                            boolean isCorrect, int responseTimeSeconds) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
        this.isCorrect = isCorrect;
        this.responseTimeSeconds = responseTimeSeconds;
    }

    public QuestionResponse(int id, int attemptId, int questionId, String selectedOption,
                            boolean isCorrect, int responseTimeSeconds) {
        this.id = id;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
        this.isCorrect = isCorrect;
        this.responseTimeSeconds = responseTimeSeconds;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public int getResponseTimeSeconds() {
        return responseTimeSeconds;
    }

    public void setResponseTimeSeconds(int responseTimeSeconds) {
        this.responseTimeSeconds = responseTimeSeconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuestionResponse that = (QuestionResponse) o;
        return id == that.id &&
                attemptId == that.attemptId &&
                questionId == that.questionId &&
                isCorrect == that.isCorrect &&
                responseTimeSeconds == that.responseTimeSeconds &&
                Objects.equals(selectedOption, that.selectedOption);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, attemptId, questionId, selectedOption, isCorrect, responseTimeSeconds);
    }

    @Override
    public String toString() {
        return "QuestionResponse{" +
                "id=" + id +
                ", attemptId=" + attemptId +
                ", questionId=" + questionId +
                ", selectedOption='" + selectedOption + '\'' +
                ", isCorrect=" + isCorrect +
                ", responseTimeSeconds=" + responseTimeSeconds +
                '}';
    }
}

