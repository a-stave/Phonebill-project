package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.sql.*;

/**
 * A printer which outputs any {@link PhoneCall}s in a {@link PhoneBill} to an H2 database.
 */
public class DatabaseDumper implements PhoneBillDumper<PhoneBill> {
    private final Connection conn;

    /**
     * Creates a writer associated with an open JDBC H2 connection.
     * @param conn an H2 connection.
     */
    public DatabaseDumper(Connection conn) {
        this.conn = conn;
    }

    /**
     * Dumps the contents of a phone bill which are not found in a database file into said file.
     * @param bill A phone bill with one or more phone calls.
     * @throws IOException if a database access error occurs or a connection is closed.
     */
    @Override
    public void dump(PhoneBill bill) throws IOException {
        try {
            // Find customer ID or create one
            int customerId = findCustomerId(bill.getCustomer());
            if (-1 == customerId) {
                customerId = createCustomer(bill.getCustomer());
            }

            // Iterate through calls list, adding any calls not already in the database to it
            // Note two calls which share a caller and begin time are considered equal, meaning only one will be added as
            // a record to the database to avoid duplication
            for (PhoneCall call : bill.getPhoneCalls()) {
                if (!callExists(customerId, call)) {
                    insertCall(customerId, call);
                }
            }
        } catch (SQLException ex) {
            throw new IOException("Database error: " + ex.getMessage());
        }
    }

    /**
     * Finds the ID associated with a given customer.
     * @param name the name of the customer being queried.
     * @return the customer's ID or -1 if no match is found in the <code>customers</code> table.
     * @throws SQLException if a database access error occurs.
     */
    private int findCustomerId(String name) throws SQLException {
        String query = "SELECT id FROM customers WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, name);
            ResultSet result = ps.executeQuery();
            if (result.next()) {
                return result.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Creates a new record in the <code>customers</code> table with the associated name.
     * @param name the name of the customer to be added to the table.
     * @return the ID associated with the new record.
     * @throws SQLException if the database cannot be accessed.
     */
    private int createCustomer(String name) throws SQLException {
        String query = "INSERT INTO customers(name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    /**
     * Checks if a record matching a call already exists in the database, i.e. shares its caller and begin time.
     * @param customerId the customer associated with the call.
     * @param call the call to be added to the database.
     * @return a boolean stating whether a record matching <code>call</code> already exists in the database.
     * @throws SQLException if a database access error occurs.
     */
    private boolean callExists(int customerId, PhoneCall call) throws SQLException {
        String query = """
                SELECT COUNT(*)
                FROM phone_calls
                WHERE customer_id = ?
                AND caller = ?
                AND callee = ?
                AND begin_time = ?
                AND end_time = ?""";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, customerId);
            ps.setString(2, call.getCaller());
            ps.setString(3, call.getCallee());
            ps.setTimestamp(4, Timestamp.valueOf(call.getBeginTime()));
            ps.setTimestamp(5, Timestamp.valueOf(call.getEndTime()));

            ResultSet result = ps.executeQuery();
            result.next();
            return result.getInt(1) > 0;
        }
    }

    /**
     * Inserts a call as a new record into the database. Should only be run after <code>DatabaseDumper.callExists()</code>.
     * @param customerId the customer associated with the call.
     * @param call the call to be added to the database.
     * @throws SQLException if a database access error occurs.
     */
    private void insertCall(int customerId, PhoneCall call) throws SQLException {
        String query = """
                INSERT INTO phone_calls(caller, callee, customer_id, begin_time, end_time)
                VALUES (?, ?, ?, ?, ?)""";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, call.getCaller());
            ps.setString(2, call.getCallee());
            ps.setInt(3, customerId);
            ps.setTimestamp(4, Timestamp.valueOf(call.getBeginTime()));
            ps.setTimestamp(5, Timestamp.valueOf(call.getEndTime()));
            ps.executeUpdate();
        }
    }
}