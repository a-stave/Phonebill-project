package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneCall;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

public class PhoneCall extends AbstractPhoneCall implements Comparable<PhoneCall> {
    private final String caller;
    private final String callee;
    private final LocalDateTime begin;
    private final LocalDateTime end;
    private static final DateTimeFormatter inputFormatter =
            DateTimeFormatter.ofPattern("M/d/yyyy h:mm a");
    private static final DateTimeFormatter outputFormatter =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT);

    public PhoneCall(String caller, String callee, LocalDateTime beginDateTime, LocalDateTime endDateTime) {
        this.caller = validatePhoneNumber(caller);
        this.callee = validatePhoneNumber(callee);
        this.begin = beginDateTime;
        this.end = endDateTime;

        if (end.isBefore(begin)) {
            throw new IllegalArgumentException("Invalid call time: end time precedes start time");
        }
    }

    public static LocalDateTime parseDateTime(String dateTime) {
        try {
            return LocalDateTime.parse(dateTime, inputFormatter);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid call time: " + ex.getMessage());
        }
    }

    public static String validatePhoneNumber(String phoneNumber) throws IllegalArgumentException {
        if (null == phoneNumber || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Invalid phone number: value is blank");
        }
        if (!phoneNumber.matches("\\d{3}-\\d{3}-\\d{4}")) {
            throw new IllegalArgumentException("Invalid phone number: value must be ###-###-####, is " + phoneNumber);
        }
        return phoneNumber;
    }

    @Override
    public String getCaller() {
        return this.caller;
    }

    @Override
    public String getCallee() {
        return this.callee;
    }

    @Override
    public LocalDateTime getBeginTime() {
        return this.begin;
    }

    @Override
    public LocalDateTime getEndTime() {
        return this.end;
    }

    @Override
    public String getBeginTimeString() {
        return this.begin.format(outputFormatter);
    }

    @Override
    public String getEndTimeString() {
        return this.end.format(outputFormatter);
    }

    public long getDurationMinutes() {
        return ChronoUnit.MINUTES.between(begin, end);
    }

    @Override
    public int compareTo(PhoneCall other) {
        int cmp = this.begin.compareTo(other.begin);
        if (0 != cmp)
            return cmp;
        return this.caller.compareTo(other.caller);
    }
}