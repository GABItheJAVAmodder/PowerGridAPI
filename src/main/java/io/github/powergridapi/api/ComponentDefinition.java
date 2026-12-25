package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.patryk3211.powergrid.circuits.components.properties.ComponentProperty;

public final class ComponentDefinition {

    private final ComponentFootprint footprint;
    private final Circuit circuit;

    private final ComponentBehavior behavior;
    private final List<ComponentProperty<?>> properties;

    private ComponentDefinition(Builder builder) {
        this.footprint = builder.footprint;
        this.circuit = builder.circuit;
        this.behavior = builder.behavior;
        this.properties = List.copyOf(builder.properties);
    }

    public ComponentFootprint footprint() {
        return footprint;
    }

    public Circuit circuit() {
        return circuit;
    }

    /** Null if the definition has none. */
    public ComponentBehavior behavior() {
        return behavior;
    }

    public List<ComponentProperty<?>> properties() {
        return properties;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private ComponentFootprint footprint;
        private Circuit circuit;
        private ComponentBehavior behavior;
        private final List<ComponentProperty<?>> properties = new ArrayList<>();

        public Builder behavior(ComponentBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        /** Adds a saved, editable Power Grid property. */
        public Builder property(ComponentProperty<?> property) {
            Objects.requireNonNull(property, "property");
            if (properties.stream().anyMatch(other -> other.id().equals(property.id()))) {
                throw new IllegalArgumentException("Duplicate property: " + property.id());
            }
            properties.add(property);
            return this;
        }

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

            if (circuit == null && behavior == null) {
                throw new IllegalStateException("A component circuit or behavior is required");
            }

            return new ComponentDefinition(this);
        }
    }
}