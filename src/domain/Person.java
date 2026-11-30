package domain;

import java.io.Serializable;

/** Base abstract class representing a person registered in the store. */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MIN_PHONE_DIGITS = 7;
    private static final int MAX_PHONE_DIGITS = 15;

    private String id;
    private String fullName;
    private String phone;
    private String email;

    /** Creates a person with validated identification and contact details. */
    public Person(String id, String fullName, String phone, String email) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Person ID cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.phone = validatePhone(phone);
        this.email = validateEmail(email);
    }

    /** Returns the person identifier. */
    public String getId() {
        return id;
    }

    /** Returns the person full name. */
    public String getFullName() {
        return fullName;
    }

    /** Returns the validated phone number. */
    public String getPhone() {
        return phone;
    }

    /** Returns the validated email address. */
    public String getEmail() {
        return email;
    }

    /** Updates the phone number after validating digit count and format. */
    public void setPhone(String phone) {
        this.phone = validatePhone(phone);
    }

    /** Updates the email address after validating its basic structure. */
    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    /** Returns the role label of the person in the store. */
    public abstract String getRole();

    /** Returns a formatted string with ID, full name, and role. */
    @Override
    public String toString() {
        return id + " - " + fullName + " (" + getRole() + ")";
    }

    /** Validates that a phone number contains only 7 to 15 numeric digits. */
    private String validatePhone(String candidatePhone) {
        if (candidatePhone == null) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        String trimmed = candidatePhone.trim();
        if (trimmed.length() < MIN_PHONE_DIGITS || trimmed.length() > MAX_PHONE_DIGITS) {
            throw new IllegalArgumentException(
                    "Phone must contain between " + MIN_PHONE_DIGITS + " and " + MAX_PHONE_DIGITS + " digits.");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException("Phone must contain digits only.");
            }
        }
        return trimmed;
    }

    /** Validates that an email is non-blank, space-free, and contains '@'. */
    private String validateEmail(String candidateEmail) {
        String trimmed = (candidateEmail == null) ? "" : candidateEmail.trim();
        int atIndex = trimmed.indexOf('@');
        if (trimmed.isEmpty() || atIndex <= 0 || atIndex == trimmed.length() - 1 || trimmed.contains(" ")) {
            throw new IllegalArgumentException("Email must be valid and contain '@'.");
        }
        return trimmed;
    }
}
