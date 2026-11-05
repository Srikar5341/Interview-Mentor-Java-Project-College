package com.interviewmentor.repository;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Question;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class handling database operations for questions.
 */
public class QuestionRepository {

    /**
     * Retrieves all questions belonging to a specific category.
     *
     * @param categoryId ID of the category
     * @return list of questions for the given category
     * @throws SQLException if a database access error occurs
     */
    public List<Question> getQuestionsByCategoryId(int categoryId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getQuestionsByCategoryId(conn, categoryId);
        }
    }

    /**
     * Retrieves all questions belonging to a specific category using an existing connection.
     *
     * @param conn       active database connection
     * @param categoryId ID of the category
     * @return list of questions for the given category
     * @throws SQLException if a database access error occurs
     */
    public List<Question> getQuestionsByCategoryId(Connection conn, int categoryId) throws SQLException {
        String sql = "SELECT id, category_id, question_text, option_a, option_b, option_c, option_d, " +
                     "correct_option, explanation, difficulty FROM questions WHERE category_id = ? ORDER BY id ASC";
        List<Question> questions = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    questions.add(mapResultSetToQuestion(rs));
                }
            }
        }
        return questions;
    }

    /**
     * Retrieves an individual question by its primary key ID.
     *
     * @param id question ID
     * @return Question object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Question getQuestionById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getQuestionById(conn, id);
        }
    }

    /**
     * Retrieves an individual question by its primary key ID using an existing connection.
     *
     * @param conn active database connection
     * @param id   question ID
     * @return Question object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Question getQuestionById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, category_id, question_text, option_a, option_b, option_c, option_d, " +
                     "correct_option, explanation, difficulty FROM questions WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToQuestion(rs);
                }
            }
        }
        return null;
    }

    /**
     * Inserts a new question into the database.
     *
     * @param question question to insert
     * @return generated ID of the question
     * @throws SQLException if a database access error occurs
     */
    public int insertQuestion(Question question) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return insertQuestion(conn, question);
        }
    }

    /**
     * Inserts a new question into the database using an existing connection.
     *
     * @param conn     active database connection
     * @param question question to insert
     * @return generated ID of the question
     * @throws SQLException if a database access error occurs
     */
    public int insertQuestion(Connection conn, Question question) throws SQLException {
        String sql = "INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, " +
                     "option_d, correct_option, explanation, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, question.getCategoryId());
            pstmt.setString(2, question.getQuestionText());
            pstmt.setString(3, question.getOptionA());
            pstmt.setString(4, question.getOptionB());
            pstmt.setString(5, question.getOptionC());
            pstmt.setString(6, question.getOptionD());
            pstmt.setString(7, question.getCorrectOption());
            pstmt.setString(8, question.getExplanation());
            pstmt.setString(9, question.getDifficulty());

            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Creating question failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    question.setId(id);
                    return id;
                } else {
                    throw new SQLException("Creating question failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Updates an existing question in the database.
     *
     * @param question question with updated fields and valid ID
     * @throws SQLException if a database access error occurs
     */
    public void updateQuestion(Question question) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            updateQuestion(conn, question);
        }
    }

    /**
     * Updates an existing question using an active connection.
     *
     * @param conn     active database connection
     * @param question question with updated fields and valid ID
     * @throws SQLException if a database access error occurs
     */
    public void updateQuestion(Connection conn, Question question) throws SQLException {
        String sql = "UPDATE questions SET question_text = ?, option_a = ?, option_b = ?, " +
                     "option_c = ?, option_d = ?, correct_option = ?, explanation = ?, difficulty = ? " +
                     "WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, question.getQuestionText());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, question.getCorrectOption());
            pstmt.setString(7, question.getExplanation());
            pstmt.setString(8, question.getDifficulty());
            pstmt.setInt(9, question.getId());
            pstmt.executeUpdate();
        }
    }

    /**
     * Finds a question matching a specific category and exact question text.
     *
     * @param categoryId   category ID
     * @param questionText exact question text
     * @return Question or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Question getQuestionByCategoryAndText(int categoryId, String questionText) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getQuestionByCategoryAndText(conn, categoryId, questionText);
        }
    }

    /**
     * Finds a question matching a specific category and exact question text using an active connection.
     *
     * @param conn         active database connection
     * @param categoryId   category ID
     * @param questionText exact question text
     * @return Question or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Question getQuestionByCategoryAndText(Connection conn, int categoryId, String questionText) throws SQLException {
        String sql = "SELECT id, category_id, question_text, option_a, option_b, option_c, option_d, " +
                     "correct_option, explanation, difficulty FROM questions WHERE category_id = ? AND question_text = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, questionText);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToQuestion(rs);
                }
            }
        }
        return null;
    }

    private Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int categoryId = rs.getInt("category_id");
        String questionText = rs.getString("question_text");
        String optionA = rs.getString("option_a");
        String optionB = rs.getString("option_b");
        String optionC = rs.getString("option_c");
        String optionD = rs.getString("option_d");
        String correctOption = rs.getString("correct_option");
        String explanation = rs.getString("explanation");
        String difficulty = rs.getString("difficulty");

        return new Question(id, categoryId, questionText, optionA, optionB,
                optionC, optionD, correctOption, explanation, difficulty);
    }
}

