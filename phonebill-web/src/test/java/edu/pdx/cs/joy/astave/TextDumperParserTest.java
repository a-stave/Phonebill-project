package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.ParserException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class TextDumperParserTest {

  @Disabled
  @Test
  void emptyPhoneBillCanBeDumpedAndParsed() throws ParserException, IOException {
    String customerName = "Test Customer";
    PhoneBill phoneBill = new PhoneBill(customerName);
    PhoneBill read = dumpAndParse(phoneBill);
    assertThat(read.getCustomer(), equalTo(customerName));
  }

  private PhoneBill dumpAndParse(PhoneBill bill) throws ParserException, IOException {
    StringWriter sw = new StringWriter();
    TextDumper dumper = new TextDumper(sw);
    dumper.dump(bill);

    String text = sw.toString();

    TextParser parser = new TextParser(new StringReader(text));
    return parser.parse();
  }

  @Test
  void phoneBillWithOnePhoneCallCanBeDumpedAndParsed() throws ParserException, IOException {
    String customerName = "Test Customer";
    String caller = "123-123-1234";
    String callee = "222-222-2222";
    LocalDateTime begin = LocalDateTime.of(2026, 1, 1, 1, 0);
    LocalDateTime end = LocalDateTime.of(2026, 1, 1, 1, 30);
    PhoneBill phoneBill = new PhoneBill(customerName);
    phoneBill.addPhoneCall(new PhoneCall(caller, callee, begin, end));

    PhoneBill read = dumpAndParse(phoneBill);

    assertThat(read.getCustomer(), equalTo(customerName));
    assertThat(read.getPhoneCalls().size(), equalTo(1));
    assertThat(read.getPhoneCalls().iterator().next().getCaller(), equalTo(caller));
  }
}