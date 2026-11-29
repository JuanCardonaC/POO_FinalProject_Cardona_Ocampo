package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Movie implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int FIRST_FILM_YEAR = 1888;

    private String id;
    private String title;
    private int releaseYear;
    private int durationMinutes;
    private boolean active;
    private Category category;
    private ArrayList<MovieCopy> copies;

    public Movie(String id, String title, int releaseYear, int durationMinutes, Category category) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Movie ID cannot be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Movie title cannot be empty.");
        }
        if (releaseYear < FIRST_FILM_YEAR) {
            throw new IllegalArgumentException("Release year must be " + FIRST_FILM_YEAR + " or later.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Movie category cannot be null.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.releaseYear = releaseYear;
        this.durationMinutes = durationMinutes;
        this.category = category;
        this.active = true;
        this.copies = new ArrayList<>();
    }

    public MovieCopy addCopy(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Copy code cannot be empty.");
        }
        String trimmedCode = code.trim();
        if (findCopyByCode(trimmedCode) != null) {
            throw new IllegalArgumentException("Copy code already exists for this movie: " + trimmedCode);
        }
        MovieCopy copy = new MovieCopy(trimmedCode, this);
        copies.add(copy);
        return copy;
    }

    public void removeCopy(String code) {
        MovieCopy copy = findCopyByCode(code);
        if (copy == null) {
            throw new IllegalArgumentException("Copy not found in movie " + id + ": " + code);
        }
        if (copy.getStatus() == CopyStatus.RENTED) {
            throw new IllegalStateException("Cannot remove copy " + copy.getCode() + " while it is rented.");
        }
        copies.remove(copy);
    }

    public MovieCopy findCopyByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        String targetCode = code.trim();
        for (MovieCopy copy : copies) {
            if (copy.getCode().equalsIgnoreCase(targetCode)) {
                return copy;
            }
        }
        return null;
    }

    public List<MovieCopy> getAvailableCopies() {
        ArrayList<MovieCopy> available = new ArrayList<>();
        for (MovieCopy copy : copies) {
            if (copy.isAvailable()) {
                available.add(copy);
            }
        }
        return available;
    }

    public boolean isAvailable() {
        return active && !getAvailableCopies().isEmpty();
    }

    public void deactivate() {
        for (MovieCopy copy : copies) {
            if (copy.getStatus() == CopyStatus.RENTED) {
                throw new IllegalStateException(
                        "Cannot deactivate movie " + id + " because copy " + copy.getCode() + " is rented.");
            }
        }
        this.active = false;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public boolean isActive() {
        return active;
    }

    public Category getCategory() {
        return category;
    }

    public List<MovieCopy> getCopies() {
        return new ArrayList<>(copies);
    }

    public abstract double calculateRentalPrice(int days);

    public abstract double calculateLateFee(int daysLate);

    public abstract int getMaxRentalDays();

    public abstract String getTypeName();

    @Override
    public String toString() {
        return id + " - " + title + " (" + releaseYear + ") [" + getTypeName() + "]";
    }
}
