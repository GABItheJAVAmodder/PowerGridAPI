package io.github.powergridapi.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.Consumer;

import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;
import org.patryk3211.powergrid.electricity.sim.AbstractElectricWire;

/**
 * One lumped temperature inside a component, simulated by Power Grid.
 * Create it with {@link CircuitContext#thermalNode(ThermalProperties)}.
 *
 * <p>Configure heat sources and listeners inside {@link Circuit#build}. The object may be
 * kept afterward for reading. It is replaced whenever the board's circuit is rebuilt.</p>
 */
public final class ThermalNode {

    private final CircuitContext owner;
    private final ThermalBuilder builder;
    private final ThermalProperties properties;
    private final List<Consumer<Float>> temperatureListeners = new ArrayList<>();
    private final List<Runnable> overheatListeners = new ArrayList<>();

    private float temperature = Float.NaN;
    private boolean overheated;

    ThermalNode(CircuitContext owner, ThermalBuilder builder, ThermalProperties properties) {
        this.owner = owner;
        this.builder = builder;
        this.properties = properties;

        builder.setThermalMass(properties.thermalMass())
                .setDissipationFactor(properties.dissipation())
                .setOverheatTemperature(properties.maxTemperature())
                .withTemperatureCallback(this::temperatureUpdated)
                .withOverheatCallback(this::overheat);
    }

    /**
     * Heats this node with the electrical power dissipated by a wire created by the same
     * {@link CircuitContext}. A wire can heat only one node, once.
     */
    public ThermalNode heatFrom(AbstractElectricWire wire) {
        owner.claimHeatSource(wire);
        builder.addHeatSource(wire);
        return this;
    }

    /** Called when the temperature (°C) differs from the last value seen. */
    public ThermalNode onTemperatureChange(Consumer<Float> listener) {
        temperatureListeners.add(Objects.requireNonNull(listener, "listener"));
        return this;
    }

    /**
     * Called once per node when Power Grid reports it as overheated. Power Grid has then
     * already removed the node's heat sources from the circuit. It can also be called
     * again for a new node after a saved, overheated board is loaded.
     */
    public ThermalNode onOverheat(Runnable listener) {
        overheatListeners.add(Objects.requireNonNull(listener, "listener"));
        return this;
    }

    /** Last reported temperature in °C; empty until the simulation reports one. */
    public OptionalDouble temperature() {
        return Float.isNaN(temperature) ? OptionalDouble.empty() : OptionalDouble.of(temperature);
    }

    public boolean isOverheated() {
        return overheated;
    }

    public ThermalProperties properties() {
        return properties;
    }

    boolean belongsTo(CircuitContext context) {
        return owner == context;
    }

    private void temperatureUpdated(float value) {
        if (value == temperature) {
            return;
        }
        temperature = value;
        temperatureListeners.forEach(listener -> listener.accept(value));
    }

    private void overheat() {
        if (overheated) {
            return;
        }
        overheated = true;
        overheatListeners.forEach(Runnable::run);
    }
}