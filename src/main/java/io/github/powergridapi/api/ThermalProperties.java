package io.github.powergridapi.api;

/**
 * Immutable description of a thermal node, matching what Power Grid can simulate.
 *
 * <ul>
 *   <li>thermal mass (heat capacity), in joules per degree Celsius</li>
 *   <li>dissipation to the surrounding air, in watts per degree Celsius</li>
 *   <li>maximum temperature, in degrees Celsius</li>
 * </ul>
 */
public final class ThermalProperties {

    /** Power Grid's default overheat temperature. */
    public static final float DEFAULT_MAX_TEMPERATURE = 175f;

    /** Reference temperature Power Grid uses to turn rated power into dissipation. */
    public static final float REFERENCE_TEMPERATURE = 22f;

    private final float thermalMass;
    private final float dissipation;
    private final float maxTemperature;

    private ThermalProperties(float thermalMass, float dissipation, float maxTemperature) {
        this.thermalMass = thermalMass;
        this.dissipation = dissipation;
        this.maxTemperature = maxTemperature;
    }

    public static Builder builder() {
        return new Builder();
    }

    public float thermalMass() {
        return thermalMass;
    }

    /** Total dissipation, including any heat sinks. */
    public float dissipation() {
        return dissipation;
    }

    public float maxTemperature() {
        return maxTemperature;
    }

    public static final class Builder {

        private Float thermalMass;
        private Float dissipation;
        private float heatSinks;
        private float maxTemperature = DEFAULT_MAX_TEMPERATURE;

        private Builder() {}

        /** Required. Heat capacity in J/°C. */
        public Builder thermalMass(float joulesPerDegree) {
            requireFinite(joulesPerDegree, "Thermal mass");
            if (joulesPerDegree <= 0f) {
                throw new IllegalArgumentException("Thermal mass must be greater than zero");
            }
            this.thermalMass = joulesPerDegree;
            return this;
        }

        /** Sets the base heat transfer to the air in W/°C. */
        public Builder dissipation(float wattsPerDegree) {
            requireFinite(wattsPerDegree, "Dissipation");
            if (wattsPerDegree < 0f) {
                throw new IllegalArgumentException("Dissipation cannot be negative");
            }
            requireNoDissipation();
            this.dissipation = wattsPerDegree;
            return this;
        }

        /**
         * Sets the base dissipation so that {@code watts} of steady heating settles at
         * {@code atTemperature} when the air is at {@link #REFERENCE_TEMPERATURE}.
         */
        public Builder ratedPower(float watts, float atTemperature) {
            requireFinite(watts, "Rated power");
            requireFinite(atTemperature, "Rated temperature");
            if (watts <= 0f) {
                throw new IllegalArgumentException("Rated power must be greater than zero");
            }
            if (atTemperature <= REFERENCE_TEMPERATURE) {
                throw new IllegalArgumentException(
                        "Rated temperature must be above " + REFERENCE_TEMPERATURE);
            }
            requireNoDissipation();
            this.dissipation = watts / (atTemperature - REFERENCE_TEMPERATURE);
            return this;
        }

        /** Adds a passive heat sink, in W/°C. May be called more than once. */
        public Builder heatSink(float wattsPerDegree) {
            requireFinite(wattsPerDegree, "Heat sink");
            if (wattsPerDegree <= 0f) {
                throw new IllegalArgumentException("Heat sink must be greater than zero");
            }
            this.heatSinks += wattsPerDegree;
            return this;
        }

        public Builder maxTemperature(float celsius) {
            requireFinite(celsius, "Maximum temperature");
            if (celsius <= REFERENCE_TEMPERATURE) {
                throw new IllegalArgumentException(
                        "Maximum temperature must be above " + REFERENCE_TEMPERATURE);
            }
            this.maxTemperature = celsius;
            return this;
        }

        public ThermalProperties build() {
            if (thermalMass == null) {
                throw new IllegalStateException("Thermal mass is required");
            }
            if (dissipation == null) {
                throw new IllegalStateException("Call dissipation(...) or ratedPower(...)");
            }
            float total = dissipation + heatSinks;
            requireFinite(total, "Total dissipation");
            return new ThermalProperties(thermalMass, total, maxTemperature);
        }

        private void requireNoDissipation() {
            if (dissipation != null) {
                throw new IllegalStateException("Base dissipation is already set");
            }
        }

        private static void requireFinite(float value, String name) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(name + " must be finite: " + value);
            }
        }
    }
}