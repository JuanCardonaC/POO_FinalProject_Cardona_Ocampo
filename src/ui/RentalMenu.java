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

/** Console menu handling rental checkout, returns, cancellations, queries, and payments. */
public class RentalMenu {
    private static final int MAX_DAYS_INPUT = 30;

    private final InputReader input;

    /** Creates the rental menu controller backed by the given input reader. */
    public RentalMenu(InputReader input) {
        this.input = input;
    }

    /** Displays and dispatches the rental management submenu. */
    public void showRentalsMenu(Store store) {
        String menuText = """

                --- Rentals Menu ---
                1. Create rental              6. Filter rentals by due date
                2. Return rental              7. Find rentals by customer
                3. Cancel rental              8. View rental details (by ID)
                4. List all rentals           9. Register extra payment
                5. Filter rentals by status   0. Back""";
        input.runMenuLoop(menuText, 9, option -> handleOption(store, option));
    }

    /** Routes a selected rental menu option to its handler. */
    private void handleOption(Store store, int option) {
        switch (option) {
            case 1 -> createRental(store);
            case 2 -> returnRental(store);
            case 3 -> cancelRental(store);
            case 4 -> printRentalsTable(store.getRentals());
            case 5 -> filterByStatus(store);
            case 6 -> filterByDueDate(store);
            case 7 -> findByCustomer(store);
            case 8 -> viewRentalDetails(store);
            case 9 -> registerExtraPayment(store);
            default -> { }
        }
    }

    /** Guides the employee through creating a rental and recording initial payment. */
    private void createRental(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID: ")), "Customer not found.");
        if (customer == null) {
            return;
        }
        Employee employee = input.requireFound(
                store.findEmployeeById(input.readNonEmpty("Employee ID: ")), "Employee not found.");
        if (employee == null) {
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

    /** Prompts interactively for physical copy codes to include in a rental. */
    private ArrayList<MovieCopy> selectCopies(Store store) {
        ArrayList<MovieCopy> selected = new ArrayList<>();
        while (true) {
            String copyCode = input.readOptional("Copy code to add (Enter to finish): ");
            if (copyCode.isEmpty()) {
                return selected;
            }
            MovieCopy copy = store.findCopyByCode(copyCode);
            if (copy == null) {
                System.out.println("  Copy not found: " + copyCode);
            } else {
                selected.add(copy);
                System.out.println("  Added copy " + copy.getCode() + " (" + copy.getMovie().getTitle() + ").");
            }
        }
    }

    /** Registers a rental return and collects any accrued late fee payment. */
    private void returnRental(Store store) {
        String rentalId = input.readNonEmpty("Rental ID to return: ");
        LocalDate returnDate = input.readDateOrToday("Return date (yyyy-MM-dd, Enter for today): ");
        double lateFee = store.returnRental(rentalId, returnDate);
        Rental rental = store.findRentalById(rentalId);

        System.out.println("Rental " + rentalId + " marked as RETURNED.");
        if (lateFee > 0) {
            System.out.printf("Late fee (%d day(s) late): %.0f COP%n", rental.getDaysLate(returnDate), lateFee);
            store.registerPayment(rentalId, lateFee, PaymentType.LATE_FEE, input.readPaymentMethod());
            System.out.println("Late fee payment recorded.");
        }
        System.out.printf("Remaining balance: %.0f COP%n", rental.getBalanceDue());
    }

    /** Cancels an active rental with a documented reason and releases its copies. */
    private void cancelRental(Store store) {
        String rentalId = input.readNonEmpty("Rental ID to cancel: ");
        store.cancelRental(rentalId, input.readNonEmpty("Cancellation reason: "));
        System.out.println("Rental " + rentalId + " cancelled and copies released.");
    }

    /** Filters and prints rentals matching a selected status. */
    private void filterByStatus(Store store) {
        System.out.println("Status: 1. ACTIVE | 2. RETURNED | 3. CANCELLED");
        RentalStatus status = switch (input.readInt("Select status (1-3): ", 1, 3)) {
            case 1 -> RentalStatus.ACTIVE;
            case 2 -> RentalStatus.RETURNED;
            default -> RentalStatus.CANCELLED;
        };
        printRentalsTable(store.getRentalsByStatus(status));
    }

    /** Filters and prints rentals matching a specified scheduled due date. */
    private void filterByDueDate(Store store) {
        printRentalsTable(store.getRentalsByDueDate(
                input.readDateOrToday("Expected due date (yyyy-MM-dd, Enter for today): ")));
    }

    /** Finds and displays all rentals associated with a customer ID. */
    private void findByCustomer(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID: ")), "Customer not found.");
        if (customer != null) {
            printRentalsTable(customer.getRentalHistory());
        }
    }

    /** Displays full line items, payments, and balances for a specific rental ID. */
    private void viewRentalDetails(Store store) {
        Rental rental = input.requireFound(
                store.findRentalById(input.readNonEmpty("Rental ID: ")), "Rental not found.");
        if (rental == null) {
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

    /** Records an additional payment against an existing rental with a remaining balance. */
    private void registerExtraPayment(Store store) {
        String rentalId = input.readNonEmpty("Rental ID: ");
        Rental rental = input.requireFound(store.findRentalById(rentalId), "Rental not found.");
        if (rental == null) {
            return;
        }
        if (rental.getStatus() == RentalStatus.CANCELLED) {
            System.out.println("Cannot add a payment to a cancelled rental.");
            return;
        }
        double balance = rental.getBalanceDue();
        System.out.printf("Current balance due: %.0f COP%n", balance);
        if (balance <= 0.0) {
            System.out.println("No pending balance for this rental.");
            return;
        }
        double amount = input.readDouble("Payment amount (COP): ", 0.01);
        store.registerPayment(rentalId, amount, input.readPaymentType(), input.readPaymentMethod());
        System.out.printf("Payment recorded. New balance: %.0f COP%n", rental.getBalanceDue());
    }

    /** Lists available movies together with their available physical copy codes. */
    private void printAvailableCopies(List<Movie> availableMovies) {
        System.out.println("Available movies and copies:");
        for (Movie movie : availableMovies) {
            StringBuilder codes = new StringBuilder();
            List<MovieCopy> copies = movie.getAvailableCopies();
            for (int i = 0; i < copies.size(); i++) {
                if (i > 0) {
                    codes.append(", ");
                }
                codes.append(copies.get(i).getCode());
            }
            System.out.printf("  %-7s %-24s [%-11s] Max %d d | Copies: %s%n",
                    movie.getId(), input.truncate(movie.getTitle(), 24),
                    movie.getTypeName(), movie.getMaxRentalDays(), codes);
        }
    }

    /** Prints a summary table of rental records. */
    private void printRentalsTable(List<Rental> rentals) {
        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }
        System.out.printf("%-8s %-18s %-11s %-11s %-10s %-12s%n",
                "ID", "Customer", "Rental Date", "Due Date", "Status", "Balance COP");
        System.out.println("----------------------------------------------------------------------------");
        for (Rental r : rentals) {
            System.out.printf("%-8s %-18s %-11s %-11s %-10s %-12.0f%n",
                    r.getId(), input.truncate(r.getCustomer().getFullName(), 18),
                    r.getRentalDate(), r.getDueDate(), r.getStatus(), r.getBalanceDue());
        }
    }
}
