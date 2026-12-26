package io.github.powergridapi.api.cable;

final class Checks {
    private Checks() {}

    static void name(String value, String what) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(what + " cannot be blank");
        }
    }

    static void finite(double value, String what) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " must be finite: " + value);
        }
    }

    static void positive(double value, String what) {
        finite(value, what);
        if (value <= 0) {
            throw new IllegalArgumentException(what + " must be greater than zero: " + value);
        }
    }
}