package edu.pdx.cs.joy.astave;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SearchCalls extends AppCompatActivity {
    private Spinner customerSpinner;
    private ListView callListView;

    private PhoneBill currentBill;
    private ArrayAdapter<String> callListAdapter;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy h:mm a");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_calls);

        customerSpinner = findViewById(R.id.customerSpinner);
        callListView = findViewById(R.id.callList);

        loadCustomers();
        setupSpinnerListener();

        findViewById(R.id.filterButton).setOnClickListener(v -> showFilterDialog());
    }

    // Search for all .txt files in the app's /files folder to populate spinner
    private void loadCustomers() {
        String[] files = fileList();
        List<String> customers = new ArrayList<>();

        // Hopefully nobody else is using this folder!
        for (String f : files) {
            if (f.endsWith(".txt")) {
                customers.add(f.substring(0, f.length() - 4));
            }
        }
        if (customers.isEmpty()) {
            customers.add("No customers found");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, customers);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        customerSpinner.setAdapter(adapter);
    }

    // When a customer is selected via spinner load the appropriate file into ListView
    private void setupSpinnerListener() {
        customerSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String customer = (String) parent.getItemAtPosition(position);
                if (!customer.equals("No customers found")) {
                    loadBill(customer);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
    }

    // Helper function for the above loads file into ListView
    private void loadBill(String customer) {
        try {
            InputStream input = openFileInput(customer + ".txt");
            TextParser parser = new TextParser(new InputStreamReader(input));
            currentBill = parser.parse();
            updateListView(new ArrayList<>(currentBill.getPhoneCalls()));
        } catch (Exception e) {
            Toast.makeText(this, "Error loading bill: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Helper function "pretty prints" the bill to ListView ("pretty" for someone's definition of the word...)
    private void updateListView(List<PhoneCall> calls) {
        List<String> callStrings = new ArrayList<>();

        for (PhoneCall call : calls) {
            callStrings.add(call.getCaller() + " to " + call.getCallee() + "\n  "
                    + call.getBeginTimeString() + " - "
                    + call.getEndTimeString() + "\n  ("
                    + call.getDurationMinutes() + " minutes)"
            );
        }

        callListAdapter = new ArrayAdapter<>(this, R.layout.call_list_item, R.id.callText, callStrings);

        callListView.setAdapter(callListAdapter);
    }

    // Pull up date filter dialog when users click the filter button
    private void showFilterDialog() {
        if (currentBill == null) {
            Toast.makeText(this, "No bill loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_filter, null);

        EditText beginInput = dialogView.findViewById(R.id.beginTimeInput);
        EditText endInput = dialogView.findViewById(R.id.endTimeInput);

        new AlertDialog.Builder(this)
                .setTitle("Filter Calls")
                .setView(dialogView)
                .setPositiveButton("Apply", (dialog, which) -> {
                    String beginText = beginInput.getText().toString().trim();
                    String endText = endInput.getText().toString().trim();

                    applyFilter(beginText, endText);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Filter calls for those which began in the interval being filtered for
    private void applyFilter(String beginText, String endText) {
        try {
            LocalDateTime begin = LocalDateTime.parse(beginText, formatter);
            LocalDateTime end = LocalDateTime.parse(endText, formatter);
            List<PhoneCall> filtered = new ArrayList<>();

            for (PhoneCall call : currentBill.getPhoneCalls()) {
                LocalDateTime callBegin = call.getBeginTime();
                if (!callBegin.isBefore(begin) && !callBegin.isAfter(end)) {
                    filtered.add(call);
                }
            }
            updateListView(filtered);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid date/time format", Toast.LENGTH_LONG).show();
        }
    }

    // Clear filter (this is kinda clumsy, but it'll do)
    public void onClearFilterClicked(View view) {
        if (currentBill != null) {
            updateListView(new ArrayList<>(currentBill.getPhoneCalls()));
            Toast.makeText(this, "Filter cleared", Toast.LENGTH_SHORT).show();
        }
    }

    public void searchBackToMain(View view) {
        finish();
    }
}