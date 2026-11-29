package ui;

import domain.PaymentMethod;
import domain.PaymentType;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputReader {
    private final Scanner scanner;

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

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

    public String readOptional(String prompt) {
        System.out.print(prompt);
        return nextLineSafe();
    }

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

    public PaymentType readPaymentType() {
        System.out.println("  Payment type: 1. RENTAL | 2. LATE_FEE");
        int choice = readInt("  Select type (1-2): ", 1, 2);
        return (choice == 1) ? PaymentType.RENTAL : PaymentType.LATE_FEE;
    }

    public String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return (text == null) ? "" : text;
        }
        return text.substring(0, maxLength - 2) + "..";
    }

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
