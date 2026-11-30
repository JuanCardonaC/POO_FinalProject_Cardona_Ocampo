package domain;

import java.io.Serializable;

/** Represents an individual physical copy of a movie in store inventory. */
public class MovieCopy implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private Movie movie;
    private CopyStatus status;

    /** Creates an available physical copy belonging to a movie. */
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

    /** Returns the unique copy code. */
    public String getCode() {
        return code;
    }

    /** Returns the movie title associated with this copy. */
    public Movie getMovie() {
        return movie;
    }

    /** Returns the current inventory status of this copy. */
    public CopyStatus getStatus() {
        return status;
    }

    /** Checks whether the copy is currently available for rent. */
    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    /** Transitions an available copy to rented status. */
    public void markAsRented() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Copy " + code + " is not available to rent.");
        }
        this.status = CopyStatus.RENTED;
    }

    /** Transitions a rented copy back to available status upon return. */
    public void markAsReturned() {
        if (status != CopyStatus.RENTED) {
            throw new IllegalStateException("Copy " + code + " is not currently rented.");
        }
        this.status = CopyStatus.AVAILABLE;
    }

    /** Marks an available copy as damaged so it cannot be rented. */
    public void markAsDamaged() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Only available copies can be marked as damaged.");
        }
        this.status = CopyStatus.DAMAGED;
    }

    /** Retires a non-rented copy permanently from circulation. */
    public void retire() {
        if (status == CopyStatus.RENTED) {
            throw new IllegalStateException("Cannot retire copy " + code + " while it is rented.");
        }
        this.status = CopyStatus.RETIRED;
    }

    /** Returns a summary showing copy code, status, and movie title. */
    @Override
    public String toString() {
        return code + " [" + status + "] - " + movie.getTitle();
    }
}
