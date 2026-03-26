package edu.pdx.cs.joy.astave;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItemInArray;

public class PrettyPrinterTest {
    private static final String CUSTOMER = "Nicholas Barebones' Name Broke My Tests";
    private static final String CALLER = "123-456-7890";
    private static final String CALLEE = "800-234-5678";
    private static final LocalDateTime BEGIN = PhoneCall.parseDateTime("1/1/2026 12:34 PM");
    private static final LocalDateTime END = PhoneCall.parseDateTime("1/1/2026 1:23 PM");

    /**
     * Create a valid call for quick setup.
     * @return a phone call.
     */
    private PhoneCall createCall() {
        return new PhoneCall(CALLER, CALLEE, BEGIN, END);
    }

    @TempDir
    File tempDir;

    @Test
    void prettyPrintsEmptyBill() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);
        File file = new File(tempDir, "bill.txt");
        PrettyPrinter printer = new PrettyPrinter(file.getAbsolutePath());
        printer.dump(bill);

        String output = Files.readString(file.toPath());
        assertThat(output, containsString("Phone bill for: " + CUSTOMER));
        assertThat(output, containsString("Number of calls: 0"));
    }

    @Test
    void prettyPrintsSingleCall() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);
        bill.addPhoneCall(createCall());

        File file = new File(tempDir, "bill.txt");
        PrettyPrinter printer = new PrettyPrinter(file.getAbsolutePath());
        printer.dump(bill);

        String output = Files.readString(file.toPath());
        assertThat(output, containsString("Call from " + CALLER + " to " + CALLEE));
        assertThat(output, containsString("Duration: 49 minutes"));
    }

    @Test
    void prettyPrintsMultipleCalls() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);
        bill.addPhoneCall(createCall());
        bill.addPhoneCall(new PhoneCall("111-111-1111", "222-222-2222",
                BEGIN.plusMinutes(1), END.plusMinutes(1)));
        File file = new File(tempDir, "bill.txt");
        PrettyPrinter printer = new PrettyPrinter(file.getAbsolutePath());
        printer.dump(bill);

        String output = Files.readString(file.toPath());
        assertThat(output, containsString("Call from 111-111-1111 to 222-222-2222"));
        assertThat(output.split("\n"), hasItemInArray(containsString("Duration")));
    }
}