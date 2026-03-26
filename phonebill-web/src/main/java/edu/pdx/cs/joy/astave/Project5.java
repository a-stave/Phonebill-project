package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.web.HttpRequestHelper;

import java.io.*;

/**
 * The main entry point for the Phone Bill client application. This program parses command-line arguments, validates
 * options, and communicates with the Phone Bill server using {@link PhoneBillRestClient}. Depending on the supplied options,
 * the program can create new phone calls, retrieve complete or partial phone bills, or delete all phone bills.
 */
public class Project5 {
    public static void main(String... args) {
        int index = 0;
        boolean print = false;
        boolean search = false;
        String hostName = null;
        String portString = null;
        int port = 0;
        PhoneCall call;
        PhoneBill bill;

        // No args prints usage
        if (0 == args.length) {
            printHelp();
            return;
        }

        // Parse options
        while (index < args.length && args[index].startsWith("-")) {
            String option = args[index++];
            switch (option) {
                case "-print":
                    print = true;
                    break;
                case "-README":
                    printREADME();
                    return;
                case "-host":
                    hostName = args[index++];
                    break;
                case "-port":
                    try {
                        port = Integer.parseInt(portString = args[index++]);
                    } catch (NumberFormatException ex) {
                        System.err.println("Port \"" + portString + "\" must be an integer");
                        return;
                    }
                    break;
                case "-search":
                    search = true;
                    break;
                default:
                    System.err.println("Invalid option '" + option + "' cannot be resolved, exiting...");
                    return;
            }
        }

        // Host and port must be specified period or program doesn't run
        if (null == hostName || null == portString) {
            System.err.println("Client must specify host and port to interact with server");
            return;
        }

        PhoneBillRestClient client = new PhoneBillRestClient(hostName, port);
        int reqArgs = args.length - index;
        String message = "";

        // Create new call in bill
        //   "java -jar target/phonebill-client.jar -host localhost -port 8080 Dave 123-456-7890 098-765-4321 3/1/2026 12:00 AM 3/1/2026 1:00 AM"
        // if host and port specified send call to 'Dave' PhoneBill in server, otherwise create bill in program's memory
        // if -print specified, print to standard out
        if (!search && (9 == reqArgs)) {
            String customer = args[index++];
            String caller = args[index++];
            String callee = args[index++];
            String begin = String.join(" ", args[index++], args[index++], args[index++].toUpperCase());
            String end = String.join(" ", args[index++], args[index++], args[index++].toUpperCase());

            try {
                call = new PhoneCall(caller, callee, PhoneCall.parseDateTime(begin), PhoneCall.parseDateTime(end));




                client.addPhoneCall(customer, call);

                if (print) {
                    System.out.println(call);
                }
                System.out.println("Phone call added successfully");
                return;
            } catch (HttpRequestHelper.RestException ex) {
                System.err.println("Server error (" + ex.getHttpStatusCode() + "): " + ex.getMessage());
                return;
            } catch (Exception ex) {
                System.err.println("Error: " + ex.getMessage());
                return;
            }
        }
        // Search for calls in a phone bill that begin between start and end time, pretty print to output
        //   "java -jar target/phonebill-client.jar -host localhost -port 8080 -search Dave 3/1/2026 12:00 AM 3/31/2026 11:59 PM"
        // request 'Dave' PhoneBill's calls between 3/1/2026 12:00 AM and 3/31/2026 11:59 PM
        // if -print specified, pretty print to standard out
        else if (search && (7 == reqArgs)) {
            String customer = args[index++];
            String begin = String.join(" ", args[index++], args[index++], args[index++]);
            String end = String.join(" ", args[index++], args[index++], args[index++]);

            try {
                bill = client.search(customer, begin, end);
                StringWriter sw = new StringWriter();
                PrettyPrinter pretty = new PrettyPrinter(sw);
                pretty.dump(bill);
                System.out.println(sw);
            } catch (HttpRequestHelper.RestException ex) {
                System.err.println("Server error (" + ex.getHttpStatusCode() + "): " + ex.getMessage());
                return;
            } catch (Exception ex) {
                System.err.println("Error: " + ex.getMessage());
                return;
            }
        }
        // Search for all calls in a phone bill, pretty print to output
        //    "java -jar target/phonebill-client.jar -host localhost -port 8080 -search Dave"
        // request 'Dave' PhoneBill's calls in their entirety
        // if -print specified, pretty print to standard out
        else if (search && (1 == reqArgs)) {
            String customer = args[index++];

            try {
                bill = client.getPhoneBill(customer);
                StringWriter sw = new StringWriter();
                PrettyPrinter pretty = new PrettyPrinter(sw);
                pretty.dump(bill);
                System.out.println(sw);
            } catch (HttpRequestHelper.RestException ex) {
                System.err.println("Server error (" + ex.getHttpStatusCode() + "): " + ex.getMessage());
                return;
            } catch (Exception ex) {
                System.err.println("Error: " + ex.getMessage());
                return;
            }
        } else {
            printMissingArgs(search, args, index);
            return;
        }
    }

    /**
     * Prints detailed error messages describing which arguments are missing or malformed for either an add-call or search
     * request. This method attempts to infer which components of a date/time or phone call were omitted based on the remaining
     * command-line tokens.
     * @param search Whether the user invoked the <code>-search</code> option.
     * @param args The full command-line argument array.
     * @param index The index at which non-option arguments begin.
     */
    private static void printMissingArgs(boolean search, String[] args, int index) {
        // Too few or too many args:
        //   too few if !search && reqArgs < 9, search && reqArgs < 7, or search && reqArgs < 1
        //   too many if !search && reqArgs > 9, search && reqArgs > 7, or search && reqArgs > 1
        //   it'll be ambiguous whether a search with 5 fields is a 'complete PhoneBill' with too many args or 'PhoneBill interval' with too few...
        int requiredArgs = args.length - index;
        // Too many args for an add request
        if (!search && (9 < requiredArgs)) {
            System.err.println("Error: Too many arguments in an add request, expected 9 and got " + requiredArgs);
        }
        // Too few args for an add request
        else if (!search) {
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
        }
        // Too few args for a full search request
        else if (search && (0 == requiredArgs)) {
            System.err.println("Error: Too few arguments in a search request, expected 1 or 7 and got " + requiredArgs);
        }
        // Too few args for a partial search request
        else if (search && (7 > requiredArgs)) {
            boolean customer, begin, beginDate, beginTime, beginAM, end, endDate, endTime, endAM;
            customer = begin = beginDate = beginTime = beginAM = end = endDate = endTime = endAM = false;

            while (index < args.length) {
                String input = args[index++];

                if (input.contains("/")) {
                    if (beginTime || beginAM)
                        endDate = true;
                    else if (!beginDate)
                        beginDate = true;
                    else
                        endDate = true;
                } else if (input.contains(":")) {
                    if (endDate)
                        endTime = true;
                    else if (!beginTime)
                        beginTime = true;
                    else
                        endTime = true;
                } else if (input.equalsIgnoreCase("AM") || input.equalsIgnoreCase("PM")) {
                    if (endDate)
                        endAM = true;
                    else if (!beginAM)
                        beginAM = true;
                    else
                        endAM = true;
                } else customer = true;
            }
            if (beginTime && beginAM)
                begin = true;
            if (endTime && endAM)
                end = true;
            StringBuilder sb = new StringBuilder("The following arguments are missing:\n");
            if (!customer) { sb.append("\t- Customer Name\n"); }
            if (!beginDate) { sb.append("\t- Date Search Interval Begins\n"); }
            if (!begin) { sb.append("\t- Time Search Interval Begins\n"); }
            if (!endDate) { sb.append("\t- Date Search Interval Ends\n"); }
            if (!end) { sb.append("\t- Time Search Interval Ends\n"); }
            System.err.println(sb);
        }
        // Too many args for a partial search request
        else {
            System.err.println("Error: Too many arguments in a search request, expected 7 and got " + requiredArgs);
        }
        return;
    }

    /**
     * Prints usage information describing valid command-line options, argument order, and expected date/time formats.
     * This method is invoked when the user supplies no arguments.
     */
    private static void printHelp() {
        System.err.println("""
            usage: java -jar target/phonebill-client.jar [options] <args>
            args are (in this order):
      
            customer          Person whose phone bill we’re modeling
            callerNumber      Phone number of caller
            calleeNumber      Phone number of person who was called
            begin             When the call began
            end               When the call ended
      
            options are (options may appear in any order):
      
            -host hostname    Host computer on which the server runs
            -port port        Port on which the server is listening
            -search           Search for phone calls
            -print            Prints a description of the new phone call
            -README           Prints a README for this project and exits
      
            Date and time should be in the format: M/D/YYYY H:MM AM/PM
            It is an error to specify a host without a port and vice versa.""");
    }

    /**
     * Prints the contents of the project's README.txt file to standard out. The README is loaded from the application's
     * resources. If the file cannot be found or read an error message is printed instead.
     */
    private static void printREADME() {
        try (InputStream stream = Project5.class.getResourceAsStream("README.txt")) {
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