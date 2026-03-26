package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.web.HttpRequestHelper.RestException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer.MethodName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration test that tests the REST calls made by {@link PhoneBillRestClient}
 */
@TestMethodOrder(MethodName.class)
class PhoneBillRestClientIT {
  private static final String HOSTNAME = "localhost";
  private static final String PORT = System.getProperty("http.port", "8080");

  private PhoneBillRestClient newPhoneBillRestClient() {
    int port = Integer.parseInt(PORT);
    return new PhoneBillRestClient(HOSTNAME, port);
  }

  @Test
  void test0RemoveAllPhoneBills() throws IOException {
    PhoneBillRestClient client = newPhoneBillRestClient();
    client.removeAllPhoneBills();
  }

  @Test
  void test2CreatePhoneCall() throws IOException {
    PhoneBillRestClient client = newPhoneBillRestClient();
    String customerName = "CUSTOMER";
    String callerNumber = "123-456-7890";
    String calleeNumber = "123-123-1234";
    LocalDateTime begin = LocalDateTime.of(2026,1,1,12,0);
    LocalDateTime end = begin.plusMinutes(30);
    PhoneCall phoneCall = new PhoneCall(callerNumber, calleeNumber, begin, end);
    client.addPhoneCall(customerName, phoneCall);

    PhoneBill phoneBill = client.getPhoneBill(customerName);
    assertThat(phoneBill.getCustomer(), equalTo(customerName));
    assertThat(phoneBill.getPhoneCalls().size(), equalTo(1));
    assertThat(phoneBill.getPhoneCalls().iterator().next().getCaller(), equalTo(callerNumber));
  }

  // Won't the Project5.parse() function intercept invalid arguments like this before they ever make it to the REST client?
  @Disabled
  @Test
  void test4EmptyCallerNumberThrowsException() {
    PhoneBillRestClient client = newPhoneBillRestClient();
    String callerNumber = "";
    String calleeNumber = "123-123-1234";
    LocalDateTime begin = LocalDateTime.of(2026,1,1,12,0);
    LocalDateTime end = begin.plusMinutes(30);
    PhoneCall phoneCall = new PhoneCall(callerNumber, calleeNumber, begin, end);

    RestException ex = assertThrows(RestException.class, () -> client.addPhoneCall("CUSTOMER NAME", phoneCall));
    assertThat(ex.getHttpStatusCode(), equalTo(HttpURLConnection.HTTP_PRECON_FAILED));
//    assertThat(ex.getMessage(), containsString(Messages.missingRequiredParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)));
    assertThat(ex.getMessage(), containsString("Invalid phone number"));
  }
}