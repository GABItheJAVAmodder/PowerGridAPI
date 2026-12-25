package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

public final class Footprints {
    private Footprints() {}

    /** Chip with two rows of pins, numbered like a real DIP package. 1 to 8 pins per side. */
    public static ComponentFootprint dip(int pinsPerSide) {
        if (pinsPerSide < 1 || pinsPerSide > 8)
            throw new IllegalArgumentException("pinsPerSide must be 1..8");
        var builder = new ComponentFootprint.Builder(2 * pinsPerSide - 1, 3);
        for (int i = 0; i < pinsPerSide; i++) {
            builder.addPad(2 * i, 2, i);                        // bottom row, left to right
            builder.addPad(2 * i, 0, 2 * pinsPerSide - 1 - i);  // top row, right to left
        }
        return builder.withOutline().build();
    }

    /** Small two-pad part (SMD style), 2x1 cells. */
    public static ComponentFootprint chip() {
        return new ComponentFootprint.Builder(2, 1).addPad(0, 0, 0).addPad(1, 0, 1).withOutline().build();
    }

    /**
     * Ball grid array, 2 to 8 balls per side, one free cell between balls for traces.
     * Pins count left to right, then row by row.
     */
    public static ComponentFootprint bga(int side) {
        if (side < 2 || side > 8)
            throw new IllegalArgumentException("side must be 2..8");
        var builder = new ComponentFootprint.Builder(2 * side - 1, 2 * side - 1);
        for (int row = 0; row < side; row++)
            for (int col = 0; col < side; col++)
                builder.addPad(2 * col, 2 * row, row * side + col);
        return builder.withOutline().build();
    }
}
