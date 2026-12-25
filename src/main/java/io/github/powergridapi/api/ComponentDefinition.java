
package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

import java.util.Objects;

public final class ComponentDefinition {

    private final ComponentFootprint footprint;
    private final Circuit circuit;

    private ComponentDefinition(ComponentFootprint footprint, Circuit circuit) {
        this.footprint = Objects.requireNonNull(footprint, "footprint");
        this.circuit = Objects.requireNonNull(circuit, "circuit");
    }

    public ComponentFootprint footprint() {
        return footprint;
    }

    public Circuit circuit() {
        return circuit;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private ComponentFootprint footprint;
        private Circuit circuit;

        public Builder footprint(ComponentFootprint footprint) {
            this.footprint = Objects.requireNonNull(footprint, "footprint");
            return this;
        }

        public Builder circuit(Circuit circuit) {
            this.circuit = Objects.requireNonNull(circuit, "circuit");
            return this;
        }

        public ComponentDefinition build() {
            if (footprint == null) {
                throw new IllegalStateException("Component footprint is required");
            }

            if (circuit == null) {
                throw new IllegalStateException("Component circuit is required");
            }

            return new ComponentDefinition(footprint, circuit);
        }
    }
}
