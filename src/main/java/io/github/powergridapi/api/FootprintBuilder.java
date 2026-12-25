
package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * General-purpose PCB footprint builder.
 */
public final class FootprintBuilder {

    private final int width;
    private final int height;

    private final List<Pad> pads = new ArrayList<>();
    private final Set<Long> occupiedPositions = new HashSet<>();
    private final Set<Integer> usedPins = new HashSet<>();

    public FootprintBuilder(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException(
                    "Footprint dimensions must be positive"
            );
        }

        this.width = width;
        this.height = height;
    }

    /**
     * Adds a pad at a grid position.
     * Pin numbers are zero-based.
     */
    public FootprintBuilder pad(int x, int y, int pin) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IllegalArgumentException(
                    "Pad position is outside the footprint"
            );
        }

        if (pin < 0) {
            throw new IllegalArgumentException(
                    "Pin number cannot be negative"
            );
        }

        long position = ((long) x << 32) | (y & 0xffffffffL);

        if (!occupiedPositions.add(position)) {
            throw new IllegalArgumentException(
                    "A pad already occupies position " + x + ", " + y
            );
        }

        if (!usedPins.add(pin)) {
            occupiedPositions.remove(position);

            throw new IllegalArgumentException(
                    "Duplicate pin number: " + pin
            );
        }

        pads.add(new Pad(x, y, pin));

        return this;
    }

    /**
     * Builds the Power Grid component footprint.
     */
    public ComponentFootprint build() {
        if (pads.isEmpty()) {
            throw new IllegalStateException(
                    "A footprint must contain at least one pad"
            );
        }

        ComponentFootprint.Builder builder =
                new ComponentFootprint.Builder(width, height);

        for (Pad pad : pads) {
            builder.addPad(pad.x(), pad.y(), pad.pin());
        }

        return builder.withOutline().build();
    }

    private record Pad(int x, int y, int pin) {}
}
