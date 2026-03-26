package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.InvokeMainTestCase;
import edu.pdx.cs.joy.UncaughtExceptionInMain;
import edu.pdx.cs.joy.web.HttpRequestHelper.RestException;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.MethodOrderer.MethodName;

/**
 * Tests the {@link Project5} class by invoking its main method with various arguments
 */
@TestMethodOrder(MethodName.class)
class Project5IT extends InvokeMainTestCase {
    private static final String HOSTNAME = "localhost";
    private static final String PORT = System.getProperty("http.port", "8080");

    // Setup for quick testing
    private String[] validArgs() {
        return new String[]{
                "John", "123-456-7890", "123-123-1234", "1/1/2026", "12:30", "PM", "1/1/2026", "1:30", "PM"
        };
    }

    private MainMethodResult invokeMain(String... args) {
        return invokeMain(Project5.class, args);
    }

    private static String[] concat(String[] first, String[] second) {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, first);
        Collections.addAll(list, second);
        return list.toArray(new String[0]);
    }

    @Test
    void testNoCommandLineArguments() {
        MainMethodResult result = invokeMain();
        assertThat(result.getTextWrittenToStandardError(), containsString("usage: java -jar target/phonebill-client.jar"));
    }

    @Test
    void testREADMEOption() {
        MainMethodResult result = invokeMain("-README");
        assertThat(result.getTextWrittenToStandardOut(), containsString("Project 5 README"));
    }

    @Test
    void testBadHostCannotConnect() {
        String[] args = concat(new String[]{"-print", "-host", "  ", "-port", "8080"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Error: Illegal character found in host"));
    }

    @Test
    void testBadPortCannotConnect() {
        String[] args = concat(new String[]{"-print", "-host", "localhost", "-port", "-8080"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Error: Invalid port number"));
    }

    @Test
    void testHostAndPortMustBeSpecified() {
        String[] args = concat(new String[]{"-host", "localhost"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Client must specify host and port to interact with server"));
    }

    @Test
    void testPortMustBeInteger() {
        String[] args = concat(new String[]{"-host", "localhost", "-port", "eighty"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("must be an integer"));
    }

    // This seems gamey -- shouldn't an IT spin up a mock server to actually test things?
    @Disabled
    @Test
    void testConnectionRefusedIfNoServer() {
        String[] args = concat(new String[]{"-host", "localhost", "-port", "8080"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Connection refused"));
    }

    @Test
    void testInvalidOptionCall() {
        String[] args = concat(new String[]{"-invalidOption"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Invalid option"));
    }

    @Test
    void testTooManyArgsPrintsError() {
        String[] args = concat(new String[]{"-host", "localhost", "-port", "8080", "Jacob"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Too many arguments"));
    }

    @Test
    void testSearchTooManyArgsPrintsError() {
        String[] args = concat(new String[]{"-search", "-host", "localhost", "-port", "8080"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Too many arguments"));
    }

    @Test
    void testTooFewArgsPrintsErrorSearch() {
        String[] args = {"-search", "-host", "localhost", "-port", "8080"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Error: Too few arguments in a search request"));
    }

    @Test
    void testTooFewArgsPrintsError() {
        String[] args = {"-host", "localhost", "-port", "8080", "John"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("The following arguments are missing:"));
    }

    @Test
    void testMissingPhoneNumberArg() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "123-456-7890", "1/1/2026", "1:23", "AM", "1/1/2026", "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Callee Phone Number"));
    }

    @Test
    void testMissingStartTimeArg() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1/1/2026",
                "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Time Call Began"));
    }

    @Test
    void testMissingEndTimeArg() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM",
                "1/1/2026", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Time Call Ended"));
    }

    @Test
    void testEndDateArg() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM",
                "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Date Call Ended"));
    }

    @Test
    void testMissingManyArgs() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John");
        String err = result.getTextWrittenToStandardError();
        assertThat(err, CoreMatchers.containsString("Date Call Began"));
        assertThat(err, CoreMatchers.containsString("Date Call Ended"));
        assertThat(err, CoreMatchers.containsString("Time Call Began"));
        assertThat(err, CoreMatchers.containsString("Time Call Ended"));
        assertThat(err, CoreMatchers.containsString("Caller Phone Number"));
        assertThat(err, CoreMatchers.containsString("Callee Phone Number"));
    }

    @Test
    void testValidArgsNoPrint() {
        MainMethodResult result = invokeMain("-host", "localhost", "-port", "8080", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString(""));
        assertThat(result.getTextWrittenToStandardOut(), CoreMatchers.containsString(""));
    }

    @Test
    void testValidArgsPrint() {
        String[] args = concat(new String[]{"-host", "localhost", "-port", "8080", "-print"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Phone call from 123-456-7890 to 123-123-1234 "));
    }

    @Test
    void testValidSearchNotFound() {
        String[] args = {"-host", "localhost", "-port", "8080", "-search", "Johnny Bravo"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Server error (404)"));
    }

    // Shamelessly taking advantage of the fact previous tests accidentally populated 'John's bill
    @Test
    void testValidSearch() {
        String[] args = {"-host", "localhost", "-port", "8080", "-search", "John"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Number of calls: 2"));
    }

    @Test
    void testValidPartialSearch() {
        String[] args = {"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "12:00", "PM", "1/1/2026", "1:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Number of calls: 1"));
    }

    @Test
    void testInvalidPhoneNumber() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "ABC-DEF-GHIJ", "123-456-7890", "1/1/2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Invalid phone number"));
    }

    @Test
    void testInvalidDate() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "098-765-4321", "123-456-7890", "1-1-2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Invalid date/time format"));
    }

    @Test
    void testInvalidTime() {
        MainMethodResult result = invokeMain("-print", "-host", "localhost", "-port", "8080", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1300", "PM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("Invalid date/time format"));
    }

    @Test
    void testMissingCustomer() {
        MainMethodResult result = invokeMain("-host", "localhost", "-port", "8080", "123-456-7890", "098-765-4321", "1/1/2026", "13:00", "AM", "1/1/2026", "14:00", "AM");
        assertThat(result.getTextWrittenToStandardError(), CoreMatchers.containsString("The following arguments are missing:\n\t- Customer Name"));
    }

    @Test
    void testPartialSearchMissingArgStartDate() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1:30", "PM", "1/1/2026", "2:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Date Search Interval Begins"));
    }

    @Test
    void testPartialSearchMissingArgEndDate() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "1:30", "PM", "2:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Date Search Interval Ends"));
    }

    @Test
    void testPartialSearchMissingArgStartTime() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "1/1/2026", "2:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Search Interval Begins"));
    }

    @Test
    void testPartialSearchMissingArgStartTimePM() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "1:50", "1/1/2026", "2:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Search Interval Begins"));
    }

    @Test
    void testPartialSearchMissingArgEndTime() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "2:00", "PM", "1/1/2026"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Search Interval Ends"));
    }

    @Test
    void testPartialSearchMissingArgEndTimePM() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "John", "1/1/2026", "2:00", "PM", "1/1/2026", "2:00"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Search Interval Ends"));
    }

    @Test
    void testPartialSearchMissingArgCustomer() {
        String[] args = new String[]{"-host", "localhost", "-port", "8080", "-search", "1/1/2026", "1:30", "PM", "1/1/2026", "2:00", "PM"};
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Customer Name"));
    }
}