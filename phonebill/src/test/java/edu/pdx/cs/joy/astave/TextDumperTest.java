package edu.pdx.cs.joy.astave;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TextDumperTest {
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

    // Valid new bill
    @Test
    void dumpWritesCustomerNameAndCall() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);
        bill.addPhoneCall(createCall());

        StringWriter sw = new StringWriter();
        TextDumper dumper = new TextDumper(sw);
        dumper.dump(bill);

        String output = sw.toString();
        assertThat(output, containsString(CUSTOMER));
        assertThat(output, containsString(CALLER + "|" + CALLEE));
        assertThat(output, containsString(BEGIN.toString()));
        assertThat(output, containsString(END.toString()));
    }

    // Valid empty bill?
    @Test
    void dumpWritesOnlyCustomerNameForEmptyBill() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);

        StringWriter sw = new StringWriter();
        TextDumper dumper = new TextDumper(sw);
        dumper.dump(bill);

        String output = sw.toString().trim();
        assertThat(output, equalTo(CUSTOMER));
    }

    // Second line etc.
    @Test
    void dumpWritesMultipleCalls() throws IOException {
        PhoneBill bill = new PhoneBill(CUSTOMER);
        bill.addPhoneCall(createCall());
        bill.addPhoneCall(new PhoneCall("111-111-1111", "222-222-2222",
                BEGIN.plusMinutes(1), END.plusMinutes(1)));

        StringWriter sw = new StringWriter();
        TextDumper dumper = new TextDumper(sw);
        dumper.dump(bill);

        String output = sw.toString();
        assertThat(output, containsString("111-111-1111|222-222-2222"));
    }
}