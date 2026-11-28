package domain;

import java.io.Serializable;

/**
 * Represents a physical copy of a movie that can be rented individually.
 */
public class MovieCopy implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private Movie movie;
    private CopyStatus status;

    /**
     * Creates an available physical copy belonging to the given movie.
     */
    public MovieCopy(String code, Movie movie) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Copy code cannot be empty.");
        }
        if (movie == null) {
            throw new IllegalArgumentException("Copy must belong to a movie.");
        }
        this.code = code.trim();
        this.movie = movie;
        this.status = CopyStatus.AVAILABLE;
    }

    /**
     * Returns the copy code.
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the movie associated with this copy.
     */
    public Movie getMovie() {
        return movie;
    }

    /**
     * Returns the current status of this copy.
     */
    public CopyStatus getStatus() {
        return status;
    }

    /**
     * Returns true if this copy is currently available for rent.
     */
    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    /**
     * Marks an available copy as rented.
     */
    public void markAsRented() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Copy " + code + " is not available to rent.");
        }
        this.status = CopyStatus.RENTED;
    }

    /**
     * Marks a rented copy as returned and available again.
     */
    public void markAsReturned() {
        if (status != CopyStatus.RENTED) {
            throw new IllegalStateException("Copy " + code + " is not currently rented.");
        }
        this.status = CopyStatus.AVAILABLE;
    }

    /**
     * Marks an available copy as damaged.
     */
    public void markAsDamaged() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Only available copies can be marked as damaged.");
        }
        this.status = CopyStatus.DAMAGED;
    }

    /**
     * Retires a copy permanently unless it is currently rented.
     */
    public void retire() {
        if (status == CopyStatus.RENTED) {
            throw new IllegalStateException("Cannot retire copy " + code + " while it is rented.");
        }
        this.status = CopyStatus.RETIRED;
    }

    /**
     * Returns a compact text representation of the copy.
     */
    @Override
    public String toString() {
        return code + " [" + status + "] - " + movie.getTitle();
    }
}
