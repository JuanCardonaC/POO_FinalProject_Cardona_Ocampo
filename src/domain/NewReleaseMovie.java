package domain;

/**
 * Movie subtype for new releases with higher daily rates and shorter rental limits.
 */
public class NewReleaseMovie extends Movie {
    private static final long serialVersionUID = 1L;

    private static final double DAILY_RATE = 8000.0;
    private static final double LATE_FEE_PER_DAY = 4000.0;
    private static final int MAX_RENTAL_DAYS = 3;

    /**
     * Creates a new-release movie in the given category.
     */
    public NewReleaseMovie(String id, String title, int releaseYear, int durationMinutes, Category category) {
        super(id, title, releaseYear, durationMinutes, category);
    }

    /**
     * Calculates the rental price for a valid number of days.
     */
    @Override
    public double calculateRentalPrice(int days) {
        if (days < 1 || days > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException(
                    "New release rental days must be between 1 and " + MAX_RENTAL_DAYS + ".");
        }
        return days * DAILY_RATE;
    }

    /**
     * Calculates the late fee for overdue days, returning zero if not late.
     */
    @Override
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * LATE_FEE_PER_DAY;
    }

    /**
     * Returns the maximum allowed rental duration in days.
     */
    @Override
    public int getMaxRentalDays() {
        return MAX_RENTAL_DAYS;
    }

    /**
     * Returns the movie type display label.
     */
    @Override
    public String getTypeName() {
        return "New Release";
    }
}
