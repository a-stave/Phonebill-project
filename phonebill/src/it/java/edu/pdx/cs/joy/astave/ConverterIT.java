package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

class ConverterIT extends InvokeMainTestCase {

    @TempDir
    File tempDir;

    // Setup for quick testing
    private static final String CUSTOMER = "Nicholas Barebones' Name Broke My Tests";
    private static final String CALLER = "123-456-7890";
    private static final String CALLEE = "800-234-5678";
    private static final LocalDateTime BEGIN = PhoneCall.parseDateTime("1/1/2026 12:34 PM");
    private static final LocalDateTime END = PhoneCall.parseDateTime("1/1/2026 1:23 PM");


    /**
     * Invokes the main method of {@link Converter} with the given arguments.
     */
    private MainMethodResult invokeConverter(String... args) {
        return invokeMain(Converter.class, args);
    }

    @Test
    void noArgsPrintsUsage() {
        MainMethodResult result = invokeConverter();
        assertThat(result.getTextWrittenToStandardError(), containsString("usage: java -cp"));
    }

    @Test
    void wrongNumberOfArgsPrintsError() {
        MainMethodResult result = invokeConverter("fileOnly.txt");
        assertThat(result.getTextWrittenToStandardError(), containsString("Expects two options"));
    }

    @Test
    void converterMovesTextFileIntoDatabase() throws Exception {
        // Create a bill.txt with a few calls
        PhoneBill bill = new PhoneBill(CUSTOMER);
        bill.addPhoneCall(new PhoneCall(CALLER, CALLEE, BEGIN, END));
        bill.addPhoneCall(new PhoneCall(CALLER, CALLEE, BEGIN.plusMinutes(5), END.plusMinutes(5)));
        File textFile = new File(tempDir, "bill.txt");
        try (FileWriter writer = new FileWriter(textFile)) {
            TextDumper dumper = new TextDumper(writer);
            dumper.dump(bill);
        }
        File dbFile = new File(tempDir, "converted.db");
        MainMethodResult result = invokeConverter(textFile.getAbsolutePath(), dbFile.getAbsolutePath());
        assertThat(result.getTextWrittenToStandardError(), is(""));
        File actualDb = new File(dbFile.getAbsolutePath() + ".mv.db");
        assertThat(actualDb.exists(), is(true));

        // Verify with pretty
        String[] args = {"-dbFile", dbFile.getAbsolutePath(), "-pretty", "-", "Nicholas Barebones' Name Broke My Tests",
                "123-456-7890", "800-234-5678", "1/2/2026", "1:00", "PM", "1/2/2026", "1:30", "PM"};
        MainMethodResult result2 = invokeMain(Project4.class, args);
        assertThat(result2.getTextWrittenToStandardOut(), containsString("Phone bill for customer"));
        assertThat(result2.getTextWrittenToStandardOut(), containsString("Number of calls: 3"));
    }
}