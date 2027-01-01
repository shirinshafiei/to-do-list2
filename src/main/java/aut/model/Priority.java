package aut.model;

public enum Priority {
    LOW, MEDIUM, HIGH;

    public static Priority from(String s) {
        try {
            return valueOf(s.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM or HIGH.");
        }
    }
}
