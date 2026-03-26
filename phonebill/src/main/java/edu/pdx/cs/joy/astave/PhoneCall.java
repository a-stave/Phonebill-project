package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneCall;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single phone call made by a caller to a callee from a certain time to a subsequent time.
 */
public class PhoneCall extends AbstractPhoneCall implements Comparable<PhoneCall> {
  private final String caller;
  private final String callee;
  private final LocalDateTime begin;
  private final LocalDateTime end;
  private static final DateTimeFormatter inputFormatter =
          DateTimeFormatter.ofPattern("M/d/yyyy h:mm a");
  private static final DateTimeFormatter outputFormatter =
          DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT);

  /**
   * Creates a phone call with a caller, callee, and the times the call began and ended.
   * @param caller the phone number which made the call.
   * @param callee the phone number which received the call.
   * @param beginDateTime the time the call began.
   * @param endDateTime the time the call ended.
   * @throws IllegalArgumentException if phone numbers are blank or malformed or call ended before it began.
   */
  public PhoneCall(String caller, String callee, LocalDateTime beginDateTime, LocalDateTime endDateTime) {
    this.caller = validatePhoneNumber(caller);
    this.callee = validatePhoneNumber(callee);
    this.begin = beginDateTime;
    this.end = endDateTime;

    if (end.isBefore(begin)) {
      throw new IllegalArgumentException("Invalid call time: end time precedes start time");
    }
  }

  /**
   * Validates that a string date can be parsed as a <code>LocalDateTime</code> in format <code>M/d/yyyy h:mm a</code>.
   * @param dateTime a string date.
   * @return a parsed dateTime.
   * @throws IllegalArgumentException if argument cannot be parsed.
   */
  public static LocalDateTime parseDateTime(String dateTime) {
    try {
      return LocalDateTime.parse(dateTime, inputFormatter);
    } catch (Exception ex) {
      throw new IllegalArgumentException("Invalid call time: " + ex.getMessage());
    }
  }

  /**
   * Validates that a phone number is not empty and adheres to the format <code>###-###-####</code>.
   * @param phoneNumber a string phone number.
   * @return the phone number given as a parameter for quick assignment.
   * @throws IllegalArgumentException if the phone number is blank or malformed.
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
   * Get the number of this call's initiator or caller.
   * @return a string phone number.
   */
  @Override
  public String getCaller() {
    return this.caller;
  }

  /**
   * Get the number of this call's recipient or callee.
   * @return a string phone number.
   */
  @Override
  public String getCallee() {
    return this.callee;
  }

  /**
   * Get the time this call began, in <code>LocalDateTime</code> format.
   * @return an encoded dateTime object.
   */
  @Override
  public LocalDateTime getBeginTime() {
    return this.begin;
  }

  /**
   * Get the time this call ended, in <code>LocalDateTime</code> format.
   * @return an encoded dateTime object.
   */
  @Override
  public LocalDateTime getEndTime() {
    return this.end;
  }

  /**
   * Get the time this call began, in short format.
   * @return a string timestamp.
   */
  @Override
  public String getBeginTimeString() {
    return this.begin.format(outputFormatter);
  }

  /**
   * Get the time this call ended, in short format.
   * @return a string timestamp.
   */
  @Override
  public String getEndTimeString() {
    return this.end.format(outputFormatter);
  }

  /**
   * Get the duration in minutes of this call.
   * @return the number of minutes between the <code>begin</code> and <code>end</code> time of this call.
   */
  public long getDurationMinutes() {
    return ChronoUnit.MINUTES.between(begin, end);
  }

  /**
   * Sorts <code>PhoneCall</code> objects by start time and by caller number.
   * @param other the object to be compared.
   * @return an integer indicating whether <code>other</code> is sorted before or after this call, or are equal.
   */
  @Override
  public int compareTo(PhoneCall other) {
    int cmp = this.begin.compareTo(other.begin);
    if (0 != cmp)
      return cmp;
    return this.caller.compareTo(other.caller);
  }
}