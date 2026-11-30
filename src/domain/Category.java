package domain;

import java.io.Serializable;

/** Represents a film genre or category used to classify movies. */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;

    /** Creates a validated movie category with an identifier, name, and description. */
    public Category(String id, String name, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        this.id = id.trim();
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    /** Returns the category identifier. */
    public String getId() {
        return id;
    }

    /** Returns the category name. */
    public String getName() {
        return name;
    }

    /** Returns the category description. */
    public String getDescription() {
        return description;
    }

    /** Updates the category name after validating it is not blank. */
    public void setName(String name) {
        this.name = validateName(name);
    }

    /** Updates and normalizes the category description. */
    public void setDescription(String description) {
        this.description = normalizeDescription(description);
    }

    /** Returns a compact summary containing the category ID and name. */
    @Override
    public String toString() {
        return id + " - " + name;
    }

    /** Validates that a category name is non-null and non-blank. */
    private String validateName(String candidateName) {
        if (candidateName == null || candidateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        return candidateName.trim();
    }

    /** Normalizes a nullable description string to a trimmed value. */
    private String normalizeDescription(String candidateDescription) {
        return (candidateDescription == null) ? "" : candidateDescription.trim();
    }
}
