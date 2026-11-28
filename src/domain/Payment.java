package domain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Immutable record of a payment applied to a rental.
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private double amount;
    private LocalDate date;
    private PaymentType type;
    private PaymentMethod method;

    /**
     * Creates an immutable payment record after validating all fields.
     */
    public Payment(String id, double amount, LocalDate date, PaymentType type, PaymentMethod method) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Payment date cannot be null.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Payment type cannot be null.");
        }
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        this.id = id.trim();
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.method = method;
    }

    /**
     * Returns the payment identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the payment amount in COP.
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Returns the date when the payment was recorded.
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the payment type.
     */
    public PaymentType getType() {
        return type;
    }

    /**
     * Returns the payment method.
     */
    public PaymentMethod getMethod() {
        return method;
    }

    /**
     * Returns a compact text representation of the payment.
     */
    @Override
    public String toString() {
        return String.format("%s | %.0f COP | %s | %s | %s", id, amount, type, method, date);
    }
}
