package domain;

import java.io.Serializable;

/**
 * Represents a movie genre or category in the store catalog.
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;

    /**
     * Creates a category with a non-empty identifier and name.
     */
    public Category(String id, String name, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        this.id = id.trim();
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    /**
     * Returns the unique category identifier.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the category name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the category description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the category name after validating it is not empty.
     */
    public void setName(String name) {
        this.name = validateName(name);
    }

    /**
     * Updates the category description.
     */
    public void setDescription(String description) {
        this.description = normalizeDescription(description);
    }

    /**
     * Returns a compact text representation of the category.
     */
    @Override
    public String toString() {
        return id + " - " + name;
    }

    private String validateName(String candidateName) {
        if (candidateName == null || candidateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        return candidateName.trim();
    }

    private String normalizeDescription(String candidateDescription) {
        return (candidateDescription == null) ? "" : candidateDescription.trim();
    }
}
