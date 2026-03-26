package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneBill;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Represents a phone bill for a single customer, including zero or more {@link PhoneCall} entries.
 */
public class PhoneBill extends AbstractPhoneBill<PhoneCall> {
  private final String customer;
  private final List<PhoneCall> calls;

  /**
   * Create a phone bill with no calls, assigned to the <code>customer</code> that is its sole argument.
   * @param customer a string which identifies a customer.
   * @throws IllegalArgumentException if customer identifier is null or blank.
   */
  public PhoneBill(String customer) {
    if (null == customer || customer.isBlank()) {
      throw new IllegalArgumentException("Invalid customer: value is blank");
    }
    this.customer = customer;
    this.calls = new ArrayList<>();
  }

  /**
   * Get the customer associated with this bill.
   * @return the customer's identifier.
   */
  @Override
  public String getCustomer() {
    return this.customer;
  }

  /**
   * Add a given {@link PhoneCall} object to the list of calls contained in this bill.
   * @param call added to the bill's list of calls.
   * @throws IllegalArgumentException if call is null or blank.
   */
  @Override
  public void addPhoneCall(PhoneCall call) {
    if (null == call) {
      throw new IllegalArgumentException("Invalid call: value is blank");
    }
    this.calls.add(call);
    Collections.sort(calls);
  }

  /**
   * Get a copy of the list of calls contained in this bill.
   * @return a list of {@link PhoneCall} objects.
   */
  public Collection<PhoneCall> getPhoneCalls() {
    return new ArrayList<>(this.calls);
  }
}