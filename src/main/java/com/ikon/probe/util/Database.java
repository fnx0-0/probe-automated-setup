/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.util;

import com.ikon.probe.App;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database
implements AutoCloseable {
    private static Database single_instance = null;
    private Connection connection;

    private Database(String databaseDirectoryPath) {
        String url = "jdbc:sqlite:" + databaseDirectoryPath + "database.db";
        try {
            App.logger.info("Connecting to database.");
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(url);
            App.logger.info("Database connection opened successfully.");
        }
        catch (ClassNotFoundException e) {
            App.logger.error("SQLite JDBC driver not found.");
            App.logger.error(App.getStackTrace(e));
        }
        catch (SQLException e) {
            App.logger.error("Error initializing the database.");
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public static synchronized Database getInstance(String databaseDirectoryPath) {
        if (single_instance == null) {
            single_instance = new Database(databaseDirectoryPath);
        }
        return single_instance;
    }

    public Statement createStatement() throws SQLException {
        return this.connection.createStatement();
    }

    public void close() throws Exception {
        App.logger.info("Closing database connection");
        if (this.connection != null) {
            this.connection.close();
        }
    }
}
