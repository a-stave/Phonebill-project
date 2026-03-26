package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;

/**
 * A <code>TextDumper</code> writes a {@link PhoneBill} to a character stream, with the customer
 * name occupying the first line and each subsequent line representing a single phone call. The call
 * fields are delimited by the <code>|</code> character. DateTime values are written in ISO-8601 and
 * are compatible with {@link TextParser}.
 */
public class TextDumper implements PhoneBillDumper<PhoneBill> {
  private final Writer writer;

  /**
   * Creates a new <code>TextDumper</code> that writes to the given {@link Writer}.
   * @param writer The destination for the dumped phone bill. Must not be <code>null</code>.
   */
  public TextDumper(Writer writer) {
    this.writer = writer;
  }

  /**
   * Writes the given {@link PhoneBill} to the underlying writer using the format described above.
   * @param bill The phone bill to serialize.
   * @throws IOException If an error occurs while writing to the output.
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
      pw.flush();
    } catch (Exception ex) {
      throw new IOException("Error writing to file: " + ex.getMessage());
    }
  }
}