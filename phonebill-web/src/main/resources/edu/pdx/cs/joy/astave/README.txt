# Project 5 README
Aaron Stave
astave@pdx.edu

## PhoneCall and PhoneBill Client-Server Extension


This project extends the `PhoneCall` and `PhoneBill` classes off their respective Abstract Base Classes. A PhoneCall contains
data on the date and time during which a call began and ended, as well as the number of the `caller` who initiated the call
and the number of the `callee` recipient. A PhoneBill contains a `customer` to whom it applies and a list of PhoneCalls
made over the period in question.

This extends the command line application to use a client-server architecture to support multiple phone bills and to respond
to client GET, POST, and DELETE requests to manage said bills.

usage: java -jar target/phonebill-client.jar [options] <args>
    args are (in this order):

    customer        Person whose phone bill we’re modeling
    callerNumber    Phone number of caller
    calleeNumber    Phone number of person who was called
    begin           Date and time (am/pm) call began
    end             Date and time (am/pm) call ended

options are (options may appear in any order):
    `-host hostname`    Host computer on which the server runs
    `-port port`        Port on which the server is listening
    `-search`           Search for phone calls
    `-print`            Prints a description of the new phone call
    `-README`           Prints a README for this project and exits

Date and time should be in the format: M/D/YYYY H:MM AM/PM
It is an error to specify a host without a port and vice versa.