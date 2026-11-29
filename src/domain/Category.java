package domain;

import java.io.Serializable;

public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;

    public Category(String id, String name, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        this.id = id.trim();
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setDescription(String description) {
        this.description = normalizeDescription(description);
    }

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
