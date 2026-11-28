package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a movie rental transaction containing rented items and associated payments.
 */
public class Rental implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final double BALANCE_TOLERANCE = 0.001;

    private String id;
    private Customer customer;
    private Employee employee;
    private LocalDate rentalDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private RentalStatus status;
    private String cancellationReason;
    private ArrayList<RentalItem> items;
    private ArrayList<Payment> payments;

    /**
     * Creates an active rental with at least one rental item.
     */
    public Rental(String id, Customer customer, Employee employee,
            LocalDate rentalDate, LocalDate dueDate, List<RentalItem> items) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Rental ID cannot be empty.");
        }
        if (customer == null || employee == null) {
            throw new IllegalArgumentException("Customer and employee are required.");
        }
        if (rentalDate == null || dueDate == null || dueDate.isBefore(rentalDate)) {
            throw new IllegalArgumentException("Rental dates are invalid.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A rental must contain at least one item.");
        }
        this.id = id.trim();
        this.customer = customer;
        this.employee = employee;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.status = RentalStatus.ACTIVE;
        this.items = new ArrayList<>(items);
        this.payments = new ArrayList<>();
    }

    /**
     * Sums the base rental subtotals of all items in this rental.
     */
    public double calculateBaseTotal() {
        double total = 0.0;
        for (RentalItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Calculates total late fees for all items as of the given date.
     */
    public double calculateLateFees(LocalDate date) {
        int daysLate = getDaysLate(date);
        if (daysLate <= 0) {
            return 0.0;
        }
        double totalLateFees = 0.0;
        for (RentalItem item : items) {
            totalLateFees += item.calculateLateFee(daysLate);
        }
        return totalLateFees;
    }

    /**
     * Returns the number of days between the due date and the given date, with a minimum of zero.
     */
    public int getDaysLate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Reference date cannot be null.");
        }
        long difference = ChronoUnit.DAYS.between(dueDate, date);
        return difference > 0 ? (int) difference : 0;
    }

    /**
     * Returns true if the rental is active and past its due date.
     */
    public boolean isOverdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        return status == RentalStatus.ACTIVE && today.isAfter(dueDate);
    }

    /**
     * Registers the full return of all rented copies on the given date.
     */
    public void registerReturn(LocalDate date) {
        if (status != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be returned.");
        }
        if (date == null || date.isBefore(rentalDate)) {
            throw new IllegalArgumentException("Return date cannot be before rental date (" + rentalDate + ").");
        }
        this.returnDate = date;
        this.status = RentalStatus.RETURNED;
        for (RentalItem item : items) {
            item.getCopy().markAsReturned();
        }
    }

    /**
     * Cancels an active rental, records the reason, and releases all rented copies.
     */
    public void cancel(String reason) {
        if (status != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be cancelled.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancellation reason cannot be empty.");
        }
        this.cancellationReason = reason.trim();
        this.status = RentalStatus.CANCELLED;
        for (RentalItem item : items) {
            item.getCopy().markAsReturned();
        }
    }

    /**
     * Records a payment if the rental is not cancelled and the amount does not exceed the balance due.
     */
    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }
        if (status == RentalStatus.CANCELLED) {
            throw new IllegalStateException("Cannot add a payment to a cancelled rental.");
        }
        double balanceDue = getBalanceDue();
        if (payment.getAmount() > balanceDue + BALANCE_TOLERANCE) {
            throw new IllegalArgumentException(
                    String.format("Payment amount (%.0f COP) exceeds balance due (%.0f COP).",
                            payment.getAmount(), balanceDue));
        }
        payments.add(payment);
    }

    /**
     * Calculates the remaining balance due, or zero if the rental is cancelled.
     */
    public double getBalanceDue() {
        if (status == RentalStatus.CANCELLED) {
            return 0.0;
        }
        double totalDue = calculateBaseTotal();
        if (status == RentalStatus.RETURNED) {
            totalDue += calculateLateFees(returnDate);
        }
        double totalPaid = 0.0;
        for (Payment payment : payments) {
            totalPaid += payment.getAmount();
        }
        double balance = totalDue - totalPaid;
        return balance < BALANCE_TOLERANCE ? 0.0 : balance;
    }

    /**
     * Returns the unique rental identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the customer who made the rental.
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Returns the employee who registered the rental.
     */
    public Employee getEmployee() {
        return employee;
    }

    /**
     * Returns the date the rental started.
     */
    public LocalDate getRentalDate() {
        return rentalDate;
    }

    /**
     * Returns the expected due date.
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Returns the actual return date, or null if not yet returned.
     */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /**
     * Returns the current rental status.
     */
    public RentalStatus getStatus() {
        return status;
    }

    /**
     * Returns the cancellation reason, or null if not cancelled.
     */
    public String getCancellationReason() {
        return cancellationReason;
    }

    /**
     * Returns a defensive copy of the rental items.
     */
    public List<RentalItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Returns a defensive copy of the recorded payments.
     */
    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    /**
     * Returns a compact summary of the rental.
     */
    @Override
    public String toString() {
        String returnInfo = (returnDate != null) ? " | Returned: " + returnDate : "";
        return String.format("%s | %s | %s | %s -> %s%s",
                id, customer.getFullName(), status, rentalDate, dueDate, returnInfo);
    }
}
