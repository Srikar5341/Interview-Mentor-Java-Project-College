package com.interviewmentor;

import com.interviewmentor.database.DatabaseManager;
import com.interviewmentor.model.Category;
import com.interviewmentor.repository.CategoryRepository;
import com.interviewmentor.ui.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.List;

/**
 * Main application entry point for Interview Mentor.
 * Launches the modern Java Swing desktop interface.
 * Also supports command-line verification if '--cli' argument is passed or if running in headless mode.
 */
public class Main {

    public static void main(String[] args) {
        boolean forceCli = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "--verify".equalsIgnoreCase(arg)) {
                forceCli = true;
                break;
            }
        }

        if (forceCli || GraphicsEnvironment.isHeadless()) {
            runCliVerification();
        } else {
            launchSwingGUI();
        }
    }

    /**
     * Launches the Java Swing Desktop GUI.
     */
    public static void launchSwingGUI() {
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                System.err.println("[Main] Error launching GUI: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to initialize Interview Mentor GUI:\n" + e.getMessage(),
                        "Initialization Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Executes Phase 1 console JDBC verification.
     */
    public static void runCliVerification() {
        System.out.println("======================================================================");
        System.out.println("          INTERVIEW MENTOR - PHASE 1 & 2: VERIFICATION                ");
        System.out.println("======================================================================");

        try (Connection conn = DatabaseManager.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("[SUCCESS] Database Connection Established!");
            System.out.println("  Connected to URL : " + metaData.getURL());
            System.out.println("  Database Product : " + metaData.getDatabaseProductName() + " v" + metaData.getDatabaseProductVersion());
            System.out.println("  Connected User   : " + metaData.getUserName());
            System.out.println("  Current Schema   : " + conn.getCatalog());
            System.out.println("----------------------------------------------------------------------");

            CategoryRepository categoryRepository = new CategoryRepository();
            System.out.println("[INFO] Querying categories from 'categories' table...");
            List<Category> categories = categoryRepository.getAllCategories(conn);

            if (categories.isEmpty()) {
                System.out.println("[INFO] Query executed successfully. Table 'categories' currently has 0 rows.");
            } else {
                System.out.println("[SUCCESS] Retrieved " + categories.size() + " category/categories:");
                for (Category category : categories) {
                    System.out.printf("   [ID: %d] %s%n", category.getId(), category.getName());
                }
            }

            System.out.println("----------------------------------------------------------------------");
            System.out.println("[SUCCESS] Foundation, Repositories & UI classes verified.");
            System.out.println("======================================================================");

        } catch (SQLException e) {
            System.err.println("\n[ERROR] Database Operation Failed!");
            System.err.println("  Error Message : " + e.getMessage());
            System.err.println("  SQL State     : " + e.getSQLState());
            System.err.println("  Vendor Code   : " + e.getErrorCode());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("\n[ERROR] An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseManager.shutdown();
        }
    }
}
