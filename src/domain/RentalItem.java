package domain;

import java.io.Serializable;

/**
 * Represents a single rented movie copy within a rental and stores its price snapshot.
 */
public class RentalItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MovieCopy copy;
    private int days;
    private double price;

    /**
     * Creates a rental item and captures the rental price snapshot at creation time.
     */
    public RentalItem(MovieCopy copy, int days) {
        if (copy == null) {
            throw new IllegalArgumentException("Movie copy cannot be null.");
        }
        this.copy = copy;
        this.days = days;
        this.price = copy.getMovie().calculateRentalPrice(days);
    }

    /**
     * Returns the rented physical copy.
     */
    public MovieCopy getCopy() {
        return copy;
    }

    /**
     * Returns the number of rental days for this item.
     */
    public int getDays() {
        return days;
    }

    /**
     * Returns the movie associated with the rented copy.
     */
    public Movie getMovie() {
        return copy.getMovie();
    }

    /**
     * Returns the stored rental price snapshot for this item.
     */
    public double getSubtotal() {
        return price;
    }

    /**
     * Calculates the late fee for this item using polymorphic movie pricing.
     */
    public double calculateLateFee(int daysLate) {
        return getMovie().calculateLateFee(daysLate);
    }

    /**
     * Returns a compact text representation of the rental item.
     */
    @Override
    public String toString() {
        return String.format("%s [%s] (Copy %s) - %d days - %.0f COP",
                getMovie().getTitle(), getMovie().getTypeName(), copy.getCode(), days, price);
    }
}
