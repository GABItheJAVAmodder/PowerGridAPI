package io.github.powergridapi.api.cable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * An immutable cable type.
 *
 * @param maxCurrent rated amperes per electrical conductor; 0 if there are none
 * @param thickness  outer diameter in blocks
 * @param maxLength  longest connection in blocks
 */
public record CableDefinition(List<ConductorDefinition> conductors, CableInsulation insulation,
                              CableVisual visual, double maxCurrent, double thickness, double maxLength) {

    public CableDefinition {
        conductors = List.copyOf(conductors);
        Objects.requireNonNull(insulation, "insulation");
        Objects.requireNonNull(visual, "visual");
        Checks.positive(thickness, "Thickness");
        Checks.positive(maxLength, "Maximum length");
        if (conductors.isEmpty()) {
            throw new IllegalArgumentException("A cable needs at least one conductor");
        }
        var ids = new HashSet<String>();
        for (var conductor : conductors) {
            if (!ids.add(conductor.id())) {
                throw new IllegalArgumentException("Duplicate conductor id: " + conductor.id());
            }
        }
        if (conductors.stream().anyMatch(c -> c.kind() == ConductorDefinition.Kind.ELECTRICAL)) {
            Checks.positive(maxCurrent, "Maximum current");
        } else if (maxCurrent != 0) {
            throw new IllegalArgumentException("An optical cable has no current rating");
        }
    }

    public Optional<ConductorDefinition> conductor(String id) {
        return conductors.stream().filter(c -> c.id().equals(id)).findFirst();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<ConductorDefinition> conductors = new ArrayList<>();
        private CableInsulation insulation;
        private CableVisual visual;
        private double maxCurrent;
        private double thickness = 0.125;
        private double maxLength = 32;

        public Builder conductor(ConductorDefinition value) {
            conductors.add(Objects.requireNonNull(value, "conductor"));
            return this;
        }

        public Builder insulation(CableInsulation value) {
            insulation = value;
            return this;
        }

        public Builder visual(CableVisual value) {
            visual = value;
            return this;
        }

        public Builder maxCurrent(double amperes) {
            maxCurrent = amperes;
            return this;
        }

        public Builder thickness(double blocks) {
            thickness = blocks;
            return this;
        }

        public Builder maxLength(double blocks) {
            maxLength = blocks;
            return this;
        }

        public CableDefinition build() {
            return new CableDefinition(conductors, insulation, visual, maxCurrent, thickness, maxLength);
        }
    }
}