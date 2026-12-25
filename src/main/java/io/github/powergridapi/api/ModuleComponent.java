package io.github.powergridapi.api;

import org.jetbrains.annotations.NotNull;
import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;

public class ModuleComponent extends Component {
    private final Circuit circuit;

    public ModuleComponent(ComponentFootprint footprint, Circuit circuit) {
        super(footprint);
        this.circuit = circuit;
    }

    @Override
    public void bake(@NotNull PlacedComponent placed, @NotNull ComponentCircuitBuilder builder,
                     @NotNull ThermalBuilder.IEmitter thermals) {
        circuit.build(new CircuitContext(builder, thermals));
    }
}
