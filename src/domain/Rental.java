package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Represents a movie rental transaction linking customer, employee, items, and payments. */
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

    /** Creates an active rental with validated parties, dates, and line items. */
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

    /** Calculates the sum of base rental item prices excluding late fees. */
    public double calculateBaseTotal() {
        double total = 0.0;
        for (RentalItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** Calculates total late fees accrued across all rented items as of the given date. */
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

    /** Returns the number of days elapsed past the due date, or zero if not overdue. */
    public int getDaysLate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Reference date cannot be null.");
        }
        long difference = ChronoUnit.DAYS.between(dueDate, date);
        return difference > 0 ? (int) difference : 0;
    }

    /** Checks whether the rental is still active and past its due date as of today. */
    public boolean isOverdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        return status == RentalStatus.ACTIVE && today.isAfter(dueDate);
    }

    /** Marks the rental as returned on the given date and releases its rented copies. */
    public void registerReturn(LocalDate date) {
        if (status != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be returned.");
        }
        if (date == null || date.isBefore(rentalDate)) {
            throw new IllegalArgumentException("Return date cannot be before rental date (" + rentalDate + ").");
        }
        this.returnDate = date;
        this.status = RentalStatus.RETURNED;
        releaseCopies();
    }

    /** Cancels an active rental with a reason and releases its rented copies. */
    public void cancel(String reason) {
        if (status != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be cancelled.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancellation reason cannot be empty.");
        }
        this.cancellationReason = reason.trim();
        this.status = RentalStatus.CANCELLED;
        releaseCopies();
    }

    /** Registers a payment against the rental after verifying status and remaining balance. */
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

    /** Computes the remaining balance due, returning zero for cancelled rentals. */
    public double getBalanceDue() {
        if (status == RentalStatus.CANCELLED) {
            return 0.0;
        }
        double totalDue = calculateBaseTotal()
                + ((status == RentalStatus.RETURNED) ? calculateLateFees(returnDate) : 0.0);
        double totalPaid = 0.0;
        for (Payment payment : payments) {
            totalPaid += payment.getAmount();
        }
        double balance = totalDue - totalPaid;
        return balance < BALANCE_TOLERANCE ? 0.0 : balance;
    }

    /** Returns the rental identifier. */
    public String getId() {
        return id;
    }

    /** Returns the customer who made this rental. */
    public Customer getCustomer() {
        return customer;
    }

    /** Returns the employee who processed this rental. */
    public Employee getEmployee() {
        return employee;
    }

    /** Returns the rental checkout date. */
    public LocalDate getRentalDate() {
        return rentalDate;
    }

    /** Returns the scheduled return due date. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /** Returns the actual return date, or null if not yet returned. */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /** Returns the current rental status. */
    public RentalStatus getStatus() {
        return status;
    }

    /** Returns the cancellation reason if cancelled, or null otherwise. */
    public String getCancellationReason() {
        return cancellationReason;
    }

    /** Returns a defensive copy of the rental items. */
    public List<RentalItem> getItems() {
        return new ArrayList<>(items);
    }

    /** Returns a defensive copy of recorded payments. */
    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    /** Returns a summary string showing rental ID, customer, status, and dates. */
    @Override
    public String toString() {
        String returnInfo = (returnDate != null) ? " | Returned: " + returnDate : "";
        return String.format("%s | %s | %s | %s -> %s%s",
                id, customer.getFullName(), status, rentalDate, dueDate, returnInfo);
    }

    /** Marks every copy in this rental as available again. */
    private void releaseCopies() {
        for (RentalItem item : items) {
            item.getCopy().markAsReturned();
        }
    }
}
