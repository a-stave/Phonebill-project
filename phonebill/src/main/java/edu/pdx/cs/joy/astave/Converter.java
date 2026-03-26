package edu.pdx.cs.joy.astave;

import edu.pdx.cs.joy.jdbc.H2DatabaseHelper;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.sql.Connection;

/**
 * A file-transfer utility which converts {@link TextDumper} files to records in an H2 database.
 */
public class Converter {
    /**
     * Alternative entry point for the utility.
     * @param args command line arguments.
     */
    public static void main(String[] args) {
        String filepath = null;
        String dbpath = null;
        int index = 0;
        PhoneBill bill;

        // Print usage
        if (0 == args.length) {
            printHelp();
            return;
        }

        // Usage requires `-textFile file -dbFile file` only
        if (2 != args.length) {
            System.err.println("Error: Expects two options specifying textFile and dbFile, got " + args.length +
                    "\nSee usage");
            return;
        }

        filepath = args[0];
        dbpath = args[1];

        if (null == filepath || filepath.isBlank() || null == dbpath || dbpath.isBlank()) {
            System.err.println("Error: Both a textFile and dbFile must be specified");
            return;
        }

        File file = new File(filepath);

        if (!file.exists()) {
            System.err.println("Error: Text file '" + filepath + "' does not exist");
            return;
        }

        // Read text file into a bill, then dump to database -- easy!
        try (Reader reader = new FileReader(file)) {
            TextParser parser = new TextParser(reader);
            bill = parser.parse();
            try (Connection conn = H2DatabaseHelper.createFileBasedConnection(new File(dbpath))) {
                DatabaseInitializer.initialize(conn);
                DatabaseDumper dumper = new DatabaseDumper(conn);
                dumper.dump(bill);
            }
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
        }
    }

    /**
     * Prints usage for this utility.
     */
    public static void printHelp() {
        System.err.println("""
               usage: java -cp target/phonebill-1.0.0.jar edu.pdx.cs.joy.astave.Converter
               args are (in this order):
                 textFile       The name of the text file to convert
                 dbFile         The name of the file containing the database""");
    }
}