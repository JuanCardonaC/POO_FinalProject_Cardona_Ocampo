package domain;

import java.util.ArrayList;
import java.util.List;

public class Customer extends Person {
    private static final long serialVersionUID = 1L;
    private static final int MAX_ACTIVE_RENTALS = 3;

    private boolean active;
    private ArrayList<Rental> rentalHistory;

    public Customer(String id, String fullName, String phone, String email) {
        super(id, fullName, phone, email);
        this.active = true;
        this.rentalHistory = new ArrayList<>();
    }

    public boolean isActive() {
        return active;
    }

    public boolean canRent() {
        return active && countActiveRentals() < MAX_ACTIVE_RENTALS;
    }

    public int countActiveRentals() {
        int activeCount = 0;
        for (Rental rental : rentalHistory) {
            if (rental.getStatus() == RentalStatus.ACTIVE) {
                activeCount++;
            }
        }
        return activeCount;
    }

    public boolean hasActiveRentals() {
        return countActiveRentals() > 0;
    }

    public void addRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null.");
        }
        rentalHistory.add(rental);
    }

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

    public void deactivate() {
        if (hasActiveRentals()) {
            throw new IllegalStateException("Cannot deactivate customer with active rentals.");
        }
        this.active = false;
    }

    public List<Rental> getRentalHistory() {
        return new ArrayList<>(rentalHistory);
    }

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
