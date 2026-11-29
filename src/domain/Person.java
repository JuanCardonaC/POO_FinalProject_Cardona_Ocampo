package domain;

import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MIN_PHONE_DIGITS = 7;
    private static final int MAX_PHONE_DIGITS = 15;

    private String id;
    private String fullName;
    private String phone;
    private String email;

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

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public void setPhone(String phone) {
        this.phone = validatePhone(phone);
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return id + " - " + fullName + " (" + getRole() + ")";
    }

    private String validatePhone(String candidatePhone) {
        if (candidatePhone == null) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        String trimmedPhone = candidatePhone.trim();
        if (trimmedPhone.length() < MIN_PHONE_DIGITS || trimmedPhone.length() > MAX_PHONE_DIGITS) {
            throw new IllegalArgumentException(
                    "Phone must contain between " + MIN_PHONE_DIGITS + " and " + MAX_PHONE_DIGITS + " digits.");
        }
        for (int index = 0; index < trimmedPhone.length(); index++) {
            if (!Character.isDigit(trimmedPhone.charAt(index))) {
                throw new IllegalArgumentException("Phone must contain digits only.");
            }
        }
        return trimmedPhone;
    }

    private String validateEmail(String candidateEmail) {
        if (candidateEmail == null || candidateEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        String trimmedEmail = candidateEmail.trim();
        int atIndex = trimmedEmail.indexOf('@');
        if (atIndex <= 0 || atIndex == trimmedEmail.length() - 1 || trimmedEmail.contains(" ")) {
            throw new IllegalArgumentException("Email must be valid and contain '@'.");
        }
        return trimmedEmail;
    }
}
