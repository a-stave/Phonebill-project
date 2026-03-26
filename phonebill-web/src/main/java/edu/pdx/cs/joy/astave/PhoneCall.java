package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneCall;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

/**
 * A <code>PhoneCall</code> represents a single call between a caller and a call recipient (callee). Each call records the
 * originating number, the receiving number, the date and time the call began, and the date and time it ended. DateTime values
 * should be entered in the following format: <code>M/d/yyyy h:mm a</code> and are displayed using a localized short DateTime
 * style.
 */
public class PhoneCall extends AbstractPhoneCall implements Comparable<PhoneCall> {
    private final String caller;
    private final String callee;
    private final LocalDateTime begin;
    private final LocalDateTime end;
    private static final DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("M/d/yyyy h:mm a");
    private static final DateTimeFormatter outputFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT);

    /**
     * Creates a new <code>PhoneCall</code> with the given caller, callee, and begin/end times. Phone numbers must match the
     * pattern <code>###-###-####</code>. The end time must not precede the beginning time.
     * @param caller The originating phone number.
     * @param callee The receiving phone number.
     * @param beginDateTime The date/time the call began.
     * @param endDateTime The date/time the call ended.
     * @throws IllegalArgumentException If any phone number is invalid or if the end time is earlier than the beginning time.
     */
    public PhoneCall(String caller, String callee, LocalDateTime beginDateTime, LocalDateTime endDateTime) throws IllegalArgumentException {
        this.caller = validatePhoneNumber(caller);
        this.callee = validatePhoneNumber(callee);
        this.begin = beginDateTime;
        this.end = endDateTime;

        if (end.isBefore(begin)) {
            throw new IllegalArgumentException("Invalid call time: end time precedes start time");
        }
    }

    /**
     * Parses a date/time string in the format <code>M/d/yyyy h:mm a</code> into a {@link LocalDateTime}. Leading and trailing
     * whitespace is ignored.
     * @param dateTime The string to parse.
     * @return The corresponding <code>LocalDateTime</code>.
     * @throws IllegalArgumentException If the string does not match the expected format.
     */
    public static LocalDateTime parseDateTime(String dateTime) throws IllegalArgumentException {
        try {
            return LocalDateTime.parse(dateTime.trim(), inputFormatter);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid date/time format: \"" + dateTime + "\"");
        }
    }

    /**
     * The opposite of <code>parseDateTime()</code> which converts a {@link LocalDateTime} into a String format
     * <code>M/d/yyyy h:mm a</code>.
     * @param dt The DateTime to format.
     * @return The corresponding <code>String</code>.
     */
    public static String formatDateTime(LocalDateTime dt) {
            return dt.format(inputFormatter);
    }

    /**
     * Validates that a phone number is non-blank and matches the pattern <code>###-###-####</code>.
     * @param phoneNumber The phone number to validate.
     * @return The validated phone number.
     * @throws IllegalArgumentException If the phone number is blank or malformed.
     */
    public static String validatePhoneNumber(String phoneNumber) throws IllegalArgumentException {
        if (null == phoneNumber || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Invalid phone number: value is blank");
        }
        if (!phoneNumber.matches("\\d{3}-\\d{3}-\\d{4}")) {
            throw new IllegalArgumentException("Invalid phone number: value must be ###-###-####, is " + phoneNumber);
        }
        return phoneNumber;
    }

    /**
     * A getter which retrieves this call's caller.
     * @return The originating phone number.
     */
    @Override
    public String getCaller() {
        return this.caller;
    }

    /**
     * A getter which retrieves this call's callee.
     * @return The destination phone number.
     */
    @Override
    public String getCallee() {
        return this.callee;
    }

    /**
     * A getter which retrieves this call's begin time.
     * @return An ISO-8601 timestamp denoting when the call began.
     */
    @Override
    public LocalDateTime getBeginTime() {
        return this.begin;
    }

    /**
     * A getter which retrieves this call's end time.
     * @return An ISO-8601 timestamp denoting when the call ended.
     */
    @Override
    public LocalDateTime getEndTime() {
        return this.end;
    }

    /**
     * A getter which retrieves this call's begin time in <code>Locale.format.SHORT</code> format.
     * @return A human-readable timestamp denoting when the call began.
     */
    @Override
    public String getBeginTimeString() {
        return this.begin.format(outputFormatter);
    }

    /**
     * A getter which retrieves this call's end time in <code>Locale.format.SHORT</code> format.
     * @return A human-readable timestamp denoting when the call ended.
     */
    @Override
    public String getEndTimeString() {
        return this.end.format(outputFormatter);
    }

    /**
     * Returns the duration of the call in whole minutes. Partial minutes are truncated.
     * @return The number of minutes between the beginning and end time.
     */
    public long getDurationMinutes() {
        return ChronoUnit.MINUTES.between(begin, end);
    }

    /**
     * Compares this call to another call. Calls are ordered first by their beginning time, next by the caller's phone number.
     * @param other the object to be compared.
     * @return A negative value, zero, or a positive value depending on ordering.
     */
    @Override
    public int compareTo(PhoneCall other) {
        int cmp = this.begin.compareTo(other.begin);
        if (0 != cmp)
            return cmp;
        return this.caller.compareTo(other.caller);
    }
}