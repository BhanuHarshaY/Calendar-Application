# Calendar Application

A comprehensive calendar management system built from scratch in Java, replicating core Google Calendar functionality with support for multiple calendars, recurring events, timezone conversions, and both GUI and command-line interfaces.

![Calendar Application](res/GUI1.jpg)

##  Features

### Core Functionality
- **Multiple Calendar Support** - Create and manage multiple calendars with different timezones
- **Event Management** - Create, edit, delete, and view single and recurring events
- **Recurring Events** - Support for daily and weekly recurring patterns with flexible end conditions
- **Timezone Handling** - Full timezone support with automatic event conversion
- **Conflict Detection** - Automatic detection and handling of scheduling conflicts
- **CSV Import/Export** - Google Calendar-compatible CSV format for data portability

### User Interfaces
- **Graphical Interface (GUI)** - Intuitive Swing-based interface with month/week views
- **Interactive Console** - Command-line interface for interactive usage
- **Headless Mode** - Script-based batch processing for automation

### Advanced Features
- Copy events between calendars with timezone conversion
- Edit calendar properties (name, timezone) with automatic event updates
- All-day and time-specific event support
- Location and description fields for events
- Status checking to view availability at specific times

##  Table of Contents

- [Getting Started](#getting-started)
- [Installation](#installation)
- [Usage](#usage)
- [Command Reference](#command-reference)
- [Architecture](#architecture)
- [Screenshots](#screenshots)
- [Testing](#testing)
- [License](#license)

##  Getting Started

### Prerequisites

- Java Development Kit (JDK) 11 or higher
- (Optional) Apache Maven for building from source

### Installation

#### Option 1: Using Pre-built JAR

1. Clone the repository:
```bash
git clone https://github.com/BhanuHarshaY/Calendar-Application.git
cd Calendar-Application
```

2. Run the application using the pre-built JAR:
```bash
java -jar res/ASSIGN6FINALE.jar
```

#### Option 2: Build from Source

1. Clone the repository:
```bash
git clone https://github.com/BhanuHarshaY/Calendar-Application.git
cd Calendar-Application
```

2. Compile the source code:
```bash
javac CalendarApp.java src/controller/*.java src/model/*.java src/view/*.java
```

3. Run the application:
```bash
java CalendarApp
```

##  Usage

### GUI Mode (Default)

Launch the application without arguments for the graphical interface:

```bash
java -jar res/ASSIGN6FINALE.jar
```

**GUI Features:**
- Visual month calendar with date selection
- Click dates to view/create/edit events
- Drag-and-drop calendar management
- Color-coded calendars
- Dialog-based event creation and editing

See [USEME.md](USEME.md) for detailed GUI instructions.

### Interactive Console Mode

Run commands interactively in the terminal:

```bash
java -jar res/ASSIGN6FINALE.jar --mode interactive
```

Example session:
```
> create calendar --name Work --timezone America/New_York
Calendar 'Work' created successfully

> use calendar --name Work
Now using calendar: Work

> create event "Team Meeting" from 2025-10-15T10:00 to 2025-10-15T11:00
Event created successfully

> print events on 2025-10-15
Events on 2025-10-15:
- Team Meeting (10:00 - 11:00)

> exit
```

### Headless Mode

Execute commands from a script file:

```bash
java -jar res/ASSIGN6FINALE.jar --mode headless commands.txt
```

Example `commands.txt`:
```
create calendar --name Personal --timezone America/Los_Angeles
use calendar --name Personal
create event "Birthday Party" on 2025-12-25
print events on 2025-12-25
export cal birthday_events.csv
exit
```

## Command Reference

### Calendar Management

```bash
# Create a new calendar
create calendar --name <calendarName> --timezone <timezone>

# Switch to a calendar
use calendar --name <calendarName>

# Edit calendar properties
edit calendar --name <calendarName> --property name <newName>
edit calendar --name <calendarName> --property timezone <newTimezone>

# List all calendars
list calendars
```

### Event Creation

```bash
# Create time-specific event
create event "<eventName>" from <YYYY-MM-DDTHH:MM> to <YYYY-MM-DDTHH:MM>

# Create all-day event
create event "<eventName>" on <YYYY-MM-DD>

# Create recurring event (weekly pattern, N times)
create event "<eventName>" from <YYYY-MM-DDTHH:MM> to <YYYY-MM-DDTHH:MM> repeats <Mon,Tue,Wed> for <N> times

# Create recurring event (weekly pattern, until date)
create event "<eventName>" from <YYYY-MM-DDTHH:MM> to <YYYY-MM-DDTHH:MM> repeats <Mon,Tue,Wed> until <YYYY-MM-DDTHH:MM>

# Add optional details
create event "<eventName>" from <dateTime> to <dateTime> --location "Office" --description "Team sync"
```

### Event Querying

```bash
# View events on a specific date
print events on <YYYY-MM-DD>

# View events in a date range
print events from <YYYY-MM-DDTHH:MM> to <YYYY-MM-DDTHH:MM>

# Check availability
show status on <YYYY-MM-DDTHH:MM>
```

### Event Editing

```bash
# Edit single event
edit event <property> "<eventName>" from <dateTime> to <dateTime> with <newValue>

# Edit all recurring instances
edit events <property> "<eventName>" from <dateTime> with <newValue>

# Properties: subject, location, description, startDateTime, endDateTime
```

### Copy Events Between Calendars

```bash
# Copy single event
copy event "<eventName>" on <sourceDateTime> --target <targetCalendar> to <targetDateTime>

# Copy all events on a date
copy events on <sourceDate> --target <targetCalendar> to <targetDate>

# Copy events in date range
copy events between <startDate> and <endDate> --target <targetCalendar> to <targetDate>
```

### Import/Export

```bash
# Export calendar to CSV
export cal <filename.csv>

# Import events from CSV
import cal <filename.csv>
```

### Utility Commands

```bash
# Exit application
exit
```

##  Architecture

The application follows the **Model-View-Controller (MVC)** architectural pattern:

```
Calendar-Application/
├── src/
│   ├── CalendarApp.java    # Main entry point
│   ├── controller/         # Command processing and application logic
│   │   ├── CommandController.java
│   │   ├── CommandParser.java
│   │   ├── AbstractCommand.java
│   │   ├── CreateEventCommand.java
│   │   ├── EditEventCommand.java
│   │   ├── ExportCalCommand.java
│   │   ├── CSVImporter.java
│   │   └── [other command classes...]
│   ├── model/              # Core business logic and data structures
│   │   ├── CalendarManager.java
│   │   ├── CalendarService.java
│   │   ├── Calendar.java
│   │   ├── Event.java
│   │   ├── RecurrenceRule.java
│   │   ├── TimeZoneConverter.java
│   │   └── [interfaces and supporting classes...]
│   └── view/               # User interface components
│       ├── ConsoleView.java
│       ├── SwingView.java
│       ├── IView.java
│       ├── CreateEventDialog.java
│       ├── EditEventsDialog.java
│       └── [other UI components...]
├── test/                   # Unit and integration tests
│   ├── controller/
│   ├── model/
│   └── view/
└── res/                    # Resources and documentation
    ├── ASSIGN6FINALE.jar   # Pre-built executable
    ├── ClassDiagram.jpg
    ├── CSV_TO_EXPORT.csv
    ├── CSV_TO_IMPORT.csv
    ├── GUI1.jpg
    ├── GUI2jpg.jpg
    ├── img1.jpg
    ├── README.md           # This file
    ├── USEME.md            # Detailed user guide
    └── pom.xml             # Maven build configuration
```

### Design Patterns Used

- **MVC Pattern** - Separation of concerns between model, view, and controller
- **Command Pattern** - Encapsulated command execution for all operations
- **Strategy Pattern** - Flexible export/import strategies for different formats
- **Observer Pattern** - GUI updates in response to model changes
- **Factory Pattern** - Dialog and command creation

##  Screenshots

### Main Calendar View
![Main Calendar Interface](res/GUI1.jpg)

### Event Management
![Event Creation Dialog](res/GUI2jpg.jpg)

##  Testing

The project includes comprehensive unit tests for all components:

```bash
# Run all tests (if using Maven)
mvn test

# Run specific test class
mvn test -Dtest=ConsoleViewTest

# Run tests with coverage
mvn test jacoco:report
```

### Test Coverage
- Controller layer: Command parsing, execution, and error handling
- Model layer: Calendar operations, event management, recurrence logic
- View layer: Console output formatting and user interactions

Test files are located in the `test/` directory, mirroring the `src/` structure.


### Code Style
- Follow Java naming conventions
- Add Javadoc comments for public methods
- Include unit tests for new features
- Maintain MVC separation of concerns

##  License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

##  Author

**Bhanu Harsha Yanamadala**
- Course: CS5010 Programming Design Paradigm
- Institution: Northeastern University
- Semester: Spring 2025
- Program: Master of Science in Computer Science

##  Acknowledgments
- Course Instructor Prof. Joydeep Mitra and TAs for guidance on best design principles and pratices
- Inspired by Google Calendar's functionality and design
- Built as part of coursework to demonstrate software engineering principles
- Special thanks to the Java Swing documentation and community

## Version History

- **v1.0** - Initial release with basic event management
- **v2.0** - Added recurring events and conflict detection
- **v3.0** - Multiple calendar support and timezone handling
- **v4.0** - GUI implementation with Swing
- **v5.0** - CSV import functionality and enhanced export

---

**Note:** For detailed usage instructions and GUI walkthroughs, please refer to [USEME.md](USEME.md).

For bug reports or feature requests, please open an issue on the [GitHub repository](https://github.com/BhanuHarshaY/Calendar-Application/issues).
