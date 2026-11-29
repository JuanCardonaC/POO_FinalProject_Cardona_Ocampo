package domain;

import java.io.Serializable;

public class MovieCopy implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private Movie movie;
    private CopyStatus status;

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

    public String getCode() {
        return code;
    }

    public Movie getMovie() {
        return movie;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public void markAsRented() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Copy " + code + " is not available to rent.");
        }
        this.status = CopyStatus.RENTED;
    }

    public void markAsReturned() {
        if (status != CopyStatus.RENTED) {
            throw new IllegalStateException("Copy " + code + " is not currently rented.");
        }
        this.status = CopyStatus.AVAILABLE;
    }

    public void markAsDamaged() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("Only available copies can be marked as damaged.");
        }
        this.status = CopyStatus.DAMAGED;
    }

    public void retire() {
        if (status == CopyStatus.RENTED) {
            throw new IllegalStateException("Cannot retire copy " + code + " while it is rented.");
        }
        this.status = CopyStatus.RETIRED;
    }

    @Override
    public String toString() {
        return code + " [" + status + "] - " + movie.getTitle();
    }
}
