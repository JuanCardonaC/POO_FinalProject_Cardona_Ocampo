package domain;

import java.io.Serializable;

/** Represents a rented movie copy line item storing the price snapshot at checkout. */
public class RentalItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MovieCopy copy;
    private int days;
    private double price;

    /** Creates a rental item and calculates its price snapshot from the movie policy. */
    public RentalItem(MovieCopy copy, int days) {
        if (copy == null) {
            throw new IllegalArgumentException("Movie copy cannot be null.");
        }
        this.copy = copy;
        this.days = days;
        this.price = copy.getMovie().calculateRentalPrice(days);
    }

    /** Returns the rented physical movie copy. */
    public MovieCopy getCopy() {
        return copy;
    }

    /** Returns the agreed rental duration in days. */
    public int getDays() {
        return days;
    }

    /** Returns the movie associated with the rented copy. */
    public Movie getMovie() {
        return copy.getMovie();
    }

    /** Returns the subtotal price snapshot for this item. */
    public double getSubtotal() {
        return price;
    }

    /** Delegates late fee calculation to the rented movie pricing rules. */
    public double calculateLateFee(int daysLate) {
        return getMovie().calculateLateFee(daysLate);
    }

    /** Returns a formatted line item description including title, copy code, days, and price. */
    @Override
    public String toString() {
        return String.format("%s [%s] (Copy %s) - %d days - %.0f COP",
                getMovie().getTitle(), getMovie().getTypeName(), copy.getCode(), days, price);
    }
}
