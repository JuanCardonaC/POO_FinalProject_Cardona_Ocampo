package domain;

import java.io.Serializable;
import java.time.LocalDate;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private double amount;
    private LocalDate date;
    private PaymentType type;
    private PaymentMethod method;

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

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public PaymentType getType() {
        return type;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    @Override
    public String toString() {
        return String.format("%s | %.0f COP | %s | %s | %s", id, amount, type, method, date);
    }
}
