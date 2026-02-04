/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.Loaders;
import java.sql.*;
/**
 *
 * @author User
 */
public class DatabaseLoader {

    private static Connection con;
    private static final String DB_NAME = "NihaoSystem";
    private static final String USER = "root";
    private static final String PASS = "root";
    private static final String HOST = "localhost";

    // ✅ Main connection method
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        if (con == null || con.isClosed()) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 1️⃣ Connect to MySQL (without specifying DB first)
            try (Connection tempCon = DriverManager.getConnection(
                    "jdbc:mysql://" + HOST + ":3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila",
                    USER, PASS
            )) {
                // 2️⃣ Ensure database exists
                try (Statement st = tempCon.createStatement()) {
                    st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                    System.out.println("✅ Database ensured: " + DB_NAME);
                }
            }

            // 3️⃣ Connect to the actual database
            con = DriverManager.getConnection(
                    "jdbc:mysql://" + HOST + ":3306/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila",
                    USER, PASS
            );

            // 4️⃣ Ensure all tables exist
            createUsersTable();
            createFoldersTable();
            createTasksTable();
            addCompletedColumnIfMissing();
            addRecurringTaskColumns();

            System.out.println("✅ Connected to: " + DB_NAME);
        }
        return con;
    }

    // 🧩 USERS TABLE
    private static void createUsersTable() {
        String sql = """
        CREATE TABLE IF NOT EXISTS users (
            id INT AUTO_INCREMENT PRIMARY KEY,
            name VARCHAR(100) NOT NULL,
            age INT,
            gender VARCHAR(20),
            email VARCHAR(100),
            username VARCHAR(50) UNIQUE NOT NULL,
            password VARCHAR(255) NOT NULL,
            profile_pic_path VARCHAR(255)  -- new column to store file path
        )
        """;
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("✅ Table ensured: users");
        } catch (SQLException e) {
            System.err.println("❌ Error creating users table: " + e.getMessage());
        }
    }

    // 🗂️ FOLDERS TABLE
    private static void createFoldersTable() {
        String sql = """
        CREATE TABLE IF NOT EXISTS folders (
            id INT AUTO_INCREMENT PRIMARY KEY,
            user_id INT NOT NULL,
            parent_id INT NULL,
            name VARCHAR(100) NOT NULL,
            description TEXT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            UNIQUE(user_id, parent_id, name),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (parent_id) REFERENCES folders(id) ON DELETE CASCADE
        )
    """;

        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("✅ Table ensured: folders (with description & nested folder support)");
        } catch (SQLException e) {
            System.err.println("❌ Error creating folders table: " + e.getMessage());
        }
    }

    // ✅ TASKS TABLE (now supports folders)
    private static void createTasksTable() {
        String sql = """
        CREATE TABLE IF NOT EXISTS tasks (
            id INT AUTO_INCREMENT PRIMARY KEY,
            user_id INT NOT NULL,
            folder_id INT NULL,
            title VARCHAR(255) NOT NULL,
            notes TEXT,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            deadline DATETIME NULL,
            reminder_sent BOOLEAN DEFAULT FALSE,
            task_type VARCHAR(50) DEFAULT 'Simple',
            extra_info VARCHAR(255),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (folder_id) REFERENCES folders(id) ON DELETE SET NULL
        )
    """;
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("✅ Table ensured: tasks (with reminder_sent)");
        } catch (SQLException e) {
            System.err.println("❌ Error creating tasks table: " + e.getMessage());
        }
    }

    // 🔒 Close connection
    public static void close() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                System.out.println("🔒 Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private static void addCompletedColumnIfMissing() {
        try (Statement st = con.createStatement()) {
            // Check if column exists
            ResultSet rs = st.executeQuery(
                    "SELECT * FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_NAME='tasks' AND COLUMN_NAME='completed'"
            );

            if (!rs.next()) { // column does not exist
                st.executeUpdate("ALTER TABLE tasks ADD COLUMN completed BOOLEAN DEFAULT FALSE");
                System.out.println("✅ Column added: completed");
            } else {
                System.out.println("✅ Column already exists: completed");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding completed column: " + e.getMessage());
        }
    }
    private static void addRecurringTaskColumns() {
        try (Statement st = con.createStatement()) {
            // Check and add next_occurrence column
            ResultSet rs1 = st.executeQuery(
                    "SELECT * FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_NAME='tasks' AND COLUMN_NAME='next_occurrence'"
            );

            if (!rs1.next()) {
                st.executeUpdate("ALTER TABLE tasks ADD COLUMN next_occurrence TIMESTAMP NULL");
                System.out.println("✅ Column added: next_occurrence");
            } else {
                System.out.println("✅ Column already exists: next_occurrence");
            }

            // Check and add last_completed column
            ResultSet rs2 = st.executeQuery(
                    "SELECT * FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_NAME='tasks' AND COLUMN_NAME='last_completed'"
            );

            if (!rs2.next()) {
                st.executeUpdate("ALTER TABLE tasks ADD COLUMN last_completed TIMESTAMP NULL");
                System.out.println("✅ Column added: last_completed");
            } else {
                System.out.println("✅ Column already exists: last_completed");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding recurring task columns: " + e.getMessage());
        }
    }
}
