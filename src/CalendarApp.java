import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;

import controller.CommandController;
import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;
import view.IView;
import view.SwingView;

import javax.swing.SwingUtilities;

/**
 * Main entry point for the Calendar Application.
 */
public class CalendarApp {

  /**
   * Main method to start the application.
   *
   * @param args Command-line arguments
   */
  public static void main(String[] args) {
    CalendarManager calendarManager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    CalendarService service = new CalendarService(calendarManager);

    if (args.length == 0) {
      launchGUI(service);
      return;
    }

    if (!args[0].equalsIgnoreCase("--mode")) {
      System.err.println("Usage: java CalendarApp [--mode [interactive|headless] [filename]]");
      System.exit(1);
      return;
    }

    if (args.length < 2) {
      System.err.println("Usage: java CalendarApp [--mode [interactive|headless] [filename]]");
      System.exit(1);
      return;
    }

    String mode = args[1].toLowerCase();

    switch (mode) {
      case "interactive":
        if (args.length > 2) {
          System.err.println("Error: Interactive mode does not accept additional arguments.");
          System.err.println("Usage: java CalendarApp --mode interactive");
          System.exit(1);
          return;
        }
        runInteractiveMode(service);
        break;
      case "headless":
        if (args.length != 3) {
          System.err.println("Error: Headless mode requires exactly one filename argument.");
          System.err.println("Usage: java CalendarApp --mode headless [filename]");
          System.exit(1);
          return;
        }
        runHeadlessMode(args[2], service);
        break;
      default:
        System.err.println("Error: Invalid mode. Use 'interactive' or 'headless'.");
        System.exit(1);
        break;
    }
  }

  /**
   * Launches the graphical user interface.
   *
   * @param service The calendar service to use
   */
  private static void launchGUI(CalendarService service) {
    SwingUtilities.invokeLater(() -> {
      try {
        CommandController controller = new CommandController(service, new ConsoleView());
        SwingView guiView = new SwingView(controller);
        controller.setView(guiView);
      } catch (Exception e) {
        System.err.println("Error launching GUI: " + e.getMessage());
        e.printStackTrace();
      }
    });
  }

  private static void runHeadlessMode(String filename, CalendarService service) {
    try {
      IView view = new ConsoleView();
      CommandController controller = new CommandController(service, view);
      FileInputStream fileInput = new FileInputStream(filename);
      InputStreamReader reader = new InputStreamReader(fileInput);
      boolean success = controller.processCommands(true, reader);
      if (!success) {
        System.out.println("Command processing failed. Exiting...");
        System.exit(1);
      }
    } catch (FileNotFoundException e) {
      System.err.println("File not found: " + filename);
      System.out.println("File not found ERROR, Exiting...");
      System.exit(1);
    }
  }

  private static void runInteractiveMode(CalendarService service) {
    IView view = new ConsoleView();
    CommandController controller = new CommandController(service, view);
    System.out.println("Calendar Application - Multiple Calendar Support");
    System.out.println("Start by creating a calendar: create calendar --name <n> "
            + "--timezone <area/location>");
    System.out.println("Type 'exit' to quit.");
    while (true) {
      String command = view.readCommand();
      if ("exit".equalsIgnoreCase(command)) {
        break;
      }
      controller.processCommand(command);
    }
  }
}