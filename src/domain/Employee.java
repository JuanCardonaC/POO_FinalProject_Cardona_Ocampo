package domain;

/** Represents a store employee authorized to register rental operations. */
public class Employee extends Person {
    private static final long serialVersionUID = 1L;

    private String position;
    private boolean active;

    /** Creates an active employee with the specified job position. */
    public Employee(String id, String fullName, String phone, String email, String position) {
        super(id, fullName, phone, email);
        this.position = validatePosition(position);
        this.active = true;
    }

    /** Returns the employee job position. */
    public String getPosition() {
        return position;
    }

    /** Indicates whether the employee is currently active. */
    public boolean isActive() {
        return active;
    }

    /** Updates the employee job position after validating it is not blank. */
    public void setPosition(String position) {
        this.position = validatePosition(position);
    }

    /** Deactivates the employee while keeping historical traceability. */
    public void deactivate() {
        this.active = false;
    }

    /** Returns the role name for an employee. */
    @Override
    public String getRole() {
        return "Employee";
    }

    /** Validates that the job position is not null or blank. */
    private String validatePosition(String candidatePosition) {
        if (candidatePosition == null || candidatePosition.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee position cannot be empty.");
        }
        return candidatePosition.trim();
    }
}
