package edu.pdx.cs.joy.astave;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class AddCall extends AppCompatActivity {
    private TextInputEditText customer;
    private TextInputEditText caller;
    private TextInputEditText callee;
    private TextInputEditText begin;
    private TextInputEditText end;

    private TextInputLayout customerLayout;
    private TextInputLayout callerLayout;
    private TextInputLayout calleeLayout;
    private TextInputLayout beginLayout;
    private TextInputLayout endLayout;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("M/d/yyyy h:mm a");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_call);

        customer = findViewById(R.id.customerField);
        caller = findViewById(R.id.callerField);
        callee = findViewById(R.id.calleeField);
        begin = findViewById(R.id.beginField);
        end = findViewById(R.id.endField);

        customerLayout = findViewById(R.id.customerLayout);
        callerLayout = findViewById(R.id.callerLayout);
        calleeLayout = findViewById(R.id.calleeLayout);
        beginLayout = findViewById(R.id.beginLayout);
        endLayout = findViewById(R.id.endLayout);

        applyPhoneMask(caller);
        applyPhoneMask(callee);
    }

    // Tracks input to phone call fields, preventing non-numeric characters and adding '-' dynamically
    // Kinda feels wasteful to run after each character is entered, but that's what TextWatchers do.
    private void applyPhoneMask(TextInputEditText field) {
        field.addTextChangedListener(new TextWatcher() {
            private boolean editing;

            // Only validate after text changes, not before or during
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {

                // Prevent infinite loop caused by input -> TextWatcher -> set text -> TextWatcher -> ...
                if (editing) {
                    return;
                }
                editing = true;

                String digits = s.toString().replaceAll("\\D", "");
                StringBuilder formatted = new StringBuilder();

                // (Re)set first 3 chars as themselves, then '-', then 3 chars, then '-', then 4 chars
                if (!digits.isEmpty())
                    formatted.append(digits.substring(0, Math.min(3, digits.length())));
                if (digits.length() > 3)
                    formatted.append("-").append(digits.substring(3, Math.min(6, digits.length())));
                if (digits.length() > 6)
                    formatted.append("-").append(digits.substring(6, Math.min(10, digits.length())));

                field.setText(formatted.toString());
                field.setSelection(formatted.length());
                editing = false;
            }
        });
    }

    // Calendar widget for `begin` and `end`, converts to format "M/d/yyyy h:mm am" and defaults to current time
    public void showDateTimePicker(View v) {
        TextInputEditText target = (TextInputEditText) v;
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(
                this, (view, year, month, dayOfMonth) -> {
                    TimePickerDialog timePicker = new TimePickerDialog(
                            this, (timeView, hourOfDay, minute) -> {
                                LocalDateTime dt = LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute);
                                target.setText(dt.format(formatter));
                                },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE), false);

                    timePicker.show();
                    },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    public void addCallAndReturn(View view) {
        // Probably a bad way of resolving null pointer exception warning, but eh... it works
        String customer = this.customer.getText() == null ? "" : this.customer.getText().toString().trim();
        String caller = this.caller.getText() == null ? "" : this.caller.getText().toString().trim();
        String callee = this.callee.getText() == null ? "" : this.callee.getText().toString().trim();
        String beginString = this.begin.getText() == null ? "" : begin.getText().toString().trim();
        String endString = this.end.getText() == null ? "" : end.getText().toString().trim();

        customerLayout.setError(null);
        callerLayout.setError(null);
        calleeLayout.setError(null);
        beginLayout.setError(null);
        endLayout.setError(null);

        // Set error if customer name is blank
        if (customer.isBlank()) {
            customerLayout.setError("Customer name is required");
            return;
        }

        // Set error if caller/callee numbers are invalid (shouldn't happen thanks to our TextWatcher)
        if (!caller.matches("\\d{3}-\\d{3}-\\d{4}")) {
            callerLayout.setError("Format must be ###-###-####");
            return;
        }
        if (!callee.matches("\\d{3}-\\d{3}-\\d{4}")) {
            calleeLayout.setError("Format must be ###-###-####");
            return;
        }

        try {
            LocalDateTime begin = PhoneCall.parseDateTime(beginString);
            LocalDateTime end = PhoneCall.parseDateTime(endString);

            // Set error if end time precedes start time
            if (end.isBefore(begin)) {
                endLayout.setError("End time must be after begin time");
                return;
            }

            PhoneCall call = new PhoneCall(caller, callee, begin, end);

            try {
                PhoneBill bill = loadOrCreateBill(customer);
                bill.addPhoneCall(call);
                writeBillToFile(bill);
            } catch (Exception ex) {
                Toast.makeText(this, "Error saving bill: " +ex.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(this, "Call added successfully", Toast.LENGTH_LONG).show();
            finish();

        } catch (Exception ex) {
            beginLayout.setError("Invalid date/time");
            endLayout.setError("Invalid date/time");
        }
    }

    // Writes a bill into app's data directory
    private void writeBillToFile(PhoneBill bill) throws IOException {
        // Sanitize file name and create file
        String filepath = bill.getCustomer().toLowerCase().strip().replaceAll("\\s+", "_");
        // FilesDir appears to be preferred to DataDir, at least for persisting files like .txt
        File file = new File(getFilesDir(), filepath + ".txt");

        // Try-with-resources ensures writers are flushed and closed
        try (FileWriter writer = new FileWriter(file); PrintWriter printer = new PrintWriter(writer, true)) {
            TextDumper dumper = new TextDumper(printer);
            dumper.dump(bill);
        }
    }

    // Tries to find `customer.txt` in app's data directory and loads if found, else creates a new bill
    private PhoneBill loadOrCreateBill(String customer) {
        String filepath = customer.toLowerCase().strip().replaceAll("\\s+", "_");
        File file = new File(getFilesDir(), filepath + ".txt");
        PhoneBill bill = null;

        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                TextParser parser = new TextParser(reader);
                bill = parser.parse();
            } catch (Exception ex) {
                Toast.makeText(this, "Error loading file: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            bill = new PhoneBill(customer);
        }
        return bill;
    }

    public void addBackToMain(View view) {
        finish();
    }
}