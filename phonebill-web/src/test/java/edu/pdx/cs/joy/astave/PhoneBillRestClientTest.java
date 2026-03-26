package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.web.HttpRequestHelper;
import edu.pdx.cs.joy.web.HttpRequestHelper.Response;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class PhoneBillRestClientTest {

  @Test
  void getPhoneBillPerformsHttpGetWithCustomerNameParameter() throws IOException {
    String customer = "Alice";

    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.get(eq(Map.of(PhoneBillServlet.CUSTOMER_PARAMETER, customer))))
            .thenReturn(phoneBillAsText(new PhoneBill(customer)));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    PhoneBill bill = client.getPhoneBill(customer);

    assertThat(bill, notNullValue());
    assertThat(bill.getCustomer(), equalTo(customer));
  }

  @Test
  void getPhoneBillThrowsRestExceptionWhenServerReturnsError() throws IOException {
    String customer = "Bob";

    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.get(anyMap()))
            .thenThrow(new HttpRequestHelper.RestException(404, "Not found"));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    try {
      client.getPhoneBill(customer);
    } catch (HttpRequestHelper.RestException ex) {
      assertThat(ex.getHttpStatusCode(), equalTo(404));
      assertThat(ex.getMessage(), containsString("Not found"));
      return;
    }

    throw new AssertionError("Expected RestException was not thrown");
  }

  @Test
  void searchPerformsHttpGetWithAllParameters() throws IOException {
    String customer = "Dave";
    String begin = "3/1/2026 12:00 AM";
    String end = "3/31/2026 11:59 PM";

    PhoneBill bill = new PhoneBill(customer);
    bill.addPhoneCall(new PhoneCall(
            "123-456-7890",
            "111-222-3333",
            LocalDateTime.of(2026, 3, 10, 12, 0),
            LocalDateTime.of(2026, 3, 10, 12, 5)));

    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.get(eq(Map.of(
            PhoneBillServlet.CUSTOMER_PARAMETER, customer,
            PhoneBillServlet.BEGIN_PARAMETER, begin,
            PhoneBillServlet.END_PARAMETER, end
    )))).thenReturn(phoneBillAsText(bill));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    PhoneBill result = client.search(customer, begin, end);

    assertThat(result.getCustomer(), equalTo(customer));
    assertThat(result.getPhoneCalls().size(), equalTo(1));
  }

  @Test
  void searchThrowsRestExceptionWhenServerReturnsError() throws IOException {
    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.get(anyMap()))
            .thenThrow(new HttpRequestHelper.RestException(412, "Missing begin/end"));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    try {
      client.search("Eve", "x", "y");
    } catch (HttpRequestHelper.RestException ex) {
      assertThat(ex.getHttpStatusCode(), equalTo(412));
      return;
    }

    throw new AssertionError("Expected RestException was not thrown");
  }

  @Test
  void addPhoneCallPostsAllParameters() throws IOException {
    String customer = "Frank";

    PhoneCall call = new PhoneCall(
            "123-456-7890",
            "222-333-4444",
            LocalDateTime.of(2026, 3, 1, 12, 0),
            LocalDateTime.of(2026, 3, 1, 12, 30));

    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.post(anyMap()))
            .thenReturn(new Response("Created"));  // success

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    client.addPhoneCall(customer, call);

    verify(http).post(eq(Map.of(
            PhoneBillServlet.CUSTOMER_PARAMETER, customer,
            PhoneBillServlet.CALLER_NUMBER_PARAMETER, call.getCaller(),
            PhoneBillServlet.CALLEE_NUMBER_PARAMETER, call.getCallee(),
            PhoneBillServlet.BEGIN_PARAMETER, PhoneCall.formatDateTime(call.getBeginTime()),
            PhoneBillServlet.END_PARAMETER, PhoneCall.formatDateTime(call.getEndTime())
    )));
  }

  @Test
  void addPhoneCallThrowsRestExceptionOnNon200Or201() throws IOException {
    String customer = "Grace";

    PhoneCall call = new PhoneCall(
            "123-456-7890",
            "222-333-4444",
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(1));

    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.post(anyMap()))
            .thenThrow(new HttpRequestHelper.RestException(500, "Server error"));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    try {
      client.addPhoneCall(customer, call);
    } catch (HttpRequestHelper.RestException ex) {
      assertThat(ex.getHttpStatusCode(), equalTo(500));
      return;
    }

    throw new AssertionError("Expected RestException was not thrown");
  }

  @Test
  void removeAllPhoneBillsIssuesHttpDelete() throws IOException {
    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.delete(anyMap()))
            .thenReturn(new Response("OK"));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    client.removeAllPhoneBills();

    verify(http).delete(eq(Map.of()));
  }

  @Test
  void removeAllPhoneBillsThrowsRestExceptionOnError() throws IOException {
    HttpRequestHelper http = mock(HttpRequestHelper.class);
    when(http.delete(anyMap()))
            .thenThrow(new HttpRequestHelper.RestException(403, "Forbidden"));

    PhoneBillRestClient client = new PhoneBillRestClient(http);

    try {
      client.removeAllPhoneBills();
    } catch (HttpRequestHelper.RestException ex) {
      assertThat(ex.getHttpStatusCode(), equalTo(403));
      return;
    }

    throw new AssertionError("Expected RestException was not thrown");
  }

  private Response phoneBillAsText(PhoneBill bill) throws IOException {
    StringWriter sw = new StringWriter();
    new TextDumper(sw).dump(bill);
    return new Response(sw.toString());
  }
}