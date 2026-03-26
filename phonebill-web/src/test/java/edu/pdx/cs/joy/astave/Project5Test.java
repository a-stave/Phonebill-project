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
class Project5Test {

  /**
   * Tests whether README option can be accessed as a resource.
   * @throws IOException if Stream encounters an error while accessing README resource
   */
  @Test
  void readmeCanBeReadAsResource() throws IOException {
    try (
      InputStream readme = Project5.class.getResourceAsStream("README.txt")
    ) {
      assertThat(readme, not(nullValue()));
      BufferedReader reader = new BufferedReader(new InputStreamReader(readme));
      String line = reader.readLine();
      assertThat(line, containsString("Project 5"));
    }
  }

  /**
   * Added for PhoneBill test coverage, tries to add null call to existing Phone bill.
   */
  @Test
  void addingNullCallToBillTriggersException() {
    PhoneCall call = null;
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new PhoneBill("Customer").addPhoneCall(call));
    assertThat(ex.getMessage(), containsString("call is null"));
  }

  /**
   * Another addition to test blank customer phone bill.
   */
  @Test
  void creatingBillFromBlankCustomerTriggersException() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new PhoneBill("    "));
    assertThat(ex.getMessage(), containsString("name is blank"));
  }
}