package com.pawguard.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC connection and MySQL schema bootstrap.
 * Configure pawguard.db.url/user/password as JVM properties or environment variables
 * PAWGUARD_DB_URL, PAWGUARD_DB_USER, PAWGUARD_DB_PASSWORD.
 */
public final class DatabaseManager {
    private static final String DEFAULT_URL =
        "jdbc:mysql://127.0.0.1:3306/pawguard"
        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "pawguard_app";
    private static final String DEFAULT_PASSWORD = "";

    private final String url;
    private final String username;
    private final String password;

    public DatabaseManager() {
        this(config("pawguard.db.url", "PAWGUARD_DB_URL", DEFAULT_URL),
             config("pawguard.db.user", "PAWGUARD_DB_USER", DEFAULT_USER),
             config("pawguard.db.password", "PAWGUARD_DB_PASSWORD", DEFAULT_PASSWORD));

        System.out.println("PawGuard DB URL: " + this.url);
    }

    public DatabaseManager(String url, String username, String password) {
        this.url = require(url, "URL");
        this.username = username == null ? "" : username.trim();
        this.password = password == null ? "" : password;
    }

    private static String config(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(environment);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String require(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Database " + name + " wajib diisi.");
        return value.trim();
    }

    public String getUrl() { return url; }

    /** Loads the app-bundled connector explicitly for Tomcat's webapp classloader. */
    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J tidak ditemukan di WEB-INF/lib", e);
        }
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Creates tables only; create the pawguard database once in phpMyAdmin first.
     * DDL is idempotent so restarting/redeploying the webapp keeps existing rows.
     */
    public void initSchema() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS shelter_settings (id INT PRIMARY KEY, capacity INT NOT NULL) ENGINE=InnoDB",
            "INSERT IGNORE INTO shelter_settings(id,capacity) VALUES(1,100)",
            "CREATE TABLE IF NOT EXISTS users (" +
                "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, role VARCHAR(24) NOT NULL, " +
                "full_name VARCHAR(120) NOT NULL, email VARCHAR(160) NOT NULL, phone VARCHAR(40), " +
                "username VARCHAR(80) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL, extra1 VARCHAR(160), extra2 VARCHAR(160)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS animals (" +
                "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, species VARCHAR(24) NOT NULL, name VARCHAR(80) NOT NULL, " +
                "age_in_months INT NOT NULL, gender VARCHAR(12) NOT NULL, weight_kg DECIMAL(8,2) NOT NULL, " +
                "arrival_date DATE NOT NULL, status VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE', photo_path VARCHAR(500), " +
                "breed VARCHAR(120), dog_size VARCHAR(16), needs_daily_walk BOOLEAN, indoor_only BOOLEAN, litter_trained BOOLEAN, " +
                "cage_size_cm INT, neutered BOOLEAN, can_fly BOOLEAN, species_name VARCHAR(100)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS medical_records (" +
                "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, animal_id INT NOT NULL, vet_id INT, record_date DATE NOT NULL, " +
                "type VARCHAR(24) NOT NULL, description TEXT, next_due_date DATE, " +
                "CONSTRAINT fk_medical_animal FOREIGN KEY (animal_id) REFERENCES animals(id) ON DELETE CASCADE, " +
                "CONSTRAINT fk_medical_vet FOREIGN KEY (vet_id) REFERENCES users(id) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS care_tasks (" +
                "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, animal_id INT NOT NULL, volunteer_id INT, title VARCHAR(160) NOT NULL, " +
                "type VARCHAR(24) NOT NULL, due_date DATE NOT NULL, status VARCHAR(24) NOT NULL DEFAULT 'OPEN', " +
                "CONSTRAINT fk_task_animal FOREIGN KEY (animal_id) REFERENCES animals(id) ON DELETE CASCADE, " +
                "CONSTRAINT fk_task_volunteer FOREIGN KEY (volunteer_id) REFERENCES users(id) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS lifestyle_profiles (" +
                "adopter_id INT NOT NULL PRIMARY KEY, housing_type VARCHAR(24) NOT NULL, house_area_m2 INT NOT NULL, " +
                "has_yard BOOLEAN NOT NULL, experience_level INT NOT NULL, free_hours_per_day DECIMAL(5,2) NOT NULL, " +
                "has_children BOOLEAN NOT NULL, has_other_pets BOOLEAN NOT NULL, " +
                "CONSTRAINT fk_profile_adopter FOREIGN KEY (adopter_id) REFERENCES users(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
            "CREATE TABLE IF NOT EXISTS adoption_applications (" +
                "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, adopter_id INT NOT NULL, animal_id INT NOT NULL, admin_id INT, " +
                "application_date DATE NOT NULL, match_score INT NOT NULL, status VARCHAR(24) NOT NULL DEFAULT 'PENDING', review_note TEXT, " +
                "CONSTRAINT fk_application_adopter FOREIGN KEY (adopter_id) REFERENCES users(id), " +
                "CONSTRAINT fk_application_animal FOREIGN KEY (animal_id) REFERENCES animals(id), " +
                "CONSTRAINT fk_application_admin FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        };
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : ddl) statement.execute(sql);
            // Migrasi lokal yang mempertahankan data tugas lama.
            try (var columns = connection.getMetaData().getColumns(connection.getCatalog(), null, "care_tasks", "minutes_spent")) {
                if (!columns.next()) statement.execute("ALTER TABLE care_tasks ADD COLUMN minutes_spent INT NOT NULL DEFAULT 0");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyiapkan skema MySQL PawGuard. Periksa MySQL aktif, database, dan kredensial.", e);
        }
    }
}