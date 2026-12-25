
package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

/**
 * Predefined PCB footprint layouts.
 */
public final class Footprints {

    private Footprints() {}

    /**
     * Creates a dual-inline package.
     * Pins are numbered around the package.
     */
    public static ComponentFootprint dip(int pinsPerSide) {
        if (pinsPerSide < 1 || pinsPerSide > 32) {
            throw new IllegalArgumentException(
                    "DIP pins per side must be between 1 and 32"
            );
        }

        FootprintBuilder builder = new FootprintBuilder(
                pinsPerSide * 2 - 1, 3
        );

        for (int i = 0; i < pinsPerSide; i++) {
            builder.pad(2 * i, 2, i);
            builder.pad(
                    2 * (pinsPerSide - 1 - i),
                    0,
                    pinsPerSide * 2 - 1 - i
            );
        }

        return builder.build();
    }

    /**
     * Creates a horizontal surface-mount package.
     */
    public static ComponentFootprint smdRow(int padCount) {
        if (padCount < 1 || padCount > 128) {
            throw new IllegalArgumentException(
                    "SMD pad count must be between 1 and 128"
            );
        }

        FootprintBuilder builder = new FootprintBuilder(padCount, 1);

        for (int i = 0; i < padCount; i++) {
            builder.pad(i, 0, i);
        }

        return builder.build();
    }

    /**
     * Creates a square or rectangular BGA.
     * Pin numbering starts at the top-left and proceeds row by row.
     */
    public static ComponentFootprint bga(int rows, int columns) {
        if (rows < 2 || rows > 64 ||
                columns < 2 || columns > 64) {
            throw new IllegalArgumentException(
                    "BGA dimensions must be between 2 and 64"
            );
        }

        FootprintBuilder builder = new FootprintBuilder(
                columns * 2 - 1,
                rows * 2 - 1
        );

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int pin = row * columns + column;

                builder.pad(
                        column * 2,
                        row * 2,
                        pin
                );
            }
        }

        return builder.build();
    }
}
