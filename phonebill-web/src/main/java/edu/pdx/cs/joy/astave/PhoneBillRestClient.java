package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.web.HttpRequestHelper;
import edu.pdx.cs.joy.web.HttpRequestHelper.Response;

import java.io.IOException;
import java.io.StringReader;
import java.util.Map;

import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_CREATED;

/**
 * A REST client for communicating with the Phone Bill web service. Operations include
 * adding a call to a single bill, selecting a complete or partial phone bill filtered
 * for when calls began, or deleting all bills.
 */
public class PhoneBillRestClient {
  private static final String WEB_APP = "phonebill";
  private static final String SERVLET = "calls";
  private final HttpRequestHelper http;

  /**
   * Testing-only mock constructor
   * @param http a Mockito request helper
   */
  PhoneBillRestClient(HttpRequestHelper http) {
    this.http = http;
  }

  /**
   * Creates a new REST client configured to communicate with the Phone Bill servlet running on
   * the specified host and port.
   * @param hostName The domain which the client sends requests to.
   * @param port The port which the client sends requests to.
   */
  public PhoneBillRestClient(String hostName, int port) {
    this.http = new HttpRequestHelper(
            String.format("http://%s:%d/%s/%s", hostName, port, WEB_APP, SERVLET)
    );
  }

  /**
   * Retrieves the complete {@link PhoneBill} for a specified customer. The response is
   * formatted using {@link TextDumper} and parsed using {@link TextParser} into a <code>PhoneBill</code>
   * instance.
   * @param customer The name of the customer whose bill is requested.
   * @return The populated <code>PhoneBill</code> for that customer.
   * @throws IOException If the server returns an error or the response cannot be parsed.
   */
  public PhoneBill getPhoneBill(String customer) throws IOException {
    Response response = http.get(Map.of(PhoneBillServlet.CUSTOMER_PARAMETER, customer));

    throwIfNotOkay(response);

    String content = response.getContent();
    TextParser parser = new TextParser(new StringReader(content));
    try {
      return parser.parse();
    } catch (Exception ex) {
      throw new IOException("Unable to parse phone bill from server: " + ex.getMessage());
    }
  }

  /**
   * Retrieves only those {@link PhoneCall} entries belonging to a specified customer which began
   * during the inclusive range defined by <code>begin</code> and <code>end</code>. Both parameters
   * must be supplied in the format expected by the server. The server responds with a {@link PhoneBill}
   * containing only matching calls and assigned to the given customer.
   * @param customer The customer whose calls are being searched.
   * @param begin The beginning of the search interval, in the format <code>M/d/yyyy h:mm a</code>.
   * @param end The end of the search interval, in the same format as <code>begin</code>.
   * @return A <code>PhoneBill</code> containing only matching calls under the given customer's name.
   * @throws IOException If the server returns an error or the response cannot be parsed.
   */
  public PhoneBill search(String customer, String begin, String end) throws IOException {
    Response response = http.get(Map.of(
            PhoneBillServlet.CUSTOMER_PARAMETER, customer,
            PhoneBillServlet.BEGIN_PARAMETER, begin,
            PhoneBillServlet.END_PARAMETER, end
    ));

    throwIfNotOkay(response);

    String content = response.getContent();
    TextParser parser = new TextParser(new StringReader(content));
    try {
      return parser.parse();
    } catch (Exception ex) {
      throw new IOException("Unable to parse search results: " + ex.getMessage());
    }
  }

  /**
   * Adds a new {@link PhoneCall} to the specified customer's phone bill. If the customer does not
   * already have a bill on the server one is created automatically. All DateTime values are sent using
   * the format <code>M/d/yyyy h:mm a</code> to ensure compatibility with the command line parser. On success
   * the server returns a <code>201 Created</code> or <code>200 OK</code>.
   * @param customer  The customer to whom the call belongs.
   * @param call The phone call to add.
   * @throws IOException If the server rejects the request or returns an unexpected status.
   */
  public void addPhoneCall(String customer, PhoneCall call) throws IOException {
    Response response = http.post(Map.of(
            PhoneBillServlet.CUSTOMER_PARAMETER, customer,
            PhoneBillServlet.CALLER_NUMBER_PARAMETER, call.getCaller(),
            PhoneBillServlet.CALLEE_NUMBER_PARAMETER, call.getCallee(),
            PhoneBillServlet.BEGIN_PARAMETER, PhoneCall.formatDateTime(call.getBeginTime()),
            PhoneBillServlet.END_PARAMETER, PhoneCall.formatDateTime(call.getEndTime())
    ));

    if (response.getHttpStatusCode() != HTTP_CREATED &&
            response.getHttpStatusCode() != HTTP_OK) {
      throw new HttpRequestHelper.RestException(response.getHttpStatusCode(), response.getContent());
    }
  }

  /**
   * Removes all stored phone bills from the server. This operation is intended primarily for integration tests.
   * @throws IOException If the server returns an error.
   */
  public void removeAllPhoneBills() throws IOException {
    Response response = http.delete(Map.of());
    throwIfNotOkay(response);
  }

  /**
   * Throws a {@link HttpRequestHelper.RestException} if the server's response status is anything other than <code>200 OK</code>.
   * The exception includes both the status code and the server's response.
   * @param response The HTTP response returned by the server.
   */
  private void throwIfNotOkay(Response response) {
    int code = response.getHttpStatusCode();
    if (code != HTTP_OK) {
      throw new HttpRequestHelper.RestException(code, response.getContent());
    }
  }
}