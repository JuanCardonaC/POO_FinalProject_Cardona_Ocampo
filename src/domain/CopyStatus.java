package domain;

/**
 * Possible lifecycle states of a physical movie copy.
 */
public enum CopyStatus {
    AVAILABLE,
    RENTED,
    DAMAGED,
    RETIRED
}
