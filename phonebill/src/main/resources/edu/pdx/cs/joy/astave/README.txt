# Project 4 README
Aaron Stave
astave@pdx.edu

## PhoneCall and PhoneBill JDBC Extension


This project extends the `PhoneCall` and `PhoneBill` classes off their respective Abstract Base Classes. A PhoneCall contains
data on the date and time during which a call began and ended, as well as the number of the `caller` who initiated the call
and the number of the `callee` recipient. A PhoneBill contains a `customer` to whom it applies and a list of PhoneCalls
made over the period in question.

This extends the command line application to enable us to persist files in an H2 JDBC database file stored locally.

usage: java -jar target/phonebill-1.0.0.jar [options] <args>
    args are (in this order):

    customer        Person whose phone bill we’re modeling
    callerNumber    Phone number of caller
    calleeNumber    Phone number of person who was called
    begin           Date and time (am/pm) call began
    end             Date and time (am/pm) call ended

options are (options may appear in any order):
    `-pretty file`      Pretty print the phone bill to a text file or standard out (file -)
    `-print`            Prints a description of the new phone call
    `-README`           Prints a README for this project and exits
    `-textFile file`    Gives the path to a phone bill file to read, append latest phone call, and write to disk
    `-dbFile file`      Gives the path to a database file to add latest phone call or collate individual customer phone bills

Date and time should be in the format: M/D/YYYY H:MM AM/PM


## PhoneBill Converter App

An additional utility has been added in order to store existing text files into the database.

usage: java -cp target/phonebill-1.0.0.jar edu.pdx.cs.joy.astave.Converter
    args are (in this order):

    `-textFile file`    Name of the text file to be converted
    `-dbFile file`      Name of file containing the database