package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.LocalDateTime;

public class TextParser implements PhoneBillParser<PhoneBill> {
    private final Reader reader;

    public TextParser(Reader reader) {
        this.reader = reader;
    }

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

    public static PhoneBill validateBill(String customer) throws ParserException {
        if (customer == null || customer.isBlank()) {
            throw new ParserException("Invalid file: customer value is blank");
        }
        return new PhoneBill(customer);
    }
}