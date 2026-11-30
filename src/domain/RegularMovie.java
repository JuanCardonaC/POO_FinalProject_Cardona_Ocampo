package domain;

/** Represents a standard catalog movie with long-rental discounts. */
public class RegularMovie extends Movie {
    private static final long serialVersionUID = 1L;
    private static final double DAILY_RATE = 4000.0;
    private static final int LONG_RENTAL_MIN_DAYS = 5;
    private static final double LONG_RENTAL_DISCOUNT = 0.15;
    private static final double LATE_FEE_PER_DAY = 2000.0;
    private static final int MAX_RENTAL_DAYS = 7;

    /** Creates a regular movie title in the catalog. */
    public RegularMovie(String id, String title, int releaseYear, int durationMinutes, Category category) {
        super(id, title, releaseYear, durationMinutes, category);
    }

    /** Calculates rental price applying a 15% discount when days meet the long-rental threshold. */
    @Override
    public double calculateRentalPrice(int days) {
        if (days < 1 || days > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException(
                    "Regular movie rental days must be between 1 and " + MAX_RENTAL_DAYS + ".");
        }
        double total = days * DAILY_RATE;
        return (days >= LONG_RENTAL_MIN_DAYS) ? total * (1.0 - LONG_RENTAL_DISCOUNT) : total;
    }

    /** Calculates total late fees based on overdue days. */
    @Override
    public double calculateLateFee(int daysLate) {
        return (daysLate <= 0) ? 0.0 : daysLate * LATE_FEE_PER_DAY;
    }

    /** Returns the maximum rental duration for regular movies. */
    @Override
    public int getMaxRentalDays() {
        return MAX_RENTAL_DAYS;
    }

    /** Returns the tier label for regular movies. */
    @Override
    public String getTypeName() {
        return "Regular";
    }
}
