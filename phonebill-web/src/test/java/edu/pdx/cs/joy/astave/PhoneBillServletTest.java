package edu.pdx.cs.joy.astave;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

class PhoneBillServletTest {

    @Test
    void getRequiresCustomerParameter() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        PrintWriter pw = mock(PrintWriter.class);

        when(resp.getWriter()).thenReturn(pw);

        servlet.doGet(req, resp);

        verify(resp).sendError(eq(HttpServletResponse.SC_PRECONDITION_FAILED),
                contains("customer"));
        verify(pw, never()).println(anyString());
    }

    @Test
    void getReturns404ForUnknownCustomer() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        PrintWriter pw = mock(PrintWriter.class);

        when(req.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Unknown");
        when(resp.getWriter()).thenReturn(pw);

        servlet.doGet(req, resp);

        verify(resp).sendError(eq(HttpServletResponse.SC_NOT_FOUND),
                contains("No phone bill found"));
    }

    @Test
    void getReturnsFullBillForExistingCustomer() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        // First add a call
        HttpServletRequest postReq = mock(HttpServletRequest.class);
        HttpServletResponse postResp = mock(HttpServletResponse.class);
        when(postResp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        when(postReq.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Alice");
        when(postReq.getParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)).thenReturn("123-456-7890");
        when(postReq.getParameter(PhoneBillServlet.CALLEE_NUMBER_PARAMETER)).thenReturn("222-333-4444");
        when(postReq.getParameter(PhoneBillServlet.BEGIN_PARAMETER)).thenReturn("3/1/2026 12:00 AM");
        when(postReq.getParameter(PhoneBillServlet.END_PARAMETER)).thenReturn("3/1/2026 12:05 AM");

        servlet.doPost(postReq, postResp);

        // GET bill to confirm storage
        HttpServletRequest getReq = mock(HttpServletRequest.class);
        HttpServletResponse getResp = mock(HttpServletResponse.class);
        StringWriter sw = new StringWriter();
        when(getResp.getWriter()).thenReturn(new PrintWriter(sw));

        when(getReq.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Alice");

        servlet.doGet(getReq, getResp);

        assertThat(sw.toString(), containsString("Alice"));
        assertThat(sw.toString(), containsString("123-456-7890"));
        assertThat(sw.toString(), containsString("222-333-4444"));
    }

    @Test
    void postRequiresAllParameters() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(resp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        servlet.doPost(req, resp);

        verify(resp).sendError(eq(HttpServletResponse.SC_PRECONDITION_FAILED),
                contains("customer"));
    }

    @Test
    void postRejectsInvalidPhoneNumber() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(resp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        when(req.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Bob");
        when(req.getParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)).thenReturn("BAD");
        when(req.getParameter(PhoneBillServlet.CALLEE_NUMBER_PARAMETER)).thenReturn("222-333-4444");
        when(req.getParameter(PhoneBillServlet.BEGIN_PARAMETER)).thenReturn("3/1/2026 12:00 AM");
        when(req.getParameter(PhoneBillServlet.END_PARAMETER)).thenReturn("3/1/2026 12:05 AM");

        servlet.doPost(req, resp);

        verify(resp).sendError(eq(HttpServletResponse.SC_BAD_REQUEST),
                contains("Invalid phone number"));
    }

    @Test
    void postRejectsEndBeforeBegin() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(resp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        when(req.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Bob");
        when(req.getParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)).thenReturn("123-456-7890");
        when(req.getParameter(PhoneBillServlet.CALLEE_NUMBER_PARAMETER)).thenReturn("222-333-4444");
        when(req.getParameter(PhoneBillServlet.BEGIN_PARAMETER)).thenReturn("3/1/2026 12:05 AM");
        when(req.getParameter(PhoneBillServlet.END_PARAMETER)).thenReturn("3/1/2026 12:00 AM");

        servlet.doPost(req, resp);

        verify(resp).sendError(eq(HttpServletResponse.SC_BAD_REQUEST),
                contains("end time precedes"));
    }

    @Test
    void postCreatesCallAndStoresIt() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        StringWriter sw = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(sw));

        when(req.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Carol");
        when(req.getParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)).thenReturn("123-456-7890");
        when(req.getParameter(PhoneBillServlet.CALLEE_NUMBER_PARAMETER)).thenReturn("222-333-4444");
        when(req.getParameter(PhoneBillServlet.BEGIN_PARAMETER)).thenReturn("3/1/2026 12:00 AM");
        when(req.getParameter(PhoneBillServlet.END_PARAMETER)).thenReturn("3/1/2026 12:05 AM");

        servlet.doPost(req, resp);

        assertThat(sw.toString(), containsString("Call added"));

        // GET to confirm storage
        HttpServletRequest getReq = mock(HttpServletRequest.class);
        HttpServletResponse getResp = mock(HttpServletResponse.class);
        StringWriter out = new StringWriter();
        when(getResp.getWriter()).thenReturn(new PrintWriter(out));
        when(getReq.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Carol");

        servlet.doGet(getReq, getResp);

        assertThat(out.toString(), containsString("123-456-7890"));
    }

    @Test
    void deleteClearsAllBills() throws IOException {
        PhoneBillServlet servlet = new PhoneBillServlet();

        // Add a bill
        HttpServletRequest postReq = mock(HttpServletRequest.class);
        HttpServletResponse postResp = mock(HttpServletResponse.class);
        when(postResp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        when(postReq.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Dave");
        when(postReq.getParameter(PhoneBillServlet.CALLER_NUMBER_PARAMETER)).thenReturn("123-456-7890");
        when(postReq.getParameter(PhoneBillServlet.CALLEE_NUMBER_PARAMETER)).thenReturn("222-333-4444");
        when(postReq.getParameter(PhoneBillServlet.BEGIN_PARAMETER)).thenReturn("3/1/2026 12:00 AM");
        when(postReq.getParameter(PhoneBillServlet.END_PARAMETER)).thenReturn("3/1/2026 12:05 AM");

        servlet.doPost(postReq, postResp);

        // Delete all
        HttpServletRequest delReq = mock(HttpServletRequest.class);
        HttpServletResponse delResp = mock(HttpServletResponse.class);
        when(delResp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        servlet.doDelete(delReq, delResp);

        // GET should return 404
        HttpServletRequest getReq = mock(HttpServletRequest.class);
        HttpServletResponse getResp = mock(HttpServletResponse.class);
        when(getReq.getParameter(PhoneBillServlet.CUSTOMER_PARAMETER)).thenReturn("Dave");
        when(getResp.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        servlet.doGet(getReq, getResp);

        verify(getResp).sendError(eq(HttpServletResponse.SC_NOT_FOUND), anyString());
    }
}