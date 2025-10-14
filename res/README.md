Calendar Application - GUI

Feature set:

1. Create and manage multiple calendars with different timezones
2. Create, edit, and view events within calendars
3. Support for all-day events and time-specific events
4. Support for recurring events (daily, weekly patterns)
5. Export calendars to CSV format compatible with Google Calendar
6. Copy events.
7. Importing the cal to csv file.
8. Multiple interfaces:
  - Interactive text-based console interface
  - Headless mode for script-based interaction
  - Graphical user interface (GUI)

Instructions to run the program in terminal:

1. Step1: complie all the files with this command:  javac  CalendarApp.java controller/*.java model/*.java  view/*.java
2. Step2: If you want the run the program in interactive mode, use this command: java CalendarApp --mode interactive
3. Step2.1: Now enter the command create calendar --name <name> --timezone <area/location> to create a calendar first
 or else if you want to Exit, enter exit.
4. Step3:  If you want the run the program in headless mode, use this command and give the path to your test.txt file inside the " ": java CalendarApp --mode headless " ".
5. Step4:  If you want the run the program in GUI mode, use this command:  java CalendarApp
6. Or, you can simply run the CalendarApp.java in IDE.

Instructions to run the program using JAR:
GUI Mode:
java -jar ASSIGN6FINALE.jar

Interactive Mode:
java -jar ASSIGN6FINALE.jar --mode interactive

Headless Mode:
java -jar ASSIGN6FINALE.jar --mode headless path-to-script-file.txt

note:

I am attaching my pom.xml for referrence. [Only considered consoleview in view for mutation testing].


