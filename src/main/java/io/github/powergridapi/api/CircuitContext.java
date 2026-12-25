
package io.github.powergridapi.api;

import java.util.Objects;

import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;
import org.patryk3211.powergrid.electricity.sim.ElectricWire;
import org.patryk3211.powergrid.electricity.sim.SwitchedWire;
import org.patryk3211.powergrid.electricity.sim.node.CurrentSourceNode;
import org.patryk3211.powergrid.electricity.sim.node.IElectricNode;
import org.patryk3211.powergrid.electricity.sim.node.VoltageSourceCoupling;
import org.patryk3211.powergrid.electricity.sim.node.TransformerCoupling;
import org.patryk3211.powergrid.electricity.sim.special.CRSeriesWire;
import org.patryk3211.powergrid.electricity.sim.special.LRSeriesWire;
import org.patryk3211.powergrid.electricity.sim.special.PNJunctionWire;

public final class CircuitContext {

    private static final float RESISTOR_THERMAL_MASS = 0.05f;
    private static final float RESISTOR_MAX_TEMPERATURE = 125f;

    private static final float CAPACITOR_RESISTANCE = 0.01f;
    private static final float INDUCTOR_RESISTANCE = 0.01f;

    private static final float DIODE_MAX_POWER = 25f;
    private static final float DIODE_MAX_TEMPERATURE = 175f;
    private static final float DIODE_THERMAL_MASS = 0.05f;

    private final ComponentCircuitBuilder builder;
    private final ThermalBuilder.IEmitter thermals;

    CircuitContext(
            ComponentCircuitBuilder builder,
            ThermalBuilder.IEmitter thermals
    ) {
        this.builder = Objects.requireNonNull(builder, "builder");
        this.thermals = Objects.requireNonNull(thermals, "thermals");
    }

    public IElectricNode pin(int index) {
        if (index < 0) {
            throw new IllegalArgumentException(
                    "Pin index cannot be negative: " + index
            );
        }

        return Objects.requireNonNull(
                builder.terminalNode(index),
                "Power Grid returned a null terminal node"
        );
    }

    public IElectricNode node() {
        return Objects.requireNonNull(
                builder.addInternalNode(),
                "Power Grid returned a null internal node"
        );
    }

    public ElectricWire resistor(
            float ohms,
            float maxWatts,
            IElectricNode a,
            IElectricNode b
    ) {
        requirePositive(ohms, "Resistance");
        requirePositive(maxWatts, "Maximum power");
        requireDistinctNodes(a, b);

        var wire = builder.connect(ohms, a, b);

        thermals.builder()
                .setThermalMass(RESISTOR_THERMAL_MASS)
                .setMaxPower(maxWatts, RESISTOR_MAX_TEMPERATURE)
                .addHeatSource(wire);

        return wire;
    }

    public CRSeriesWire capacitor(
            float farads,
            IElectricNode a,
            IElectricNode b
    ) {
        requirePositive(farads, "Capacitance");
        requireDistinctNodes(a, b);

        var capacitor = new CRSeriesWire(
                farads,
                CAPACITOR_RESISTANCE,
                a,
                b
        );

        builder.add(capacitor);
        return capacitor;
    }

    public LRSeriesWire inductor(
            float henries,
            IElectricNode a,
            IElectricNode b
    ) {
        requirePositive(henries, "Inductance");
        requireDistinctNodes(a, b);

        var inductor = new LRSeriesWire(
                henries,
                INDUCTOR_RESISTANCE,
                a,
                b
        );

        builder.add(inductor);
        return inductor;
    }

    public PNJunctionWire diode(
            IElectricNode anode,
            IElectricNode cathode
    ) {
        requireDistinctNodes(anode, cathode);

        var junction = new PNJunctionWire(
                5.47e-9,
                0.075f,
                22,
                1.783,
                1000,
                1e-6,
                anode,
                cathode
        );

        builder.add(junction);

        thermals.builder()
                .setMaxPower(
                        DIODE_MAX_POWER,
                        DIODE_MAX_TEMPERATURE
                )
                .setOverheatTemperature(DIODE_MAX_TEMPERATURE)
                .setThermalMass(DIODE_THERMAL_MASS)
                .withTemperatureCallback(junction::setTemperatureCelsius)
                .addHeatSource(junction);

        return junction;
    }

    public VoltageSourceCoupling voltageSource(
            double volts,
            float internalResistance,
            IElectricNode positive,
            IElectricNode negative
    ) {
        if (!Double.isFinite(volts)) {
            throw new IllegalArgumentException(
                    "Voltage must be finite: " + volts
            );
        }

        requirePositive(internalResistance, "Internal resistance");
        requireDistinctNodes(positive, negative);

        VoltageSourceCoupling source = builder.addInternalNode(
                VoltageSourceCoupling.class,
                positive,
                negative,
                Float.valueOf(internalResistance)
        );

        source.setVoltage(volts);
        return source;
    }

    public CurrentSourceNode currentSource(double amperes) {
        if (!Double.isFinite(amperes)
                || Math.abs(amperes) > Float.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Current is outside the supported range: " + amperes
            );
        }

        CurrentSourceNode source =
                new CurrentSourceNode((float) amperes);

        builder.add(source);
        return source;
    }

    public SwitchedWire switchWire(
            float resistance,
            IElectricNode a,
            IElectricNode b,
            boolean initiallyClosed
    ) {
        requirePositive(resistance, "Switch resistance");
        requireDistinctNodes(a, b);

        return builder.connectSwitch(
                resistance,
                a,
                b,
                initiallyClosed
        );
    }

    public TransformerCoupling transformer(
            float ratio,
            IElectricNode primary,
            IElectricNode secondary
    ) {
        requirePositive(ratio, "Transformer ratio");
        requireDistinctNodes(primary, secondary);

        return builder.couple(ratio, primary, secondary);
    }

    public TransformerCoupling transformer(
            float ratio,
            IElectricNode primary,
            IElectricNode secondary1,
            IElectricNode secondary2
    ) {
        requirePositive(ratio, "Transformer ratio");
        requireDistinctNodes(primary, secondary1);
        requireDistinctNodes(primary, secondary2);
        requireDistinctNodes(secondary1, secondary2);

        return builder.couple(
                ratio,
                primary,
                secondary1,
                secondary2
        );
    }

    public TransformerCoupling transformer(
            float ratio,
            IElectricNode primary1,
            IElectricNode primary2,
            IElectricNode secondary1,
            IElectricNode secondary2
    ) {
        requirePositive(ratio, "Transformer ratio");
        requireDistinctNodes(primary1, primary2);
        requireDistinctNodes(primary1, secondary1);
        requireDistinctNodes(primary1, secondary2);
        requireDistinctNodes(primary2, secondary1);
        requireDistinctNodes(primary2, secondary2);
        requireDistinctNodes(secondary1, secondary2);

        return builder.couple(
                ratio,
                primary1,
                primary2,
                secondary1,
                secondary2
        );
    }

    private static void requirePositive(float value, String name) {
        if (!Float.isFinite(value) || value <= 0f) {
            throw new IllegalArgumentException(
                    name + " must be finite and greater than zero: " + value
            );
        }
    }

    private static void requireDistinctNodes(
            IElectricNode a,
            IElectricNode b
    ) {
        Objects.requireNonNull(a, "First electrical node");
        Objects.requireNonNull(b, "Second electrical node");

        if (a == b) {
            throw new IllegalArgumentException(
                    "Cannot connect a component to the same node twice"
            );
        }
    }
}
