package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;

/**
 * A printer which outputs standard phone bills to a file output.
 */
public class TextDumper implements PhoneBillDumper<PhoneBill> {
  private final Writer writer;

  /**
   * Creates a derived <code>PhoneBillDumper</code> pointing to the destination of a <code>Writer</code>.
   * @param writer the stream to write to.
   */
  public TextDumper(Writer writer) {
    this.writer = writer;
  }

  /**
   * Writes a phone bill in standard format to the output pointed to by this Printer.
   * @param bill a {@link PhoneBill} with a customer name and zero or more {@link PhoneCall}s.
   * @throws IOException if writing to file encounters an error.
   */
  @Override
  public void dump(PhoneBill bill) throws IOException {
    try (PrintWriter pw = new PrintWriter(this.writer)) {
      pw.println(bill.getCustomer());

      for (PhoneCall call : bill.getPhoneCalls()) {
        pw.println(String.join("|",
                call.getCaller(),
                call.getCallee(),
                call.getBeginTime().toString(),
                call.getEndTime().toString()));
      }
    } catch (Exception ex) {
      throw new IOException("Error writing to file: " + ex.getMessage());
    }
  }
}