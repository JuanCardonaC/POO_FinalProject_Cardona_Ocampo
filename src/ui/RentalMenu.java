package ui;

import domain.Customer;
import domain.Employee;
import domain.Movie;
import domain.MovieCopy;
import domain.Payment;
import domain.PaymentMethod;
import domain.PaymentType;
import domain.Rental;
import domain.RentalItem;
import domain.RentalStatus;
import domain.Store;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console menu for creating, returning, cancelling, filtering, inspecting, and paying rentals.
 */
public class RentalMenu {
    private static final int MAX_DAYS_INPUT = 30;

    private final InputReader input;

    /**
     * Creates the rental menu using the shared input reader.
     */
    public RentalMenu(InputReader input) {
        this.input = input;
    }

    /**
     * Displays and handles the Rentals management submenu.
     */
    public void showRentalsMenu(Store store) {
        while (true) {
            System.out.println("\n--- Rentals Menu ---");
            System.out.println("1. Create rental              6. Filter rentals by due date");
            System.out.println("2. Return rental              7. Find rentals by customer");
            System.out.println("3. Cancel rental              8. View rental details (by ID)");
            System.out.println("4. List all rentals           9. Register extra payment");
            System.out.println("5. Filter rentals by status   0. Back");

            int option = input.readInt("Option: ", 0, 9);
            if (option == 0) {
                return;
            }
            try {
                handleOption(store, option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void handleOption(Store store, int option) {
        switch (option) {
            case 1:
                createRental(store);
                break;
            case 2:
                returnRental(store);
                break;
            case 3:
                cancelRental(store);
                break;
            case 4:
                printRentalsTable(store.getRentals());
                break;
            case 5:
                filterByStatus(store);
                break;
            case 6:
                filterByDueDate(store);
                break;
            case 7:
                findByCustomer(store);
                break;
            case 8:
                viewRentalDetails(store);
                break;
            case 9:
                registerExtraPayment(store);
                break;
            default:
                break;
        }
    }

    private void createRental(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID: "));
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        Employee employee = store.findEmployeeById(input.readNonEmpty("Employee ID: "));
        if (employee == null) {
            System.out.println("Employee not found.");
            return;
        }

        List<Movie> availableMovies = store.getAvailableMovies();
        if (availableMovies.isEmpty()) {
            System.out.println("No available movies to rent.");
            return;
        }
        printAvailableCopies(availableMovies);

        ArrayList<MovieCopy> selectedCopies = selectCopies(store);
        if (selectedCopies.isEmpty()) {
            System.out.println("No copies selected. Operation cancelled.");
            return;
        }

        int days = input.readInt("Rental days: ", 1, MAX_DAYS_INPUT);
        Rental rental = store.createRental(customer, employee, selectedCopies, days);
        System.out.printf("Rental %s created. Base total: %.0f COP | Due date: %s%n",
                rental.getId(), rental.calculateBaseTotal(), rental.getDueDate());

        PaymentMethod method = input.readPaymentMethod();
        store.registerPayment(rental.getId(), rental.getBalanceDue(), PaymentType.RENTAL, method);
        System.out.printf("Initial payment recorded. Remaining balance: %.0f COP%n", rental.getBalanceDue());
    }

    private ArrayList<MovieCopy> selectCopies(Store store) {
        ArrayList<MovieCopy> selected = new ArrayList<>();
        while (true) {
            String copyCode = input.readOptional("Copy code to add (Enter to finish): ");
            if (copyCode.isEmpty()) {
                break;
            }
            MovieCopy copy = store.findCopyByCode(copyCode);
            if (copy == null) {
                System.out.println("  Copy not found: " + copyCode);
                continue;
            }
            selected.add(copy);
            System.out.println("  Added copy " + copy.getCode() + " (" + copy.getMovie().getTitle() + ").");
        }
        return selected;
    }

    private void returnRental(Store store) {
        String rentalId = input.readNonEmpty("Rental ID to return: ");
        LocalDate returnDate = input.readDateOrToday("Return date (yyyy-MM-dd, Enter for today): ");
        double lateFee = store.returnRental(rentalId, returnDate);
        Rental rental = store.findRentalById(rentalId);

        System.out.println("Rental " + rentalId + " marked as RETURNED.");
        if (lateFee > 0) {
            System.out.printf("Late fee (%d day(s) late): %.0f COP%n",
                    rental.getDaysLate(returnDate), lateFee);
            PaymentMethod method = input.readPaymentMethod();
            store.registerPayment(rentalId, lateFee, PaymentType.LATE_FEE, method);
            System.out.println("Late fee payment recorded.");
        }
        System.out.printf("Remaining balance: %.0f COP%n", rental.getBalanceDue());
    }

    private void cancelRental(Store store) {
        String rentalId = input.readNonEmpty("Rental ID to cancel: ");
        String reason = input.readNonEmpty("Cancellation reason: ");
        store.cancelRental(rentalId, reason);
        System.out.println("Rental " + rentalId + " cancelled and copies released.");
    }

    private void filterByStatus(Store store) {
        System.out.println("Status: 1. ACTIVE | 2. RETURNED | 3. CANCELLED");
        int choice = input.readInt("Select status (1-3): ", 1, 3);
        RentalStatus status = (choice == 1) ? RentalStatus.ACTIVE
                : (choice == 2) ? RentalStatus.RETURNED : RentalStatus.CANCELLED;
        printRentalsTable(store.getRentalsByStatus(status));
    }

    private void filterByDueDate(Store store) {
        LocalDate dueDate = input.readDateOrToday("Expected due date (yyyy-MM-dd, Enter for today): ");
        printRentalsTable(store.getRentalsByDueDate(dueDate));
    }

    private void findByCustomer(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID: "));
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        printRentalsTable(customer.getRentalHistory());
    }

    private void viewRentalDetails(Store store) {
        Rental rental = store.findRentalById(input.readNonEmpty("Rental ID: "));
        if (rental == null) {
            System.out.println("Rental not found.");
            return;
        }
        System.out.println("Rental " + rental.getId() + " [" + rental.getStatus() + "]");
        System.out.println("Customer: " + rental.getCustomer().getFullName()
                + " | Employee: " + rental.getEmployee().getFullName());
        System.out.println("Dates: " + rental.getRentalDate() + " -> " + rental.getDueDate()
                + (rental.getReturnDate() != null ? " | Returned: " + rental.getReturnDate() : ""));
        if (rental.getCancellationReason() != null) {
            System.out.println("Cancellation reason: " + rental.getCancellationReason());
        }
        System.out.println("Items:");
        for (RentalItem item : rental.getItems()) {
            System.out.println("  - " + item);
        }
        System.out.println("Payments:");
        if (rental.getPayments().isEmpty()) {
            System.out.println("  (no payments recorded)");
        } else {
            for (Payment payment : rental.getPayments()) {
                System.out.println("  - " + payment);
            }
        }
        System.out.printf("Base total: %.0f COP | Balance due: %.0f COP%n",
                rental.calculateBaseTotal(), rental.getBalanceDue());
    }

    private void registerExtraPayment(Store store) {
        String rentalId = input.readNonEmpty("Rental ID: ");
        Rental rental = store.findRentalById(rentalId);
        if (rental == null) {
            System.out.println("Rental not found.");
            return;
        }
        System.out.printf("Current balance due: %.0f COP%n", rental.getBalanceDue());
        double amount = input.readDouble("Payment amount (COP): ", 0.01);
        PaymentType type = input.readPaymentType();
        PaymentMethod method = input.readPaymentMethod();
        store.registerPayment(rentalId, amount, type, method);
        System.out.printf("Payment recorded. New balance: %.0f COP%n", rental.getBalanceDue());
    }

    private void printAvailableCopies(List<Movie> availableMovies) {
        System.out.println("Available movies and copies:");
        for (Movie movie : availableMovies) {
            StringBuilder codes = new StringBuilder();
            List<MovieCopy> copies = movie.getAvailableCopies();
            for (int index = 0; index < copies.size(); index++) {
                if (index > 0) {
                    codes.append(", ");
                }
                codes.append(copies.get(index).getCode());
            }
            System.out.printf("  %-7s %-24s [%-11s] Max %d d | Copies: %s%n",
                    movie.getId(), input.truncate(movie.getTitle(), 24),
                    movie.getTypeName(), movie.getMaxRentalDays(), codes);
        }
    }

    private void printRentalsTable(List<Rental> rentals) {
        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }
        System.out.printf("%-8s %-18s %-11s %-11s %-10s %-12s%n",
                "ID", "Customer", "Rental Date", "Due Date", "Status", "Balance COP");
        System.out.println("----------------------------------------------------------------------------");
        for (Rental rental : rentals) {
            System.out.printf("%-8s %-18s %-11s %-11s %-10s %-12.0f%n",
                    rental.getId(),
                    input.truncate(rental.getCustomer().getFullName(), 18),
                    rental.getRentalDate(),
                    rental.getDueDate(),
                    rental.getStatus(),
                    rental.getBalanceDue());
        }
    }
}
