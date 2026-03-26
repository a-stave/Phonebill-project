package edu.pdx.cs.joy.astave;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages setup of a database schema for Project 4.
 */
public class DatabaseInitializer {
    /**
     * Creates a <code>customers</code> and <code>phone_calls</code> table in the database, according to the Project 4
     * schema.
     * @param conn a JDBC H2 database connection.
     * @throws SQLException if a database access error occurs or this method is called on a closed connection.
     */
    public static void initialize(Connection conn) throws SQLException {
        String createCustomersTable = """
                    CREATE TABLE IF NOT EXISTS customers (
                    id IDENTITY PRIMARY KEY,
                    name VARCHAR(255) UNIQUE NOT NULL
                    )""";
        String createPhonecallsTable = """
                    CREATE TABLE IF NOT EXISTS phone_calls (
                    id IDENTITY PRIMARY KEY,
                    caller VARCHAR(12) NOT NULL,
                    callee VARCHAR(12) NOT NULL,
                    customer_id INTEGER NOT NULL,
                    begin_time TIMESTAMP NOT NULL,
                    end_time TIMESTAMP NOT NULL,
                    FOREIGN KEY (customer_id) REFERENCES customers(id)
                    )""";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createCustomersTable);
            stmt.execute(createPhonecallsTable);
        }
    }
}