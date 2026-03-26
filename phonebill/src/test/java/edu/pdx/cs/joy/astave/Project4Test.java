package edu.pdx.cs.joy.astave;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A unit test for code in the <code>Project2</code> class.  This is different
 * from <code>Project2IT</code> which is an integration test (and can capture data
 * written to {@link System#out} and the like.)
 */
class Project4Test {

  /**
   * Tests whether README option can be accessed as a resource.
   * @throws IOException if Stream encounters an error while accessing README resource
   */
  @Test
  void readmeCanBeReadAsResource() throws IOException {
    try (
      InputStream readme = Project4.class.getResourceAsStream("README.txt")
    ) {
      assertThat(readme, not(nullValue()));
      BufferedReader reader = new BufferedReader(new InputStreamReader(readme));
      String line = reader.readLine();
      assertThat(line, containsString("Project 4"));
    }
  }

  /**
   * Added for PhoneBill test coverage, tries to add null call to existing Phone bill.
   */
  @Test
  void addingNullCallToBillTriggersException() {
    PhoneCall call = null;
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new PhoneBill("Customer").addPhoneCall(call));
    assertThat(ex.getMessage(), containsString("value is blank"));
  }

  /**
   * Another addition to test blank customer phone bill.
   */
  @Test
  void creatingBillFromBlankCustomerTriggersException() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new PhoneBill("    "));
    assertThat(ex.getMessage(), containsString("value is blank"));
  }

  /**
   * For test coverage sake we'll invoke this function. Need to refactor this soon.
   */
  @Test
  void isValidDateAndTimeAlwaysReturnsTrue() {
    assertThat(Project4.isValidDateAndTime("anything"), equalTo(true));
    assertThat(Project4.isValidDateAndTime("01/01/2025 12:00 AM"), equalTo(true));
    assertThat(Project4.isValidDateAndTime(""), equalTo(true));
  }
}