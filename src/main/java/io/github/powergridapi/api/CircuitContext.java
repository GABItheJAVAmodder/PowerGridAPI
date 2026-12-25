package io.github.powergridapi.api;

import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;
import org.patryk3211.powergrid.electricity.sim.node.IElectricNode;
import org.patryk3211.powergrid.electricity.sim.special.CRSeriesWire;
import org.patryk3211.powergrid.electricity.sim.special.LRSeriesWire;
import org.patryk3211.powergrid.electricity.sim.special.PNJunctionWire;

/** The parts available inside a module. */
public final class CircuitContext {
    private final ComponentCircuitBuilder builder;
    private final ThermalBuilder.IEmitter thermals;

    CircuitContext(ComponentCircuitBuilder builder, ThermalBuilder.IEmitter thermals) {
        this.builder = builder;
        this.thermals = thermals;
    }

    /** The node behind pin number {@code index}, counting from 0. */
    public IElectricNode pin(int index) {
        return builder.terminalNode(index);
    }

    /** A new node hidden inside the module. */
    public IElectricNode node() {
        return builder.addInternalNode();
    }

    /** A resistor that heats up and can burn out above {@code maxWatts}. */
    public void resistor(float ohms, float maxWatts, IElectricNode a, IElectricNode b) {
        var wire = builder.connect(ohms, a, b);
        thermals.builder()
                .setThermalMass(0.05f)
                .setMaxPower(maxWatts, 125f)
                .addHeatSource(wire);
    }

    /** Capacitor in farads. Its charge resets when the board is rebuilt. */
    public void capacitor(float farads, IElectricNode a, IElectricNode b) {
        builder.add(new CRSeriesWire(farads, 0.01f, a, b));
    }

    /** Inductor in henries. Its current resets when the board is rebuilt. */
    public void inductor(float henries, IElectricNode a, IElectricNode b) {
        builder.add(new LRSeriesWire(henries, 0.01f, a, b));
    }

    /** Silicon diode, same model values as Power Grid's own. */
    public void diode(IElectricNode anode, IElectricNode cathode) {
        var junction = new PNJunctionWire(5.47e-9, 0.075f, 22, 1.783, 1000, 1e-6, anode, cathode);
        builder.add(junction);
        thermals.builder()
                .setMaxPower(25, 175)
                .setOverheatTemperature(175)
                .setThermalMass(0.05f)
                .withTemperatureCallback(junction::setTemperatureCelsius)
                .addHeatSource(junction);
    }

    /** An ideal-ratio transformer between two nodes, each referenced to ground. */
    public void transformer(float ratio, IElectricNode primary, IElectricNode secondary) {
        builder.couple(ratio, primary, secondary);
    }
}
