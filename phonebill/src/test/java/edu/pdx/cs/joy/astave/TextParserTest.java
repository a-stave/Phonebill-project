package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TextParserTest {
    private static final String CUSTOMER = "Nicholas Barebones' Name Broke My Tests";
    private static final String CALLER = "123-456-7890";
    private static final String CALLEE = "800-234-5678";
    private static final LocalDateTime BEGIN = PhoneCall.parseDateTime("1/1/2026 12:34 PM");
    private static final LocalDateTime END = PhoneCall.parseDateTime("1/1/2026 1:23 PM");

    /**
     * Create valid file data for quick setup.
     * @return a string representation of a file formatted for phone bill data.
     */
    private String validFileContents() {
        return CUSTOMER + "\n" + String.join("|", CALLER, CALLEE, BEGIN.toString(), END.toString());
    }

    @Test
    void parsesValidBillWithSingleCall() throws ParserException {
        StringReader sr = new StringReader(validFileContents());
        TextParser parser = new TextParser(sr);
        PhoneBill bill = parser.parse();

        assertThat(bill.getCustomer(), equalTo(CUSTOMER));
        assertThat(bill.getPhoneCalls(), hasSize(1));

        PhoneCall call = bill.getPhoneCalls().iterator().next();
        assertThat(call.getCaller(), equalTo(CALLER));
        assertThat(call.getCallee(), equalTo(CALLEE));
        assertThat(call.getBeginTime(), equalTo(BEGIN));
        assertThat(call.getEndTime(), equalTo(END));
    }

    @Test
    void parsesEmptyBillWithOnlyCustomer() throws ParserException {
        StringReader sr = new StringReader(CUSTOMER + "\n");
        TextParser parser = new TextParser(sr);
        PhoneBill bill = parser.parse();

        assertThat(bill.getCustomer(), equalTo(CUSTOMER));
        assertThat(bill.getPhoneCalls(), empty());
    }

    @Test
    void blankCustomerThrowsParserException() {
        StringReader sr = new StringReader("\n");
        TextParser parser = new TextParser(sr);
        assertThrows(ParserException.class, parser::parse);
    }

    @Test
    void malformedCallLineThrowsParserException() {
        StringReader sr = new StringReader(CUSTOMER + "\n" + "bad|data\n");
        TextParser parser = new TextParser(sr);
        assertThrows(ParserException.class, parser::parse);
    }

    @Test
    void blankCallLineThrowsParserException() {
        StringReader sr = new StringReader(CUSTOMER + "\n\n");
        TextParser parser = new TextParser(sr);
        assertThrows(ParserException.class, parser::parse);
    }

    @Test
    void textDumperAndParserAreCompatible() throws Exception {
        PhoneBill original = new PhoneBill(CUSTOMER);
        original.addPhoneCall(new PhoneCall(CALLER, CALLEE, BEGIN, END));

        StringWriter sw = new StringWriter();
        new TextDumper(sw).dump(original);

        StringReader sr = new StringReader(sw.toString());
        PhoneBill parsed = new TextParser(sr).parse();

        assertThat(parsed.getCustomer(), equalTo(original.getCustomer()));
        assertThat(parsed.getPhoneCalls(), hasSize(1));
        PhoneCall parsedCall = parsed.getPhoneCalls().iterator().next();
        assertThat(parsedCall.getCaller(), equalTo(CALLER));
        assertThat(parsedCall.getCallee(), equalTo(CALLEE));
    }
}