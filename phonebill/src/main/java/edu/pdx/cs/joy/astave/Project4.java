package edu.pdx.cs.joy.astave;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.jdbc.H2DatabaseHelper;

import java.io.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;

/**
 * The main class for Project 3
 */
public class Project4 {
  public static void main(String[] args) {
    parseCommandLine(args);
  }

  /**
   * Parses <code>args</code> given on command line for options and required arguments, performing the relevant actions.
   * @param args command line arguments.
   */
  public static void parseCommandLine(String[] args) {
    int index = 0;
    boolean print = false;
    String prettyFile = "";
    String filePath = null;
    String dbPath = null;
    PhoneCall call;
    PhoneBill bill;

    // No args prints help message
    if (0 == args.length) {
      printHelp();
      return;
    }

    // Parse options
    while (index < args.length && args[index].startsWith("-")){
      String option = args[index++];
      switch(option){
        case "-print":
          print = true;
          break;
        case "-README":
          printREADME();
          return;
          // I doubt missing filename works as intended for either -textFile or -pretty
        case "-textFile":
          if (9 >= (args.length - index)) {
            System.err.println("Missing filename after -textFile option");
            return;
          }
          filePath = args[index++];
          break;
        case "-dbFile":
          if (9 >= (args.length - index)) {
            System.err.println("Missing filename after -dbFile option");
            return;
          }
          dbPath = args[index++];
          break;
        case "-pretty":
          if (9 >= (args.length - index)) {
            System.err.println("Missing filename after -pretty option");
            return;
          }
          prettyFile = args[index++];
          break;
        default:
          System.err.println("Invalid option '" + option + "' cannot be resolved, exiting...");
          return;
      }
    }

    // textFile and dbFile cannot be used at the same time
    if (null != filePath && null != dbPath) {
      System.err.println("Invalid: Cannot use options `dbFile` and `textFile` at the same time, exiting...");
      return;
    }

    // Tried putting this in a method, but it broke... Very fragile
    if (9 < (args.length - index)) {
      System.err.println("Too many arguments on command line");
      return;
    }
    else if (9 > (args.length - index)) {
      boolean customer, callerNum, calleeNum, begin, beginDate, beginTime, beginPM, end, endDate, endTime, endPM;
      customer = callerNum = calleeNum = begin = beginDate = beginTime = beginPM = end = endDate = endTime = endPM = false;
      while (index < args.length) {
        String input = args[index++];

        if (input.contains("/")) {        // Slashes = date
          if (beginTime || beginPM)       // If a valid time precedes it, it's probably an end date
            endDate = true;               // Otherwise first date is begin and anything else is end date
          else if (!beginDate)
            beginDate = true;
          else
            endDate = true;
        } else if (input.contains("-")) { // Hyphens = phone number
          if (!callerNum)                 // First number is caller and anything else is callee
            callerNum = true;
          else
            calleeNum = true;
        } else if (input.contains(":")) { // Colons = time
          if (endDate)                    // If two valid dates precede it, it's probably an end time
            endTime = true;               // Otherwise first time is begin and anything else is end time
          else if (!beginTime)
            beginTime = true;
          else
            endTime = true;
        } else if (input.equalsIgnoreCase("AM") || input.equalsIgnoreCase("PM")) {
          if (endDate)                    // Any variation of 'Am' or 'Pm' are time pieces
            endPM = true;                 // If two valid dates precede it, it's probably an end time
          else if (!beginPM)              // Otherwise first time is begin and anything else is end time
            beginPM = true;
          else
            endPM = true;
        } else customer = true;           // Anything without slashes, hyphens, or colons is a name
      }
      if (beginTime && beginPM)           // Valid begin and end times require both time and AM/PM parts
        begin = true;
      if (endTime && endPM)
        end = true;
      StringBuilder sb = new StringBuilder("The following arguments are missing:\n");
      if (!customer) { sb.append("\t- Customer Name\n"); }
      if (!callerNum) { sb.append("\t- Caller Phone Number (format: ###-###-####)\n"); }
      if (!calleeNum) { sb.append("\t- Callee Phone Number (format: ###-###-####)\n"); }
      if (!beginDate) { sb.append("\t- Date Call Began (format: M/D/YYYY)\n"); }
      if (!begin) { sb.append("\t- Time Call Began (format: H:MM AM/PM)\n"); }
      if (!endDate) { sb.append("\t- Date Call Ended (format: M/D/YYYY)\n"); }
      if (!end) { sb.append("\t- Time Call Ended (format: H:MM AM/PM)\n"); }
      System.err.println(sb);
      return;
    }

    // All required args
    String customer = args[index++];
    String callerNum = args[index++];
    String calleeNum = args[index++];
    String begin = String.join(" ", args[index++], args[index++], args[index++].toUpperCase());
    String end = String.join(" ", args[index++], args[index++], args[index].toUpperCase());

    // Try to create PhoneCall object (We'll let it validate the data, we just supply it!)
    try {
      call = new PhoneCall(callerNum, calleeNum, PhoneCall.parseDateTime(begin), PhoneCall.parseDateTime(end));
    } catch (IllegalArgumentException ex) {
      System.err.println(ex.getMessage());
      return;
    }

    // dbFile option specified
    if (dbPath != null) {
      try (Connection conn = H2DatabaseHelper.createFileBasedConnection(new File(dbPath))) {
        // Does schema exist
        DatabaseInitializer.initialize(conn);
        // Load existing bill
        DatabaseLoader loader = new DatabaseLoader(conn, customer);
        bill = loader.parse();
        bill.addPhoneCall(call);

        // Print or pretty
        if (print) {
          System.out.println(bill);
        }
        if (!prettyFile.isBlank()) {
          PrettyPrinter printer = new PrettyPrinter(prettyFile);
          printer.dump(bill);
        }

        // Dump only new call
        DatabaseDumper dumper = new DatabaseDumper(conn);
        dumper.dump(bill);
      } catch (Exception ex) {
        System.err.println("Database error: " + ex.getMessage());
      }
    }

    // textFile option specified
    else if (filePath != null) {
      File file = new File(filePath);
      try {
        if (file.exists()) {    // File exists, append
          Reader reader = new FileReader(file);
          TextParser parser = new TextParser(reader);
          bill = parser.parse();
          if (!bill.getCustomer().equals(customer)) {
            System.err.println("Customer name in file does not match command line");
            return;
          }
          bill.addPhoneCall(call);

          // If pretty
          if (!prettyFile.isBlank()) {
            PrettyPrinter printer = new PrettyPrinter(prettyFile);
            printer.dump(bill);
          } else {
            Writer writer = new FileWriter(file);
            TextDumper dumper = new TextDumper(writer);
            dumper.dump(bill);
          }
        }
        else {    // File does not exist, create
          bill = new PhoneBill(customer);
          bill.addPhoneCall(call);

          if (!prettyFile.isBlank()) {
            PrettyPrinter printer = new PrettyPrinter(prettyFile);
            printer.dump(bill);
          }
          else {
            try (Writer writer = new FileWriter(file)) {
              TextDumper dumper = new TextDumper(writer);
              dumper.dump(bill);
            }
          }
        }
      } catch (Exception ex) {
        System.err.println("Error: " + ex.getMessage());
      }
    }
    // no textFile specified, either print or prettyPrint
    else {
      bill = new PhoneBill(customer);
      bill.addPhoneCall(call);

      if (print) {
        System.out.println(call);
      }

      if (!prettyFile.isBlank()) {
        try {
          PrettyPrinter printer = new PrettyPrinter(prettyFile);
          printer.dump(bill);
        } catch (Exception ex) {
          System.err.println("Error: " + ex.getMessage());
        }
      }
    }
  }

  /**
   * This helper function may be used once we've transitioned to Java Time library
   * @param dateAndTime two strings joined to form <code>mm/dd/YYYY hh:MM</code>
   * @return true in all cases
   */
  @VisibleForTesting
  static boolean isValidDateAndTime(String dateAndTime) {
    return true;
  }

  /**
   * This helper function prints out the same usage message that is given in the project 1 assignment document.
   */
  private static void printHelp() {
    System.err.println("""
      usage: java -jar target/phonebill-1.0.0.jar [options] <args>
      args are (in this order):
      
        customer      Person whose phone bill we’re modeling
        callerNumber  Phone number of caller
        calleeNumber  Phone number of person who was called
        begin         Date and time (am/pm) call began
        end           Date and time (am/pm) call ended
      
      options are (options may appear in any order):
      
      -dbFile     file Location of relational database file
      -textFile   file Where to read/write the phone bill
      -pretty     file Pretty print the phone bill to a text file or standard out (file -)
      -print      Prints a description of the new phone call
      -README     Prints a README for this project and exits
      
      Date and time should be in the format: M/D/YYYY H:MM AM/PM
      It is an error to specify both -textFile and -dbFile""");
  }

  /**
   * This helper function accesses the project resource "README.txt" and prints it to standard output. If no such resource
   * is found an error message is printed to standard error.
   */
  private static void printREADME() {
    try (InputStream stream = Project4.class.getResourceAsStream("README.txt")) {
      if (null == stream) {
        System.err.println("Unable to find README.txt in project resources");
        return;
      }
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
        String line;
        while ((line = reader.readLine()) != null) {
          System.out.println(line);
        }
      }
    }
    catch (IOException ex) {
      System.err.println("Error reading README: " + ex.getMessage());
    }
  }
}