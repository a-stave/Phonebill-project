package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.AbstractPhoneBill;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class PhoneBill extends AbstractPhoneBill<PhoneCall> {
    private final String customer;
    private final List<PhoneCall> calls;

    public PhoneBill(String customer) {
        if (null == customer || customer.isBlank()) {
            throw new IllegalArgumentException("Invalid customer: value is blank");
        }
        this.customer = customer;
        this.calls = new ArrayList<>();
    }

    @Override
    public String getCustomer() {
        return this.customer;
    }

    @Override
    public void addPhoneCall(PhoneCall call) {
        if (null == call) {
            throw new IllegalArgumentException("Invalid call: value is blank");
        }
        this.calls.add(call);
        Collections.sort(calls);
    }

    public Collection<PhoneCall> getPhoneCalls() {
        return new ArrayList<>(this.calls);
    }
}