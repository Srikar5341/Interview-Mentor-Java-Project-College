package com.interviewmentor.database;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Manages JDBC connectivity to the MySQL database for the Interview Mentor application.
 * Loads connection parameters from environment variables or a local .env / db.properties file.
 * Passwords and sensitive credentials are never hardcoded in source code.
 */
public class DatabaseManager {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/interview_mentor?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "interview_app";

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static boolean initialized = false;

    static {
        // Register MySQL JDBC Driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseManager] MySQL JDBC Driver not found on classpath: " + e.getMessage());
        }
    }

    /**
     * Initializes configuration by checking environment variables, local .env / db.properties file,
     * and classpath resources.
     */
    private static synchronized void initializeConfig() {
        if (initialized) {
            return;
        }

        Map<String, String> config = new HashMap<>();

        // 1. Try loading from a local .env file
        loadFromEnvFile(new File(".env"), config);
        if (!config.containsKey("DB_PASSWORD")) {
            loadFromEnvFile(new File("../.env"), config);
        }

        // 2. Try loading from db.properties if .env did not supply everything
        loadFromPropertiesFile(new File("db.properties"), config);

        // 3. Try loading from classpath resources (/db.properties)
        try (InputStream input = DatabaseManager.class.getResourceAsStream("/db.properties")) {
            if (input != null) {
                Properties prop = new Properties();
                prop.load(input);
                for (String name : prop.stringPropertyNames()) {
                    config.putIfAbsent(name, prop.getProperty(name));
                }
            }
        } catch (IOException ignored) {
        }

        // 4. Override with system environment variables if set (highest precedence)
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPass = System.getenv("DB_PASSWORD");

        dbUrl = (envUrl != null && !envUrl.isBlank()) ? envUrl : config.getOrDefault("DB_URL", DEFAULT_URL);
        dbUser = (envUser != null && !envUser.isBlank()) ? envUser : config.getOrDefault("DB_USER", DEFAULT_USER);
        dbPassword = (envPass != null && !envPass.isBlank()) ? envPass : config.getOrDefault("DB_PASSWORD", "");

        initialized = true;
    }

    private static void loadFromEnvFile(File file, Map<String, String> config) {
        if (!file.exists() || !file.isFile()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx > 0) {
                    String key = line.substring(0, eqIdx).trim();
                    String value = line.substring(eqIdx + 1).trim();
                    // Strip surrounding quotes if present
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    config.putIfAbsent(key, value);
                }
            }
        } catch (IOException e) {
            System.err.println("[DatabaseManager] Could not read configuration file " + file.getPath() + ": " + e.getMessage());
        }
    }

    private static void loadFromPropertiesFile(File file, Map<String, String> config) {
        if (!file.exists() || !file.isFile()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            Properties prop = new Properties();
            prop.load(reader);
            for (String name : prop.stringPropertyNames()) {
                config.putIfAbsent(name, prop.getProperty(name));
            }
        } catch (IOException e) {
            System.err.println("[DatabaseManager] Could not read properties file " + file.getPath() + ": " + e.getMessage());
        }
    }

    /**
     * Provides a reusable database connection.
     * Callers should manage the connection using try-with-resources.
     *
     * @return an open {@link Connection} to MySQL
     * @throws SQLException if a database access error occurs or credentials are not configured
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeConfig();
        }

        if (dbPassword == null || dbPassword.isEmpty()) {
            throw new SQLException("Database password not provided! Please define DB_PASSWORD in a .env file or as an environment variable.");
        }

        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Re-initializes credentials manually (useful for tests or runtime configuration switches).
     *
     * @param url      JDBC connection URL
     * @param user     Database user
     * @param password Database password
     */
    public static synchronized void configure(String url, String user, String password) {
        dbUrl = url;
        dbUser = user;
        dbPassword = password;
        initialized = true;
    }

    /**
     * Resets the configuration so it will be reloaded on the next getConnection() call.
     */
    public static synchronized void reset() {
        initialized = false;
        dbUrl = null;
        dbUser = null;
        dbPassword = null;
    }

    /**
     * Helper to quickly test if database connection succeeds.
     *
     * @return true if connection is valid, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Connection test failed: " + e.getMessage());
            return false;
        }
    }

    public static String getDbUrl() {
        if (!initialized) initializeConfig();
        return dbUrl;
    }

    public static String getDbUser() {
        if (!initialized) initializeConfig();
        return dbUser;
    }

    /**
     * Cleanly shuts down the MySQL abandoned connection cleanup thread.
     * Prevents lingering threads in short-lived CLI applications or application exit.
     */
    public static void shutdown() {
        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
        } catch (Throwable ignored) {
        }
    }
}
