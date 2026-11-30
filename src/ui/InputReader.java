package ui;

import domain.Customer;
import domain.PaymentMethod;
import domain.PaymentType;
import domain.Rental;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.function.IntConsumer;

/** Shared console input validation, menu-loop dispatch, and formatting helpers for the UI layer. */
public class InputReader {
    private final Scanner scanner;

    /** Initializes the reader wrapping standard console input. */
    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    /** Prompts until a non-empty trimmed string is entered. */
    public String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineSafe();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  Input cannot be empty. Please try again.");
        }
    }

    /** Prompts once and returns the trimmed input string, allowing an empty response. */
    public String readOptional(String prompt) {
        System.out.print(prompt);
        return nextLineSafe();
    }

    /** Prompts until an integer within the inclusive range [min, max] is entered. */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(nextLineSafe());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException exception) {
                System.out.println("  Invalid integer. Please try again.");
            }
        }
    }

    /** Prompts until a decimal value greater than or equal to min is entered. */
    public double readDouble(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(nextLineSafe());
                if (value >= min) {
                    return value;
                }
                System.out.println("  Value must be at least " + min + ".");
            } catch (NumberFormatException exception) {
                System.out.println("  Invalid number. Please try again.");
            }
        }
    }

    /** Prompts for an ISO date (yyyy-MM-dd), returning today's date when left blank. */
    public LocalDate readDateOrToday(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineSafe();
            if (line.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException exception) {
                System.out.println("  Invalid date. Use yyyy-MM-dd format (example: 2026-11-30).");
            }
        }
    }

    /** Prompts for a yes/no confirmation and returns true for yes. */
    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String answer = nextLineSafe().toLowerCase();
            if ("y".equals(answer) || "yes".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "no".equals(answer)) {
                return false;
            }
            System.out.println("  Please enter 'y' or 'n'.");
        }
    }

    /** Prompts the user to select one of the available payment methods. */
    public PaymentMethod readPaymentMethod() {
        System.out.println("  Payment method: 1. CASH | 2. CARD | 3. TRANSFER");
        return switch (readInt("  Select method (1-3): ", 1, 3)) {
            case 1 -> PaymentMethod.CASH;
            case 2 -> PaymentMethod.CARD;
            default -> PaymentMethod.TRANSFER;
        };
    }

    /** Prompts the user to select whether the payment covers rental fees or late fees. */
    public PaymentType readPaymentType() {
        System.out.println("  Payment type: 1. RENTAL | 2. LATE_FEE");
        return (readInt("  Select type (1-2): ", 1, 2) == 1) ? PaymentType.RENTAL : PaymentType.LATE_FEE;
    }

    /** Runs a submenu loop until option 0 is chosen while catching domain validation errors. */
    public void runMenuLoop(String menuText, int maxOption, IntConsumer handler) {
        while (true) {
            System.out.println(menuText);
            int option = readInt("Option: ", 0, maxOption);
            if (option == 0) {
                return;
            }
            try {
                handler.accept(option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    /** Returns the entity if non-null; otherwise prints a message and returns null. */
    public <T> T requireFound(T entity, String notFoundMessage) {
        if (entity == null) {
            System.out.println(notFoundMessage);
        }
        return entity;
    }

    /** Prints the formatted rental history and balance summary for a customer. */
    public void printRentalHistoryList(Customer customer) {
        List<Rental> history = customer.getRentalHistory();
        if (history.isEmpty()) {
            System.out.println("  No rentals in history.");
            return;
        }
        for (Rental rental : history) {
            System.out.println("  - " + rental + " | Balance: " + String.format("%.0f COP", rental.getBalanceDue()));
        }
    }

    /** Truncates long strings to fit fixed-width console table columns. */
    public String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return (text == null) ? "" : text;
        }
        return text.substring(0, maxLength - 2) + "..";
    }

    /** Closes the underlying input scanner. */
    public void close() {
        scanner.close();
    }

    /** Reads and trims the next console line safely when input ends. */
    private String nextLineSafe() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
