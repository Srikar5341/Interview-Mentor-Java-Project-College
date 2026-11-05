package com.interviewmentor.repository;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.QuestionResponse;
import com.interviewmentor.model.QuizAttempt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class handling database operations for quiz attempts and question responses.
 */
public class ResultRepository {

    /**
     * Inserts a new quiz attempt record into the database.
     * Sets the auto-generated ID on the attempt object.
     *
     * @param attempt QuizAttempt object to persist
     * @return generated ID of the inserted attempt
     * @throws SQLException if a database access error occurs
     */
    public int insertQuizAttempt(QuizAttempt attempt) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return insertQuizAttempt(conn, attempt);
        }
    }

    /**
     * Inserts a new quiz attempt record using an existing connection.
     *
     * @param conn    active database connection
     * @param attempt QuizAttempt object to persist
     * @return generated ID of the inserted attempt
     * @throws SQLException if a database access error occurs
     */
    public int insertQuizAttempt(Connection conn, QuizAttempt attempt) throws SQLException {
        String sql = "INSERT INTO quiz_attempts (category_id, started_at, completed_at, " +
                     "total_questions, correct_answers, accuracy, duration_seconds) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, attempt.getCategoryId());

            if (attempt.getStartedAt() != null) {
                pstmt.setTimestamp(2, Timestamp.valueOf(attempt.getStartedAt()));
            } else {
                pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            }

            if (attempt.getCompletedAt() != null) {
                pstmt.setTimestamp(3, Timestamp.valueOf(attempt.getCompletedAt()));
            } else {
                pstmt.setNull(3, Types.TIMESTAMP);
            }

            pstmt.setInt(4, attempt.getTotalQuestions());
            pstmt.setInt(5, attempt.getCorrectAnswers());

            if (attempt.getAccuracy() != null) {
                pstmt.setDouble(6, attempt.getAccuracy());
            } else {
                pstmt.setNull(6, Types.DECIMAL);
            }

            if (attempt.getDurationSeconds() != null) {
                pstmt.setInt(7, attempt.getDurationSeconds());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating quiz attempt failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    attempt.setId(id);
                    return id;
                } else {
                    throw new SQLException("Creating quiz attempt failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Inserts a question response associated with a quiz attempt.
     * Sets the auto-generated ID on the response object.
     *
     * @param response QuestionResponse object to persist
     * @return generated ID of the inserted response
     * @throws SQLException if a database access error occurs
     */
    public int insertQuestionResponse(QuestionResponse response) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return insertQuestionResponse(conn, response);
        }
    }

    /**
     * Inserts a question response using an existing connection.
     *
     * @param conn     active database connection
     * @param response QuestionResponse object to persist
     * @return generated ID of the inserted response
     * @throws SQLException if a database access error occurs
     */
    public int insertQuestionResponse(Connection conn, QuestionResponse response) throws SQLException {
        String sql = "INSERT INTO question_responses (attempt_id, question_id, selected_option, " +
                     "is_correct, response_time_seconds) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, response.getAttemptId());
            pstmt.setInt(2, response.getQuestionId());

            if (response.getSelectedOption() != null) {
                pstmt.setString(3, response.getSelectedOption());
            } else {
                pstmt.setNull(3, Types.CHAR);
            }

            pstmt.setBoolean(4, response.isCorrect());
            pstmt.setInt(5, response.getResponseTimeSeconds());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating question response failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    response.setId(id);
                    return id;
                } else {
                    throw new SQLException("Creating question response failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Retrieves all previous quiz attempts ordered by start date descending.
     *
     * @return list of QuizAttempt records
     * @throws SQLException if a database access error occurs
     */
    public List<QuizAttempt> getQuizAttempts() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getQuizAttempts(conn);
        }
    }

    /**
     * Retrieves all previous quiz attempts using an existing connection.
     *
     * @param conn active database connection
     * @return list of QuizAttempt records
     * @throws SQLException if a database access error occurs
     */
    public List<QuizAttempt> getQuizAttempts(Connection conn) throws SQLException {
        String sql = "SELECT q.id, q.category_id, c.name AS category_name, q.started_at, q.completed_at, " +
                     "q.total_questions, q.correct_answers, q.accuracy, q.duration_seconds " +
                     "FROM quiz_attempts q LEFT JOIN categories c ON q.category_id = c.id " +
                     "ORDER BY q.started_at DESC";
        List<QuizAttempt> attempts = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                attempts.add(mapResultSetToQuizAttempt(rs));
            }
        }
        return attempts;
    }

    /**
     * Retrieves previous quiz attempts for a specific category.
     *
     * @param categoryId ID of the category
     * @return list of QuizAttempt records for the specified category
     * @throws SQLException if a database access error occurs
     */
    public List<QuizAttempt> getQuizAttemptsByCategoryId(int categoryId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getQuizAttemptsByCategoryId(conn, categoryId);
        }
    }

    /**
     * Retrieves previous quiz attempts for a specific category using an existing connection.
     *
     * @param conn       active database connection
     * @param categoryId ID of the category
     * @return list of QuizAttempt records for the specified category
     * @throws SQLException if a database access error occurs
     */
    public List<QuizAttempt> getQuizAttemptsByCategoryId(Connection conn, int categoryId) throws SQLException {
        String sql = "SELECT id, category_id, started_at, completed_at, total_questions, " +
                     "correct_answers, accuracy, duration_seconds FROM quiz_attempts " +
                     "WHERE category_id = ? ORDER BY started_at DESC";
        List<QuizAttempt> attempts = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attempts.add(mapResultSetToQuizAttempt(rs));
                }
            }
        }
        return attempts;
    }

    private QuizAttempt mapResultSetToQuizAttempt(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int categoryId = rs.getInt("category_id");

        Timestamp startedTimestamp = rs.getTimestamp("started_at");
        LocalDateTime startedAt = (startedTimestamp != null) ? startedTimestamp.toLocalDateTime() : null;

        Timestamp completedTimestamp = rs.getTimestamp("completed_at");
        LocalDateTime completedAt = (completedTimestamp != null) ? completedTimestamp.toLocalDateTime() : null;

        int totalQuestions = rs.getInt("total_questions");
        int correctAnswers = rs.getInt("correct_answers");

        double accuracyVal = rs.getDouble("accuracy");
        Double accuracy = rs.wasNull() ? null : accuracyVal;

        int durationVal = rs.getInt("duration_seconds");
        Integer durationSeconds = rs.wasNull() ? null : durationVal;

        QuizAttempt attempt = new QuizAttempt(id, categoryId, startedAt, completedAt,
                totalQuestions, correctAnswers, accuracy, durationSeconds);

        try {
            String catName = rs.getString("category_name");
            if (catName != null) {
                attempt.setCategoryName(catName);
            }
        } catch (SQLException ignored) {
            // column might not be present if standard SELECT without JOIN was used
        }

        return attempt;
    }
}

