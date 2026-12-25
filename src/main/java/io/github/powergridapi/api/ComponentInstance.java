package io.github.powergridapi.api;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity;
import org.patryk3211.powergrid.circuits.components.properties.ComponentProperty;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.patryk3211.powergrid.electricity.sim.AbstractElectricWire;
import org.patryk3211.powergrid.electricity.sim.node.ElectricNode;

/** One placed component. A lightweight view over Power Grid's {@link PlacedComponent}. */
public final class ComponentInstance {

    private final PlacedComponent placed;

    ComponentInstance(PlacedComponent placed) {
        this.placed = Objects.requireNonNull(placed, "placed");
    }

    /** The upstream object, for features this API does not wrap. */
    public PlacedComponent placed() {
        return placed;
    }

    public UUID id() {
        return placed.getUUID();
    }

    /** Null until the board has attached the component to a level. */
    public BlockPos pos() {
        return placed.getPos();
    }

    /** Empty until the board has attached the component to a level. */
    public Optional<Level> level() {
        return placed.getPos() == null ? Optional.empty() : Optional.ofNullable(placed.getWorld());
    }

    /** True if Power Grid has destroyed the component, for example by overheating. */
    public boolean isDestroyed() {
        return placed.destroyed;
    }

    /**
     * Whether the component is still on a loaded board. False after the board or component
     * is removed, and also while its chunk is unloaded. Power Grid has no removal callback,
     * so poll this to release resources that you hold outside the component.
     */
    public boolean isInstalled() {
        var level = level().orElse(null);
        if (level == null || !level.isLoaded(pos())) {
            return false;
        }
        if (!(level.getBlockEntity(pos()) instanceof CircuitBoardBlockEntity board)
                || board.isRemoved() || board.getBaked() == null) {
            return false;
        }
        return board.getBaked().tickedComponents.stream()
                .anyMatch(other -> other.getUUID().equals(id()));
    }

    public <T> T get(ComponentProperty<T> property) {
        return placed.get(property);
    }

    /**
     * Changes a saved property, limited to the property's range. If the value changed, this
     * runs {@link ComponentBehavior#stateChanged} and, on the server, syncs clients.
     * The component must be attached to a level.
     */
    public <T> void set(ComponentProperty<T> property, T value) {
        Objects.requireNonNull(property, "property");
        Objects.requireNonNull(value, "value");
        if (value instanceof Float number && !Float.isFinite(number)) {
            throw new IllegalArgumentException("Value must be finite: " + number);
        }
        var level = level().orElseThrow(() -> new IllegalStateException(
                "Component is not attached to a level"));
        var registries = level.registryAccess();
        // Upstream set() skips range limits. Reading a written value applies them.
        T limited = property.read(registries, property.write(registries, value));
        if (Objects.equals(placed.get(property), limited)) {
            return;
        }
        placed.set(property, limited);
        placed.stateUpdated();
        placed.notifyClients(property);
    }

    /** Runtime data for this component. It is not saved, and reloading the board resets it. */
    public <T> T state(Class<T> type, Supplier<? extends T> factory) {
        return type.cast(data().state.computeIfAbsent(type, key -> factory.get()));
    }

    /** An element named with {@link CircuitContext#label} during the latest build. */
    public <T> Optional<T> element(String name, Class<T> type) {
        var element = data().elements.get(name);
        return type.isInstance(element) ? Optional.of(type.cast(element)) : Optional.empty();
    }

    /** Current in amperes through a labeled wire. Empty if not simulated. */
    public OptionalDouble current(String wire) {
        return measure(wire, AbstractElectricWire::current);
    }

    /** Potential difference in volts across a labeled wire. Empty if not simulated. */
    public OptionalDouble voltageAcross(String wire) {
        return measure(wire, AbstractElectricWire::potentialDifference);
    }

    /** Power in watts of a labeled wire. Empty if not simulated. */
    public OptionalDouble power(String wire) {
        return measure(wire, AbstractElectricWire::power);
    }

    /** Voltage in volts of a labeled electrical node. Empty if not simulated. */
    public OptionalDouble voltage(String node) {
        return element(node, ElectricNode.class)
                .filter(n -> n.getNetwork() != null && n.getNetwork().isConverged())
                .map(n -> OptionalDouble.of(n.getVoltage()))
                .orElse(OptionalDouble.empty());
    }

    private OptionalDouble measure(String name, ToDoubleFunction<AbstractElectricWire> value) {
        return element(name, AbstractElectricWire.class)
                .filter(AbstractElectricWire::isConverged)
                .map(wire -> OptionalDouble.of(value.applyAsDouble(wire)))
                .orElse(OptionalDouble.empty());
    }

    InstanceData data() {
        if (placed.customData instanceof InstanceData data) {
            return data;
        }
        var data = new InstanceData();
        placed.customData = data;
        return data;
    }
}