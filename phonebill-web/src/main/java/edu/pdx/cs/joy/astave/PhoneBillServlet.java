package edu.pdx.cs.joy.astave;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.*;

/**
 * A servlet that manages {@link PhoneBill} and {@link PhoneCall} data for multiple customers. The servlet supports creating
 * new phone calls, retrieving entire phone bills, retrieving calls in a bill within a date range, and clearing stored data.
 * All responses are returned using {@link TextDumper}.
 * Supported Operations:
 *   <code>GET /phonebill/calls?customer=name</code>    Returns the full bill for a given customer.
 *   <code>GET /phonebill/calls?customer=name&amp;begin=...&amp;end=...</code>    Returns only the calls whose begin time falls
 *     within the inclusive range <code>[begin, end]</code>. Both parameters must be supplied.
 *   <code>POST /phonebill/calls</code>    Creates a new phone call. Required parameters include customer, caller and callee
 *     number, and begin and end time.
 *   <code>DELETE /phonebill/calls</code>    Removes all stored phone bills. (For integration tests only!)
 */
public class PhoneBillServlet extends HttpServlet {
    public static final String CUSTOMER_PARAMETER = "customer";
    public static final String CALLER_NUMBER_PARAMETER = "callerNumber";
    public static final String CALLEE_NUMBER_PARAMETER = "calleeNumber";
    public static final String BEGIN_PARAMETER = "begin";
    public static final String END_PARAMETER = "end";
    private final Map<String, PhoneBill> phoneBills = new HashMap<>();      // Bills are keyed to customer name

    /**
     * Handles HTTP GET requests. Depending on supplied parameters this method returns either a complete phone bill or a
     * partial phone bill containing only calls which began within the specified date range.
     * @param request The HTTP request containing query parameters.
     * @param response The HTTP response used to return bill data or errors.
     * @throws IOException If an error occurs while writing the response.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");

        String customer = getParameter(CUSTOMER_PARAMETER, request);
        if (null == customer) {
            missingRequiredParameter(response, CUSTOMER_PARAMETER);
            return;
        }
        PhoneBill bill = phoneBills.get(customer);
        if (null == bill) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No phone bill found for customer '" + customer + "'");
            return;
        }
        String begin = getParameter(BEGIN_PARAMETER, request);
        String end = getParameter(END_PARAMETER, request);

        // Get all calls
        if ((null == begin) && (null == end)) {
            writeBill(response, bill);
            return;
        }

        // Get select calls (must specify both)
        if ((null == begin) || (null == end)) {
            response.sendError(HttpServletResponse.SC_PRECONDITION_FAILED, "Both begin and end must be supplied for a search");
            return;
        }
        try {
            LocalDateTime beginTime = PhoneCall.parseDateTime(begin);
            LocalDateTime endTime = PhoneCall.parseDateTime(end);

            // Get select calls that begin during period [begin, end]
            PhoneBill partial = new PhoneBill(customer);
            for (PhoneCall call : bill.getPhoneCalls()) {
                if (!call.getBeginTime().isBefore(beginTime) && !call.getBeginTime().isAfter(endTime)) {
                    partial.addPhoneCall(call);
                }
            }
            writeBill(response, partial);

        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        }
    }

    /**
     * Handles HTTP Post requests to create a new phone call. All parameters (<code>customer</code>, <code>callerNumber</code>,
     * <code>calleeNumber</code>, <code>begin</code>, and <code>end</code>) are required. If the customer does not already have
     * a phone bill a new one is created automatically.
     * @param request The HTTP request containing form parameters.
     * @param response The HTTP response used to confirm creation or report errors.
     * @throws IOException If an error occurs while writing the response.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        String customer = getParameter(CUSTOMER_PARAMETER, request);
        String caller = getParameter(CALLER_NUMBER_PARAMETER, request);
        String callee = getParameter(CALLEE_NUMBER_PARAMETER, request);
        String begin = getParameter(BEGIN_PARAMETER, request);
        String end = getParameter(END_PARAMETER, request);

        // Validate required parameters
        if (customer == null) { missingRequiredParameter(response, CUSTOMER_PARAMETER); return; }
        if (caller == null)   { missingRequiredParameter(response, CALLER_NUMBER_PARAMETER); return; }
        if (callee == null)   { missingRequiredParameter(response, CALLEE_NUMBER_PARAMETER); return; }
        if (begin == null)    { missingRequiredParameter(response, BEGIN_PARAMETER); return; }
        if (end == null)      { missingRequiredParameter(response, END_PARAMETER); return; }

        try {
            LocalDateTime beginTime = PhoneCall.parseDateTime(begin);
            LocalDateTime endTime = PhoneCall.parseDateTime(end);
            PhoneCall call = new PhoneCall(caller, callee, beginTime, endTime);

            PhoneBill bill = phoneBills.computeIfAbsent(customer, PhoneBill::new);
            bill.addPhoneCall(call);

            response.setStatus(HttpServletResponse.SC_CREATED);
            PrintWriter pw = response.getWriter();
            pw.println("Call added to " + customer + "'s bill");
            pw.flush();

        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        }
    }

    /**
     * Handles HTTP Delete requests by removing all stored phone bills. This is primarily intended for integration tests.
     * @param request The HTTP request.
     * @param response The HTTP response confirming deletion.
     * @throws IOException If an error occurs while writing the response.
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        phoneBills.clear();
        response.setStatus(HttpServletResponse.SC_OK);
        PrintWriter pw = response.getWriter();
        pw.println("All phone bills deleted");
        pw.flush();
    }

    /**
     * Writes the given {@link PhoneBill} to the HTTP response using {@link TextDumper}.
     * @param response The HTTP response.
     * @param bill The bill to serialize.
     * @throws IOException If an error occurs while writing output.
     */
    private void writeBill(HttpServletResponse response, PhoneBill bill) throws IOException {
        PrintWriter pw = response.getWriter();
        TextDumper dumper = new TextDumper(pw);
        dumper.dump(bill);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /**
     * Sends a standardized error response indicating that a required parameter was not supplied.
     * @param response The HTTP response.
     * @param parameterName The missing parameter.
     * @throws IOException If an error occurs while sending the error.
     */
    private void missingRequiredParameter(HttpServletResponse response, String parameterName)
            throws IOException {
        response.sendError(HttpServletResponse.SC_PRECONDITION_FAILED, "Missing required parameter: " + parameterName);
    }

    /**
     * Retrieves a request parameter by name. Blank or whitespace-only values are treated as missing and return <code>null</code>.
     * @param name The parameter name.
     * @param request The HTTP request.
     * @return The trimmed parameter value, or <code>null</code> if missing or blank.
     */
    private String getParameter(String name, HttpServletRequest request) {
        String value = request.getParameter(name);
        return (null == value || value.isBlank()) ? null : value;
    }

    /**
     * Logs a message to standard output with a servlet-specific prefix.
     * @param message The message to log.
     */
    @Override
    public void log(String message) {
        System.out.println("[PhoneBillServlet] " + message);
    }
}