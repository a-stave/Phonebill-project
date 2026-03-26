package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneBill;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * A <code>PhoneBill</code> represents all phone calls associated with a single customer. Each bill stores the
 * customer's name or identifier and a collection of {@link PhoneCall} objects. Calls are maintained in sorted order
 * by beginning time and then by caller number.
 */
public class PhoneBill extends AbstractPhoneBill<PhoneCall> {
    private final String customerName;
    private final List<PhoneCall> calls;

    /**
     * Creates a new <code>PhoneBill</code> for the given customer.
     * @param customerName The name or identifier of the customer associated with this bill.
     * @throws IllegalArgumentException If the customer name is null or blank.
     */
    public PhoneBill(String customerName) throws IllegalArgumentException {
        if (null == customerName || customerName.isBlank()) {
            throw new IllegalArgumentException("Invalid customer: name is blank");
        }
        this.customerName = customerName;
        this.calls = new ArrayList<>();
    }

    /**
     * Returns the name of the customer associated with this phone bill.
     * @return The customer's name.
     */
    @Override
    public String getCustomer() {
        return this.customerName;
    }

    /**
     * Adds a phone call to this bill. The call must not be null. After insertion, the list of calls is re-sorted to maintain
     * the order defined above.
     * @param call The phone call to add.
     * @throws IllegalArgumentException If the call is null.
     */
    @Override
    public void addPhoneCall(PhoneCall call) throws IllegalArgumentException {
        if (null == call) {
            throw new IllegalArgumentException("Invalid call: call is null");
        }
        this.calls.add(call);
        Collections.sort(calls);    // line 13: Collection<PhoneCall> makes this break, keep to List<PhoneCall>
    }

    /**
     * Returns a copy of all phone calls in this bill.
     * @return A collection containing all phone calls for this customer.
     */
    @Override
    public Collection<PhoneCall> getPhoneCalls() {
        return new ArrayList<>(this.calls);
    }
}