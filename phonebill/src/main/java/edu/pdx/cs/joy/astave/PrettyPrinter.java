package edu.pdx.cs.joy.astave;
import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.*;
import java.util.Collection;

/**
 * A printer which outputs human-readable phone bills to a file or to the output stream.
 */
public class PrettyPrinter implements PhoneBillDumper<PhoneBill> {
    private final Writer writer;

    /**
     * Creates a derived <code>PhoneBillDumper</code> pointing to the file path given as an argument.
     * @param fileName the name or path of the file to be written to.
     * @throws IOException if opening file to write to encounters an error.
     */
    public PrettyPrinter(String fileName) throws IOException {
        try {
//            if ("-".equals(fileName)) {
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
     * Writes a phone bill in pretty format to the output pointed to by this Printer.
     * @param bill a {@link PhoneBill} with a customer name and zero or more {@link PhoneCall}s.
     * @throws IOException if writing to file encounters an error.
     */
    @Override
    public void dump(PhoneBill bill) throws IOException {
        try (PrintWriter pw = new PrintWriter(this.writer)) {
            pw.println("Phone bill for customer: " + bill.getCustomer());
            pw.println("Number of calls: " + bill.getPhoneCalls().size() + "\n");
//            pw.println();

            Collection<PhoneCall> calls = bill.getPhoneCalls();
            for (PhoneCall call : calls) {
                pw.println("Call from " + call.getCaller() + " to " + call.getCallee());
                pw.println("  Began: " + call.getBeginTimeString());
                pw.println("  Ended: " + call.getEndTimeString());
                pw.println("  Duration: " + call.getDurationMinutes() + " minutes");
                pw.println();
            }
        } catch (Exception ex) {
            throw new IOException("Error writing to file: " + ex.getMessage());
        }
    }
}