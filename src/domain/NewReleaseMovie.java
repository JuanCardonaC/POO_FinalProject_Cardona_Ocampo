package domain;

/** Represents a new release movie with premium daily rates and shorter loan periods. */
public class NewReleaseMovie extends Movie {
    private static final long serialVersionUID = 1L;
    private static final double DAILY_RATE = 8000.0;
    private static final double LATE_FEE_PER_DAY = 4000.0;
    private static final int MAX_RENTAL_DAYS = 3;

    /** Creates a new release movie title in the catalog. */
    public NewReleaseMovie(String id, String title, int releaseYear, int durationMinutes, Category category) {
        super(id, title, releaseYear, durationMinutes, category);
    }

    /** Calculates rental price at the new release daily rate after validating loan days. */
    @Override
    public double calculateRentalPrice(int days) {
        if (days < 1 || days > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException(
                    "New release rental days must be between 1 and " + MAX_RENTAL_DAYS + ".");
        }
        return days * DAILY_RATE;
    }

    /** Calculates total late fees based on overdue days. */
    @Override
    public double calculateLateFee(int daysLate) {
        return (daysLate <= 0) ? 0.0 : daysLate * LATE_FEE_PER_DAY;
    }

    /** Returns the maximum rental duration for new releases. */
    @Override
    public int getMaxRentalDays() {
        return MAX_RENTAL_DAYS;
    }

    /** Returns the tier label for new release movies. */
    @Override
    public String getTypeName() {
        return "New Release";
    }
}
