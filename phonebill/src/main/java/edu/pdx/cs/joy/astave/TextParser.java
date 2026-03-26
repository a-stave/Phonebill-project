package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.LocalDateTime;

/**
 * A reader which parses a phone bill file as a phone bill object.
 */
public class TextParser implements PhoneBillParser<PhoneBill> {
  private final Reader reader;

  /**
   * Opens a stream to the file to be read from
   * @param reader the <code>Reader</code> pointing to the file containing phone bill data.
   */
  public TextParser(Reader reader) {
    this.reader = reader;
  }

  /**
   * Traverses an encoded {@link PhoneBill} file and parses its contents, then returns the data as a single phone bill object.
   * @return the bill read from file.
   * @throws ParserException if an error is encountered while reading from file.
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
    } catch (IOException ex) {
      throw new ParserException("Error while reading from file: " + ex.getMessage());
    }
  }

  /**
   * Reads in a buffer from a file containing an encoded {@link PhoneBill} and parses it as a new {@link PhoneCall} object.
   * @param buffer the stream read from file.
   * @return a call containing the data of a phone call contained on one line of the file.
   * @throws ParserException if the line pointed to by <code>buffer</code> could not be parsed as a call.
   */
  public static PhoneCall parseCall(String buffer) throws ParserException {
    if (buffer.isBlank()) {
      throw new ParserException("Invalid call entry: blank line in file");
    }
    String[] params = buffer.split("\\|");
    if (params.length != 4) {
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
   * Validates a customer name before creating a new bill with that name.
   * @param customer the identifier associated with the customer.
   * @return a bill under the customer name given with no calls.
   * @throws ParserException if customer is null or blank.
   */
  public static PhoneBill validateBill(String customer) throws ParserException {
    if (customer == null || customer.isBlank()) {
      throw new ParserException("Invalid file: customer value is blank");
    }
    return new PhoneBill(customer);
  }
}