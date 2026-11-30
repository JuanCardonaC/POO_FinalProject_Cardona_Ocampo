package domain;

import java.io.Serializable;
import java.time.LocalDate;

/** Immutable record representing a payment applied to a rental transaction. */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private double amount;
    private LocalDate date;
    private PaymentType type;
    private PaymentMethod method;

    /** Creates a validated immutable payment record. */
    public Payment(String id, double amount, LocalDate date, PaymentType type, PaymentMethod method) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (date == null || type == null || method == null) {
            throw new IllegalArgumentException("Payment date, type, and method are required.");
        }
        this.id = id.trim();
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.method = method;
    }

    /** Returns the payment identifier. */
    public String getId() {
        return id;
    }

    /** Returns the paid amount in COP. */
    public double getAmount() {
        return amount;
    }

    /** Returns the payment date. */
    public LocalDate getDate() {
        return date;
    }

    /** Returns the payment concept type. */
    public PaymentType getType() {
        return type;
    }

    /** Returns the payment method used. */
    public PaymentMethod getMethod() {
        return method;
    }

    /** Returns a formatted summary of the payment. */
    @Override
    public String toString() {
        return String.format("%s | %.0f COP | %s | %s | %s", id, amount, type, method, date);
    }
}
