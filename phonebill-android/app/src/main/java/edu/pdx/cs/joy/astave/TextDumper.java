package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;

public class TextDumper implements PhoneBillDumper<PhoneBill> {
    private final Writer writer;

    public TextDumper(Writer writer) {
        this.writer = writer;
    }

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