package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.LocalDateTime;

/**
 * A <code>TextParser</code> reads a {@link PhoneBill} from a character stream. The expected
 * format is a customer name on the first line, followed by zero or more phone calls. Each call
 * is represented on a single line with fields delimited by the <code>|</code> character. DateTime
 * values must be in ISO-8601 format.
 */
public class TextParser implements PhoneBillParser<PhoneBill> {
  private final Reader reader;

  /**
   * Creates a new <code>TextParser</code> that reads from the given {@link Reader}.
   * @param reader The source of text to parse. Must not be <code>null</code>.
   */
  public TextParser(Reader reader) {
    this.reader = reader;
  }

  /**
   * Parses the contents of the underlying reader into a {@link PhoneBill}. See <code>TextParser</code>
   * class description for details on encoding format.
   * @return A populated <code>PhoneBill</code> instance.
   * @throws ParserException If the input is malformed or cannot be read.
   */
  @Override
  public PhoneBill parse() throws ParserException {
    try (BufferedReader br = new BufferedReader(this.reader)) {
      String customer = br.readLine();
      PhoneBill bill = validateBill(customer);
      String buffer;
      while ((buffer = br.readLine()) != null) {
        PhoneCall call = parseCall(buffer);
        bill.addPhoneCall(call);
      }
      return bill;
    } catch (IOException e) {
      throw new ParserException("While parsing phone bill", e);
    }
  }

  /**
   * Parses a single phone call entry from a file. See <code>TextParser</code> class description for details
   * on encoding format.
   * @param buffer The line of text to parse.
   * @return A {@link PhoneCall} constructed from the parsed fields.
   * @throws ParserException If the line is blank, malformed, or contains invalid date/time values.
   */
  public static PhoneCall parseCall(String buffer) throws ParserException {
    if (buffer.isBlank()) {
      throw new ParserException("Invalid call entry: blank line in file");
    }
    String[] params = buffer.split("\\|");
    if (4 != params.length) {
      throw new ParserException("Invalid call entry: malformed line in file");
    }
    PhoneCall call;
    try {
      call = new PhoneCall(params[0], params[1], LocalDateTime.parse(params[2]), LocalDateTime.parse(params[3]));
    } catch (IllegalArgumentException ex) {
      throw new ParserException("Invalid call entry: malformed line in file");
    }
    return call;
  }

  /**
   * Validates that the customer name is present and not blank, and constructs a new {@link PhoneBill} for
   * that customer.
   * @param customer The customer name or identifier read from the file.
   * @return A new <code>PhoneBill</code> associated with that customer.
   * @throws ParserException If the customer name is missing or blank.
   */
  public static PhoneBill validateBill(String customer) throws ParserException {
    if (null == customer || customer.isBlank()) {
      throw new ParserException("Invalid file: customer name is blank");
    }
    return new PhoneBill(customer);
  }
}