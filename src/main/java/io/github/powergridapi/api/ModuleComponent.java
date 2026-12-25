package io.github.powergridapi.api;

import java.util.List;

import com.google.common.collect.ImmutableList;
import org.jetbrains.annotations.NotNull;
import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.components.properties.ComponentProperty;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;

public class ModuleComponent extends Component {
    private final Circuit circuit;
    private final ComponentBehavior behavior;
    private final ImmutableList<ComponentProperty<?>> moduleProperties;

    public ModuleComponent(ComponentFootprint footprint, Circuit circuit) {
        this(footprint, circuit, null, List.of());
    }

    ModuleComponent(ComponentFootprint footprint, Circuit circuit, ComponentBehavior behavior,
                    List<ComponentProperty<?>> properties) {
        super(footprint);
        this.circuit = circuit;
        this.behavior = behavior;
        // The superclass collects properties before our fields exist, so combine them here.
        this.moduleProperties = ImmutableList.<ComponentProperty<?>>builder()
                .addAll(super.getProperties())
                .addAll(properties)
                .build();
    }

    @Override
    public ImmutableList<ComponentProperty<?>> getProperties() {
        // Null only while the superclass constructor runs.
        return moduleProperties == null ? super.getProperties() : moduleProperties;
    }

    @Override
    public void bake(@NotNull PlacedComponent placed, @NotNull ComponentCircuitBuilder builder,
                     @NotNull ThermalBuilder.IEmitter thermals) {
        var context = new CircuitContext(builder, thermals);
        var instance = new ComponentInstance(placed);
        var data = instance.data();
        data.elements.clear();
        data.built = false;
        data.initialized = false;

        if (circuit != null) {
            circuit.build(context);
        }
        if (behavior != null) {
            behavior.build(instance, context);
        }

        data.elements.putAll(context.labels());
        data.built = true;
    }

    @Override
    public boolean tick(@NotNull PlacedComponent placed) {
        if (behavior == null) {
            return false;
        }
        var instance = new ComponentInstance(placed);
        var data = instance.data();
        if (data.built) {
            if (!data.initialized) {
                data.initialized = true;
                behavior.initialize(instance);
            }
            behavior.tick(instance);
        }
        return true;
    }

    @Override
    public void stateUpdated(@NotNull PlacedComponent placed) {
        super.stateUpdated(placed);
        if (behavior != null && placed.customData instanceof InstanceData data && data.built) {
            behavior.stateChanged(new ComponentInstance(placed));
        }
    }
}