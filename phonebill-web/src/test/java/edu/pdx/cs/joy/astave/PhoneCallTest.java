package edu.pdx.cs.joy.astave;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the {@link PhoneCall} class.
 * You'll need to update these unit tests as you build out your program.
 */
public class PhoneCallTest {
    // Nothing like rewriting 50 unit tests to drive home the need to centralize things!
    private static final String VALID_CALLER = "123-456-7890";
    private static final String VALID_CALLEE = "800-234-5678";
    private static final LocalDateTime VALID_BEGIN = PhoneCall.parseDateTime("1/1/2026 12:34 PM");
    private static final LocalDateTime VALID_END = PhoneCall.parseDateTime("1/1/2026 1:23 PM");

    /**
     * Create a valid call for quick setup.
     * @return a phone call.
     */
    private PhoneCall createValidCall() {
        return new PhoneCall(VALID_CALLER, VALID_CALLEE, VALID_BEGIN, VALID_END);
    }

    // Valid construction
    @Test
    void validPhoneCallIsCreated() {
        PhoneCall call = createValidCall();
        assertThat(call.getCaller(), equalTo(VALID_CALLER));
        assertThat(call.getCallee(), equalTo(VALID_CALLEE));
        // Would assert time break because of the \u202F space?
    }

    // Invalid construction
    //     invalid phone numbers
    @ParameterizedTest
    @ValueSource(strings = {"", "            ", "123", "123-456-789", "1234567890", "###-###-####"})
    void invalidCallerPhoneNumberThrowsException(String badNumber) {
        assertThrows(IllegalArgumentException.class,
                () -> new PhoneCall(badNumber, VALID_CALLEE, VALID_BEGIN, VALID_END));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "            ", "123", "123-456-789", "1234567890", "###-###-####"})
    void invalidCalleePhoneNumberThrowsException(String badNumber) {
        assertThrows(IllegalArgumentException.class,
                () -> new PhoneCall(VALID_CALLER, badNumber, VALID_BEGIN, VALID_END));
    }

    //     invalid dates (How can we pass an invalid dateTime into constructor?)
    @Disabled
    @ParameterizedTest
    @ValueSource(strings = {"", "not/a/date", "2026-01-01 11:23", "1/1/2026 24:00 AM"})
    void invalidDateTimeThrowsException(String badDate) {
        assertThrows(IllegalArgumentException.class,
                () -> new PhoneCall(VALID_CALLER, VALID_CALLEE, PhoneCall.parseDateTime(badDate), VALID_END));
    }

    // Invalid date parsing
    @ParameterizedTest
    @ValueSource(strings = {"", "not/a/date", "2026-01-01 11:23", "1/1/2026 24:00 AM"})
    void invalidDateTimeStringThrowsException(String badDate) {
        assertThrows(IllegalArgumentException.class,
                () -> PhoneCall.parseDateTime(badDate));
    }

    // Invalid date ends before it begins
    @Test
    void endBeforeBeginThrowsException() {
        LocalDateTime earlier = VALID_BEGIN.minusHours(1);
        assertThrows(IllegalArgumentException.class,
                () -> new PhoneCall(VALID_CALLER, VALID_CALLEE, VALID_BEGIN, earlier));
    }

    // Check formatting
    @Test
    void beginAndEndTimeStringsAreFormatted() {
        PhoneCall call = createValidCall();
        assertThat(call.getBeginTimeString(), containsString("1/1/26"));
        assertThat(call.getEndTimeString(), containsString("1/1/26"));
    }

    // Comparison
    @Test
    void compareToOrdersByBeginTimeThenCallerNum() {
        PhoneCall call1 = new PhoneCall("111-111-1111", VALID_CALLEE, VALID_BEGIN, VALID_END);
        PhoneCall call2 = new PhoneCall("222-222-2222", VALID_CALLEE, VALID_BEGIN.plusMinutes(1), VALID_END);

        assertThat(call1.compareTo(call2), lessThan(0));
        assertThat(call2.compareTo(call1), greaterThan(0));

        // Same begin time falls back to caller
        PhoneCall call3 = new PhoneCall("333-333-3333", VALID_CALLEE, VALID_BEGIN, VALID_END);
        assertThat(call1.compareTo(call3), lessThan(0));
    }
}