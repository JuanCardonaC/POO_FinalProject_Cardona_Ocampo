package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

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

    public double calculateBaseTotal() {
        double total = 0.0;
        for (RentalItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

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

    public int getDaysLate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Reference date cannot be null.");
        }
        long difference = ChronoUnit.DAYS.between(dueDate, date);
        return difference > 0 ? (int) difference : 0;
    }

    public boolean isOverdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        return status == RentalStatus.ACTIVE && today.isAfter(dueDate);
    }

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

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getRentalDate() {
        return rentalDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public List<RentalItem> getItems() {
        return new ArrayList<>(items);
    }

    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    @Override
    public String toString() {
        String returnInfo = (returnDate != null) ? " | Returned: " + returnDate : "";
        return String.format("%s | %s | %s | %s -> %s%s",
                id, customer.getFullName(), status, rentalDate, dueDate, returnInfo);
    }
}
