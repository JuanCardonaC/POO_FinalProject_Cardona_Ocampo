package domain;

import java.io.Serializable;

public class RentalItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MovieCopy copy;
    private int days;
    private double price;

    public RentalItem(MovieCopy copy, int days) {
        if (copy == null) {
            throw new IllegalArgumentException("Movie copy cannot be null.");
        }
        this.copy = copy;
        this.days = days;
        this.price = copy.getMovie().calculateRentalPrice(days);
    }

    public MovieCopy getCopy() {
        return copy;
    }

    public int getDays() {
        return days;
    }

    public Movie getMovie() {
        return copy.getMovie();
    }

    public double getSubtotal() {
        return price;
    }

    public double calculateLateFee(int daysLate) {
        return getMovie().calculateLateFee(daysLate);
    }

    @Override
    public String toString() {
        return String.format("%s [%s] (Copy %s) - %d days - %.0f COP",
                getMovie().getTitle(), getMovie().getTypeName(), copy.getCode(), days, price);
    }
}
