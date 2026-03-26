package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.is;

/**
 * Tests the functionality of the {@link Project4} main class.
 */
class Project4IT extends InvokeMainTestCase {

    @TempDir
    File tempDir;

    // Setup for quick testing
    private String[] validArgs() {
        return new String[]{
                "Nicholas Barebones' Name Broke My Tests", "123-456-7890", "800-234-5678",
                "1/1/2026", "12:34", "PM", "1/1/2026", "1:23", "PM"
        };
    }

    /**
     * Invokes the main method of {@link Project4} with the given arguments.
     */
    private MainMethodResult invokeMain(String... args) {
        return invokeMain( Project4.class, args );
    }

    @Test
    void testNoCommandLineArguments() {
        MainMethodResult result = invokeMain();
        assertThat(result.getTextWrittenToStandardError(), containsString("usage: java -jar target/phonebill-1.0.0.jar"));
    }

    @Test
    void testREADMEOption() {
        MainMethodResult result = invokeMain("-README");
        assertThat(result.getTextWrittenToStandardOut(), containsString("Project 4 README"));
    }

    @Test
    void testPrintOptionCall() {
        String[] args = concat(new String[]{"-print"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Phone call from "));
    }

    @Test
    void testInvalidOptionCall() {
        String[] args = concat(new String[]{"-invalidOption"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Invalid option"));
    }

    @Test
    void testTooManyArgsPrintsError() {
        String[] args = concat(validArgs(), new String[]{"extra", "arguments"});
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Too many arguments"));
    }

    @Test
    void testTooFewArgsPrintsError() {
        MainMethodResult result = invokeMain("John 123-456-7890");
        assertThat(result.getTextWrittenToStandardError(), containsString("The following arguments are missing:"));
    }

    @Test
    void missingTextFileNamePrintsError() {
        String[] args = concat(new String[]{"-textFile"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Missing filename after -textFile option"));
    }

    @Test
    void missingPrettyNamePrintsError() {
        String[] args = concat(new String[]{"-pretty"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Missing filename after -pretty option"));
    }

    @Test
    void validArgsWithTextFileCreatesFile() throws Exception {
        File file = new File(tempDir, "bill.txt");
        String[] args = concat(new String[]{"-textFile", file.getAbsolutePath()}, validArgs());
        invokeMain(args);

        String contents = Files.readString(file.toPath());
        assertThat(contents, containsString("Nicholas Barebones"));
        assertThat(contents, containsString("123-456-7890"));
    }

    @Test
    void validArgsWithTextFileAndPrettyWritesPrettyFormat() throws Exception {
        File file = new File(tempDir, "bill.txt");
        String[] args = concat(new String[]{"-textFile", file.getAbsolutePath(), "-pretty", file.getAbsolutePath()}, validArgs());
        invokeMain(args);

        String contents = Files.readString(file.toPath());
        assertThat(contents, containsString("Phone bill for customer: Nicholas Barebones"));
        assertThat(contents, containsString("Duration"));
    }

    @Test
    void validArgsWithPrettyWritesToStandardOut() {
        String[] args = concat(new String[]{"-pretty", "-"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Phone bill for customer: Nicholas Barebones"));
        assertThat(result.getTextWrittenToStandardOut(), containsString("Duration"));
    }

    @Test
    void validArgsWithDbFileCreatesDatabase() throws Exception {
        File dbpath = new File(tempDir, "phonebill.db");
        File actualDB = new File(dbpath.getAbsolutePath() + ".mv.db");

        String[] args = concat(new String[]{"-dbFile", dbpath.getAbsolutePath(), "-print"}, validArgs());
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardOut(), containsString("phone bill with 1 phone calls"));
        assertThat(actualDB.exists(), is(true));
        String[] args2 = concat(new String[]{"-dbFile", dbpath.getAbsolutePath(), "-pretty", "-"}, validArgs());
        MainMethodResult result2 = invokeMain(args2);
        assertThat(result2.getTextWrittenToStandardOut(), containsString("Phone bill for customer:"));
    }

    @Test
    void dbFileLoadsExistingCallsAndAddsNewOne() throws Exception {
        File dbpath = new File(tempDir, "phonebill.db");

        String[] args = concat(new String[]{"-dbFile", dbpath.getAbsolutePath()}, validArgs());
        invokeMain(args);

        String[] args2 = {"-dbFile", dbpath.getAbsolutePath(), "Nicholas Barebones' Name Broke My Tests", "111-111-1111",
                "222-222-2222", "1/1/2026", "1:00", "PM", "1/1/2026", "1:30", "PM"};
        invokeMain(args2);

        String[] args3 = {"-dbFile", dbpath.getAbsolutePath(), "-pretty", "-", "Nicholas Barebones' Name Broke My Tests",
                "111-111-1111", "123-456-7890", "1/5/2026", "12:00", "AM", "1/5/2026", "5:00", "AM"};
        MainMethodResult result = invokeMain(args3);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Phone bill for customer:"));
        assertThat(result.getTextWrittenToStandardOut(), containsString("Number of calls: 3"));
    }

    // TODO -pretty lets us add duplicate calls while -dbFile does not, leading to confusing behavior
    @Test
    void callsThatAreEquivalentAreNotAddedToDB() throws Exception {
        File dbpath = new File(tempDir, "phonebill.db");

        String[] args = concat(new String[]{"-dbFile", dbpath.getAbsolutePath()}, validArgs());
        invokeMain(args);
        invokeMain(args);

        String[] args2 = concat(new String[]{"-dbFile", dbpath.getAbsolutePath(), "-pretty", "-"}, validArgs());
        MainMethodResult result = invokeMain(args2);
        assertThat(result.getTextWrittenToStandardOut(), containsString("Number of calls: 2"));
    }

    // TODO old tests should probably be recycled or refactored
    @Test
    void testMissingPhoneNumberArg() {
        MainMethodResult result = invokeMain("-print", "John", "123-456-7890", "1/1/2026", "1:23", "AM", "1/1/2026", "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Callee Phone Number"));
    }

    @Test
    void testMissingStartTimeArg() {
        MainMethodResult result = invokeMain("-print", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1/1/2026",
                "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Call Began"));
    }

    @Test
    void testMissingEndTimeArg() {
        MainMethodResult result = invokeMain("-print", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM",
                "1/1/2026", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Time Call Ended"));
    }

    @Test
    void testEndDateArg() {
        MainMethodResult result = invokeMain("-print", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM",
                "1:35", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Date Call Ended"));
    }

    @Test
    void testMissingManyArgs() {
        MainMethodResult result = invokeMain("-print", "John");
        String err = result.getTextWrittenToStandardError();
        assertThat(err, containsString("Date Call Began"));
        assertThat(err, containsString("Date Call Ended"));
        assertThat(err, containsString("Time Call Began"));
        assertThat(err, containsString("Time Call Ended"));
        assertThat(err, containsString("Caller Phone Number"));
        assertThat(err, containsString("Callee Phone Number"));
    }

    @Test
    void testValidArgsNoPrint() {
        MainMethodResult result = invokeMain("John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString(""));
        assertThat(result.getTextWrittenToStandardOut(), containsString(""));
    }

    @Test
    void testInvalidPhoneNumber() {
        MainMethodResult result = invokeMain("-print", "John", "ABC-DEF-GHIJ", "123-456-7890", "1/1/2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Invalid phone number"));
    }

    @Test
    void testInvalidDate() {
        MainMethodResult result = invokeMain("-print", "John", "098-765-4321", "123-456-7890", "1-1-2026", "1:23", "AM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Invalid call time"));
    }

    @Test
    void testInvalidTime() {
        MainMethodResult result = invokeMain("-print", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1300", "PM", "1/1/2026",
                "1:45", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("Invalid call time"));
    }

    @Test
    void testMissingCustomer() {
        MainMethodResult result = invokeMain("123-456-7890", "098-765-4321", "1/1/2026", "13:00", "AM", "1/1/2026", "14:00", "AM");
        assertThat(result.getTextWrittenToStandardError(), containsString("The following arguments are missing:\n\t- Customer Name"));
    }

    // TODO Refactor to use TempDir
    @Test
    void testMismatchedCustomerFileIO() {
        String[] args = {"-textFile", "testMismatchedCustomerFileIO.txt", "John", "123-456-7890", "098-765-4321", "1/1/2026", "1:23", "AM", "1/1/2026", "4:56", "AM"};
        invokeMain(args);
        args[2] = "Jim";
        MainMethodResult result = invokeMain(args);
        assertThat(result.getTextWrittenToStandardError(), containsString("Customer name in file does not match command line"));

        // Tear down
        File file = new File("testMismatchedCustomerFileIO.txt");
        if (file.exists()) {
            if(!file.delete()) {
                System.err.println("Failed to delete file in `./Project3IT.java/testMismatchedCustomerFileIO`");
            }
        }
    }

    /**
     * Helper function to concatenate separate arrays of args.
     * @param first args to start.
     * @param second args to concatenate.
     * @return an array copy of the two lists, now concatenated.
     */
    private static String[] concat(String[] first, String[] second) {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, first);
        Collections.addAll(list, second);
        return list.toArray(new String[0]);
    }
}