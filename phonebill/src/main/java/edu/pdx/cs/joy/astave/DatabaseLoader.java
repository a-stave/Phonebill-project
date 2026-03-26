package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.sql.*;

/**
 * Queries an H2 database connection for all calls associated with a given <code>customer</code> name.
 */
public class DatabaseLoader implements PhoneBillParser<PhoneBill> {
    private final Connection conn;
    private final String customer;

    /**
     * Constructor assigns connection and customer name to fields.
     * @param conn the H2 connection being used.
     * @param customer the person to whom the {@link PhoneBill} belongs.
     */
    public DatabaseLoader(Connection conn, String customer) {
        this.conn = conn;
        this.customer = customer;
    }

    /**
     * Creates a phonebill populated with the customer and all existing calls in the database tied to them.
     * @return the current bill associated with a customer.
     * @throws ParserException if a database connection error occurs.
     */
    @Override
    public PhoneBill parse() throws ParserException {
        String query = """
                    SELECT caller, callee, begin_time, end_time
                    FROM phone_calls
                    WHERE customer_id = ?
                    ORDER BY begin_time ASC""";

        try {
            int customerId = findCustomerId(customer);
            PhoneBill bill = new PhoneBill(customer);

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, customerId);
                try (ResultSet result = ps.executeQuery()) {
                    // Parse result set and add each call to the bill
                    while (result.next()) {
                        PhoneCall call = new PhoneCall(
                                result.getString("caller"),
                                result.getString("callee"),
                                result.getTimestamp("begin_time").toLocalDateTime(),
                                result.getTimestamp("end_time").toLocalDateTime()
                        );
                        bill.addPhoneCall(call);
                    }
                }
            }
            return bill;
        } catch (SQLException ex) {
            throw new ParserException("Database error: " + ex.getMessage());
        }
    }

    /**
     * Find a customer ID in the <code>customers</code> table.
     * @param customer the name of the customer being queried.
     * @return the ID associated with that customer
     * @throws SQLException if a database connection error occurs.
     */
    private int findCustomerId(String customer) throws SQLException {
        String query = """
                SELECT id
                FROM customers
                WHERE name = ?""";

        // If customer exists, return ID
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, customer);
            ResultSet result = ps.executeQuery();
            if (result.next())
                return result.getInt(1);
        }

        // Otherwise create new customer and return assigned ID
        query = "INSERT INTO customers(name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }
}