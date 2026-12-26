package io.github.powergridapi.api.cable;

import java.util.Objects;

/**
 * One individually addressable conductor.
 *
 * @param id           unique within its cable
 * @param color        ARGB; alpha below 255 is translucent
 * @param material     null for optical conductors
 * @param crossSection electrical area in square millimetres; 0 for optical conductors
 * @param x            offset from the cable center in pixels (1/16 block), for rendering
 * @param y            offset from the cable center in pixels, for rendering
 */
public record ConductorDefinition(String id, Kind kind, int color, ConductorMaterial material,
                                  double crossSection, double x, double y) {

    public enum Kind {
        ELECTRICAL,
        /** Not part of the electrical simulation. The consuming mod decides what it carries. */
        OPTICAL
    }

    public ConductorDefinition {
        Checks.name(id, "Conductor id");
        Objects.requireNonNull(kind, "kind");
        Checks.finite(x, "x");
        Checks.finite(y, "y");
        if (kind == Kind.ELECTRICAL) {
            Objects.requireNonNull(material, "material");
            Checks.positive(crossSection, "Cross section");
        } else if (material != null || crossSection != 0) {
            throw new IllegalArgumentException("Optical conductors have no material or cross section");
        }
    }

    public static ConductorDefinition electrical(String id, int color, ConductorMaterial material,
                                                 double crossSection) {
        return new ConductorDefinition(id, Kind.ELECTRICAL, color, material, crossSection, 0, 0);
    }

    public static ConductorDefinition optical(String id, int color) {
        return new ConductorDefinition(id, Kind.OPTICAL, color, null, 0, 0, 0);
    }

    public ConductorDefinition at(double newX, double newY) {
        return new ConductorDefinition(id, kind, color, material, crossSection, newX, newY);
    }

    /**
     * Resistance in ohms of this conductor over {@code metres} (1 block = 1 metre) at
     * {@code celsius}, using the linear temperature model.
     */
    public double resistance(double metres, double celsius) {
        if (kind != Kind.ELECTRICAL) {
            throw new IllegalStateException("Optical conductor has no resistance: " + id);
        }
        Checks.positive(metres, "Length");
        Checks.finite(celsius, "Temperature");
        double factor = 1 + material.temperatureCoefficient() * (celsius - 20);
        Checks.positive(factor, "Temperature factor");
        return material.resistivity() * metres / (crossSection * 1e-6) * factor;
    }
}