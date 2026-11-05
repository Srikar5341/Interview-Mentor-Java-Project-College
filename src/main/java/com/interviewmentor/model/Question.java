package com.interviewmentor.model;

import java.util.Objects;

/**
 * Model representing an interview question.
 */
public class Question {
    private int id;
    private int categoryId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption; // 'A', 'B', 'C', or 'D'
    private String explanation;
    private String difficulty;

    public Question() {
    }

    public Question(int categoryId, String questionText, String optionA, String optionB,
                    String optionC, String optionD, String correctOption,
                    String explanation, String difficulty) {
        this.categoryId = categoryId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.explanation = explanation;
        this.difficulty = difficulty;
    }

    public Question(int id, int categoryId, String questionText, String optionA,
                    String optionB, String optionC, String optionD,
                    String correctOption, String explanation, String difficulty) {
        this.id = id;
        this.categoryId = categoryId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.explanation = explanation;
        this.difficulty = difficulty;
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

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id &&
                categoryId == question.categoryId &&
                Objects.equals(questionText, question.questionText) &&
                Objects.equals(optionA, question.optionA) &&
                Objects.equals(optionB, question.optionB) &&
                Objects.equals(optionC, question.optionC) &&
                Objects.equals(optionD, question.optionD) &&
                Objects.equals(correctOption, question.correctOption) &&
                Objects.equals(explanation, question.explanation) &&
                Objects.equals(difficulty, question.difficulty);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, categoryId, questionText, optionA, optionB,
                optionC, optionD, correctOption, explanation, difficulty);
    }

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", categoryId=" + categoryId +
                ", questionText='" + questionText + '\'' +
                ", correctOption='" + correctOption + '\'' +
                ", difficulty='" + difficulty + '\'' +
                '}';
    }
}

