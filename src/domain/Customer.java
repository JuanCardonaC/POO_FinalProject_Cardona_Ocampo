package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a store customer who can rent movies and maintains a rental history.
 */
public class Customer extends Person {
    private static final long serialVersionUID = 1L;
    private static final int MAX_ACTIVE_RENTALS = 3;

    private boolean active;
    private ArrayList<Rental> rentalHistory;

    /**
     * Creates an active customer with an empty rental history.
     */
    public Customer(String id, String fullName, String phone, String email) {
        super(id, fullName, phone, email);
        this.active = true;
        this.rentalHistory = new ArrayList<>();
    }

    /**
     * Returns true if the customer is active.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns true if the customer is active and below the active rental limit.
     */
    public boolean canRent() {
        return active && countActiveRentals() < MAX_ACTIVE_RENTALS;
    }

    /**
     * Counts how many rentals in the customer history are currently active.
     */
    public int countActiveRentals() {
        int activeCount = 0;
        for (Rental rental : rentalHistory) {
            if (rental.getStatus() == RentalStatus.ACTIVE) {
                activeCount++;
            }
        }
        return activeCount;
    }

    /**
     * Returns true if the customer has at least one active rental.
     */
    public boolean hasActiveRentals() {
        return countActiveRentals() > 0;
    }

    /**
     * Appends a rental to the customer rental history.
     */
    public void addRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null.");
        }
        rentalHistory.add(rental);
    }

    /**
     * Returns distinct categories rented by this customer, ordered from most to least rented.
     * Cancelled rentals are excluded.
     */
    public List<Category> getRentedCategories() {
        ArrayList<Category> categories = new ArrayList<>();
        ArrayList<Integer> counts = new ArrayList<>();

        for (Rental rental : rentalHistory) {
            if (rental.getStatus() == RentalStatus.CANCELLED) {
                continue;
            }
            for (RentalItem item : rental.getItems()) {
                Category category = item.getMovie().getCategory();
                int index = findCategoryIndex(categories, category.getId());
                if (index >= 0) {
                    counts.set(index, counts.get(index) + 1);
                } else {
                    categories.add(category);
                    counts.add(1);
                }
            }
        }

        sortCategoriesByCountDescending(categories, counts);
        return categories;
    }

    /**
     * Deactivates the customer if there are no active rentals.
     */
    public void deactivate() {
        if (hasActiveRentals()) {
            throw new IllegalStateException("Cannot deactivate customer with active rentals.");
        }
        this.active = false;
    }

    /**
     * Returns a defensive copy of the customer rental history.
     */
    public List<Rental> getRentalHistory() {
        return new ArrayList<>(rentalHistory);
    }

    /**
     * Returns the role name for customers.
     */
    @Override
    public String getRole() {
        return "Customer";
    }

    private int findCategoryIndex(ArrayList<Category> categories, String categoryId) {
        for (int index = 0; index < categories.size(); index++) {
            if (categories.get(index).getId().equalsIgnoreCase(categoryId)) {
                return index;
            }
        }
        return -1;
    }

    private void sortCategoriesByCountDescending(ArrayList<Category> categories, ArrayList<Integer> counts) {
        for (int outer = 0; outer < categories.size() - 1; outer++) {
            int maxIndex = outer;
            for (int inner = outer + 1; inner < categories.size(); inner++) {
                if (counts.get(inner) > counts.get(maxIndex)) {
                    maxIndex = inner;
                }
            }
            if (maxIndex != outer) {
                Category tempCategory = categories.get(outer);
                categories.set(outer, categories.get(maxIndex));
                categories.set(maxIndex, tempCategory);

                int tempCount = counts.get(outer);
                counts.set(outer, counts.get(maxIndex));
                counts.set(maxIndex, tempCount);
            }
        }
    }
}
