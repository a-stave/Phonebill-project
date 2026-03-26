package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.*;

/**
 * A <code>PrettyPrinter</code> writes a human-readable representation of a {@link PhoneBill} to a text output. Unlike the
 * output of a {@link TextDumper} this class formats calls into a layout meant for end users, with number of calls and
 * duration computed and printed as output.
 */
public class PrettyPrinter implements PhoneBillDumper<PhoneBill> {
  private final Writer writer;

  /**
   * Creates a <code>PrettyPrinter</code> that writes to the given {@link Writer}. This constructor is useful for network
   * streams.
   * @param writer The writer to which the formatted phone bill is written.
   */
  public PrettyPrinter(Writer writer) {
    this.writer = writer;
  }

  /**
   * Creates a <code>PrettyPrinter</code> that writes to a file or to standard out. If <code>fileName</code> is <code>-</code>
   * the output is written to <code>System.out</code>. Otherwise, the file is opened for writing.
   * @param fileName The name of the file to write, or <code>-</code> for stdout.
   * @throws IOException If the file cannot be opened or accessed.
   */
  // TODO Is this needed or should we just use Dave's above?
  public PrettyPrinter(String fileName) throws IOException {
    try {
      if (fileName.equals("-")) {
        this.writer = new OutputStreamWriter(System.out);
      } else {
        this.writer = new FileWriter(fileName);
      }
    } catch (Exception ex) {
      throw new IOException("Error accessing file: " + ex.getMessage());
    }
  }

  /**
   * Writes the given {@link PhoneBill} in a human-readable format. The output includes a header with the customer name and
   * call count, followed by a formatted section for each phone call.
   * @param phoneBill The phone bill to pretty-print.
   * @throws IOException If an error occurs while writing to the output.
   */
  @Override
  public void dump(PhoneBill phoneBill) throws IOException {
    try (PrintWriter pw = new PrintWriter(this.writer)) {
      pw.println("Phone bill for: " + phoneBill.getCustomer());
      pw.println("Number of calls: " + phoneBill.getPhoneCalls().size() + "\n");

      for (PhoneCall call : phoneBill.getPhoneCalls()) {
        pw.println("Call from " + call.getCaller() + " to " + call.getCallee());
        pw.println("  Began: " + call.getBeginTimeString());
        pw.println("  Ended: " + call.getEndTimeString());
        pw.println("  Duration: " + call.getDurationMinutes() + " minutes\n");
      }
      pw.flush();
    } catch (Exception ex) {
      throw new IOException("Error writing to file: " + ex.getMessage());
    }
  }
}