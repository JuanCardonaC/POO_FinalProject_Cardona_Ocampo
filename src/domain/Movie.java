package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class representing a movie title in the catalog and its physical copies.
 */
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

    /**
     * Creates an active movie belonging to a category with an empty copy list.
     */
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

    /**
     * Creates and adds a new physical copy with a unique code within this movie.
     */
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

    /**
     * Removes a copy from this movie if it is not currently rented.
     */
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

    /**
     * Finds a copy of this movie by code, or returns null if not found.
     */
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

    /**
     * Returns a list containing all copies currently available for rent.
     */
    public List<MovieCopy> getAvailableCopies() {
        ArrayList<MovieCopy> available = new ArrayList<>();
        for (MovieCopy copy : copies) {
            if (copy.isAvailable()) {
                available.add(copy);
            }
        }
        return available;
    }

    /**
     * Returns true if the movie is active and has at least one available copy.
     */
    public boolean isAvailable() {
        return active && !getAvailableCopies().isEmpty();
    }

    /**
     * Deactivates the movie if none of its copies are currently rented.
     */
    public void deactivate() {
        for (MovieCopy copy : copies) {
            if (copy.getStatus() == CopyStatus.RENTED) {
                throw new IllegalStateException(
                        "Cannot deactivate movie " + id + " because copy " + copy.getCode() + " is rented.");
            }
        }
        this.active = false;
    }

    /**
     * Reassigns the movie to a different category.
     */
    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        this.category = category;
    }

    /**
     * Returns the unique movie identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the movie title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the movie release year.
     */
    public int getReleaseYear() {
        return releaseYear;
    }

    /**
     * Returns the movie duration in minutes.
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns true if the movie is active in the catalog.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns the category assigned to this movie.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns a defensive copy of all physical copies belonging to this movie.
     */
    public List<MovieCopy> getCopies() {
        return new ArrayList<>(copies);
    }

    /**
     * Calculates the rental price for the specified number of days.
     */
    public abstract double calculateRentalPrice(int days);

    /**
     * Calculates the late fee for the specified number of overdue days.
     */
    public abstract double calculateLateFee(int daysLate);

    /**
     * Returns the maximum number of days this movie type can be rented.
     */
    public abstract int getMaxRentalDays();

    /**
     * Returns the display name of this movie type.
     */
    public abstract String getTypeName();

    /**
     * Returns a compact text representation of the movie.
     */
    @Override
    public String toString() {
        return id + " - " + title + " (" + releaseYear + ") [" + getTypeName() + "]";
    }
}
