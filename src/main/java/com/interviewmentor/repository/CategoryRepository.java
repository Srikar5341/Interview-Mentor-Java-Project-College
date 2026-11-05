package com.interviewmentor.repository;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class handling database operations for categories.
 */
public class CategoryRepository {

    /**
     * Retrieves all categories from the database ordered by name.
     *
     * @return list of categories
     * @throws SQLException if a database access error occurs
     */
    public List<Category> getAllCategories() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getAllCategories(conn);
        }
    }

    /**
     * Retrieves all categories using an existing connection.
     *
     * @param conn active database connection
     * @return list of categories
     * @throws SQLException if a database access error occurs
     */
    public List<Category> getAllCategories(Connection conn) throws SQLException {
        String sql = "SELECT id, name FROM categories ORDER BY id ASC";
        List<Category> categories = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Category category = mapResultSetToCategory(rs);
                categories.add(category);
            }
        }
        return categories;
    }

    /**
     * Retrieves a single category by its ID.
     *
     * @param id category ID
     * @return Category object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Category getCategoryById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getCategoryById(conn, id);
        }
    }

    /**
     * Retrieves a single category by its ID using an existing connection.
     *
     * @param conn active database connection
     * @param id   category ID
     * @return Category object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Category getCategoryById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name FROM categories WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves a category by its unique name.
     *
     * @param name category name
     * @return Category object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Category getCategoryByName(String name) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return getCategoryByName(conn, name);
        }
    }

    /**
     * Retrieves a category by its unique name using an existing connection.
     *
     * @param conn active database connection
     * @param name category name
     * @return Category object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Category getCategoryByName(Connection conn, String name) throws SQLException {
        String sql = "SELECT id, name FROM categories WHERE name = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        }
        return null;
    }

    /**
     * Inserts a new category into the database.
     *
     * @param category category to insert
     * @return generated ID of the category
     * @throws SQLException if a database access error occurs
     */
    public int insertCategory(Category category) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection()) {
            return insertCategory(conn, category);
        }
    }

    /**
     * Inserts a new category into the database using an existing connection.
     *
     * @param conn     active database connection
     * @param category category to insert
     * @return generated ID of the category
     * @throws SQLException if a database access error occurs
     */
    public int insertCategory(Connection conn, Category category) throws SQLException {
        String sql = "INSERT INTO categories (name) VALUES (?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, category.getName());
            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Creating category failed, no rows affected.");
            }
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    category.setId(id);
                    return id;
                } else {
                    throw new SQLException("Creating category failed, no ID obtained.");
                }
            }
        }
    }

    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        return new Category(id, name);
    }
}

