package com.pawguard.util;

import java.sql.Connection;
import java.sql.SQLException;

/** Factory koneksi MySQL. Pengaturan dapat dioverride untuk lingkungan lokal. */
public final class DatabaseConnection {
    private DatabaseConnection() { }
    public static Connection open() throws SQLException { return new com.pawguard.repository.DatabaseManager().getConnection(); }
    public static String getUrl() { return new com.pawguard.repository.DatabaseManager().getUrl(); }
}
