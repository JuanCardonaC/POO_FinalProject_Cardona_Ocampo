package ui;

import domain.PaymentMethod;
import domain.PaymentType;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Helper class that safely reads and validates console input without crashing on bad values.
 */
public class InputReader {
    private final Scanner scanner;

    /**
     * Creates an input reader backed by standard input.
     */
    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Reads a non-empty trimmed line of text, repeating the prompt if blank.
     */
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

    /**
     * Reads an optional trimmed line of text (may be empty).
     */
    public String readOptional(String prompt) {
        System.out.print(prompt);
        return nextLineSafe();
    }

    /**
     * Reads an integer within the inclusive range [min, max].
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineSafe();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException exception) {
                System.out.println("  Invalid integer. Please try again.");
            }
        }
    }

    /**
     * Reads a decimal number greater than or equal to min.
     */
    public double readDouble(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineSafe();
            try {
                double value = Double.parseDouble(line);
                if (value >= min) {
                    return value;
                }
                System.out.println("  Value must be at least " + min + ".");
            } catch (NumberFormatException exception) {
                System.out.println("  Invalid number. Please try again.");
            }
        }
    }

    /**
     * Reads a date in yyyy-MM-dd format, returning today when the user presses Enter.
     */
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

    /**
     * Reads a yes/no confirmation from the user.
     */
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

    /**
     * Prompts the user to choose a payment method.
     */
    public PaymentMethod readPaymentMethod() {
        System.out.println("  Payment method: 1. CASH | 2. CARD | 3. TRANSFER");
        int choice = readInt("  Select method (1-3): ", 1, 3);
        if (choice == 1) {
            return PaymentMethod.CASH;
        }
        if (choice == 2) {
            return PaymentMethod.CARD;
        }
        return PaymentMethod.TRANSFER;
    }

    /**
     * Prompts the user to choose a payment type.
     */
    public PaymentType readPaymentType() {
        System.out.println("  Payment type: 1. RENTAL | 2. LATE_FEE");
        int choice = readInt("  Select type (1-2): ", 1, 2);
        return (choice == 1) ? PaymentType.RENTAL : PaymentType.LATE_FEE;
    }

    /**
     * Shortens long text so console tables stay aligned.
     */
    public String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return (text == null) ? "" : text;
        }
        return text.substring(0, maxLength - 2) + "..";
    }

    /**
     * Closes the underlying scanner resource.
     */
    public void close() {
        scanner.close();
    }

    private String nextLineSafe() {
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }
}
