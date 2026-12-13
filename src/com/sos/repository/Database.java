package com.sos.repository;

import com.sos.exception.AppException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** One place for the MySQL connection settings. Change USER and PASSWORD to match your MySQL. */
public final class Database {
    private static final String URL =
            "jdbc:mysql://localhost:3306/sos_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "dbms";

    private Database() { }

    /** A new connection per call, so the HTTP thread and the dispatcher thread never share one. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Called once at startup so a wrong password / stopped MySQL gives a clear message. */
    public static void check() throws AppException {
        try (Connection c = getConnection()) {
            // connection opened and closed: all good
        } catch (SQLException e) {
            throw new AppException(500, "Cannot connect to MySQL (" + e.getMessage() + ")");
        }
    }
}
