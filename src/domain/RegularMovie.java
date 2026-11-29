package domain;

public class RegularMovie extends Movie {
    private static final long serialVersionUID = 1L;

    private static final double DAILY_RATE = 4000.0;
    private static final int LONG_RENTAL_MIN_DAYS = 5;
    private static final double LONG_RENTAL_DISCOUNT = 0.15;
    private static final double LATE_FEE_PER_DAY = 2000.0;
    private static final int MAX_RENTAL_DAYS = 7;

    public RegularMovie(String id, String title, int releaseYear, int durationMinutes, Category category) {
        super(id, title, releaseYear, durationMinutes, category);
    }

    @Override
    public double calculateRentalPrice(int days) {
        if (days < 1 || days > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException(
                    "Regular movie rental days must be between 1 and " + MAX_RENTAL_DAYS + ".");
        }
        double total = days * DAILY_RATE;
        if (days >= LONG_RENTAL_MIN_DAYS) {
            total = total * (1.0 - LONG_RENTAL_DISCOUNT);
        }
        return total;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * LATE_FEE_PER_DAY;
    }

    @Override
    public int getMaxRentalDays() {
        return MAX_RENTAL_DAYS;
    }

    @Override
    public String getTypeName() {
        return "Regular";
    }
}
