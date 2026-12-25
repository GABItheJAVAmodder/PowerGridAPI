package io.github.powergridapi.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;
import org.patryk3211.powergrid.electricity.sim.AbstractElectricWire;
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
    private static final float RESISTOR_RATED_TEMPERATURE = 125f;

    private static final float CAPACITOR_RESISTANCE = 0.01f;
    private static final float INDUCTOR_RESISTANCE = 0.01f;

    private static final float DIODE_MAX_POWER = 25f;
    private static final float DIODE_MAX_TEMPERATURE = 175f;
    private static final float DIODE_THERMAL_MASS = 0.05f;

    private final ComponentCircuitBuilder builder;
    private final ThermalBuilder.IEmitter thermals;

    private final Set<AbstractElectricWire> wires =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<AbstractElectricWire> heatSources =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final Map<String, Object> labels = new HashMap<>();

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

        try {
            return Objects.requireNonNull(
                    builder.terminalNode(index),
                    "Power Grid returned a null terminal node"
            );
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Footprint has no pin " + index, e);
        }
    }

    /**
     * Names a wire, node or other element so that {@link ComponentInstance} can find it
     * after the build. Names must be unique within the component.
     */
    public <T> T label(String name, T element) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(element, "element");

        if (name.isBlank()) {
            throw new IllegalArgumentException("Label cannot be blank");
        }

        if (labels.putIfAbsent(name, element) != null) {
            throw new IllegalArgumentException("Duplicate label: " + name);
        }

        return element;
    }

    Map<String, Object> labels() {
        return labels;
    }

    public IElectricNode node() {
        return Objects.requireNonNull(
                builder.addInternalNode(),
                "Power Grid returned a null internal node"
        );
    }

    /**
     * Creates a thermal node. Create nodes in the same order on every build, because
     * Power Grid saves temperatures by creation order.
     */
    public ThermalNode thermalNode(ThermalProperties properties) {
        Objects.requireNonNull(properties, "properties");
        return new ThermalNode(this, thermals.builder(), properties);
    }

    /** A resistor with its own thermal node. */
    public ElectricWire resistor(
            float ohms,
            float maxWatts,
            IElectricNode a,
            IElectricNode b
    ) {
        requirePositive(ohms, "Resistance");
        requirePositive(maxWatts, "Maximum power");
        requireDistinctNodes(a, b);

        var node = thermalNode(ThermalProperties.builder()
                .thermalMass(RESISTOR_THERMAL_MASS)
                .ratedPower(maxWatts, RESISTOR_RATED_TEMPERATURE)
                .build());

        return resistor(ohms, a, b, node);
    }

    /** A resistor that heats an existing thermal node. */
    public ElectricWire resistor(
            float ohms,
            IElectricNode a,
            IElectricNode b,
            ThermalNode thermalNode
    ) {
        requirePositive(ohms, "Resistance");
        requireDistinctNodes(a, b);
        requireOwnNode(thermalNode);

        var wire = track(builder.connect(ohms, a, b));
        thermalNode.heatFrom(wire);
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
        return track(capacitor);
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
        return track(inductor);
    }

    /** A diode with its own thermal node. */
    public PNJunctionWire diode(
            IElectricNode anode,
            IElectricNode cathode
    ) {
        requireDistinctNodes(anode, cathode);

        var node = thermalNode(ThermalProperties.builder()
                .thermalMass(DIODE_THERMAL_MASS)
                .ratedPower(DIODE_MAX_POWER, DIODE_MAX_TEMPERATURE)
                .maxTemperature(DIODE_MAX_TEMPERATURE)
                .build());

        return diode(anode, cathode, node);
    }

    /**
     * A diode that heats an existing thermal node and takes its junction temperature
     * from that node.
     */
    public PNJunctionWire diode(
            IElectricNode anode,
            IElectricNode cathode,
            ThermalNode thermalNode
    ) {
        requireDistinctNodes(anode, cathode);
        requireOwnNode(thermalNode);

        var junction = track(new PNJunctionWire(
                5.47e-9,
                0.075f,
                22,
                1.783,
                1000,
                1e-6,
                anode,
                cathode
        ));

        builder.add(junction);
        thermalNode.heatFrom(junction)
                .onTemperatureChange(junction::setTemperatureCelsius);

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

        return track(builder.connectSwitch(
                resistance,
                a,
                b,
                initiallyClosed
        ));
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

    void claimHeatSource(AbstractElectricWire wire) {
        Objects.requireNonNull(wire, "wire");

        if (!wires.contains(wire)) {
            throw new IllegalArgumentException(
                    "Heat source was not created by this CircuitContext"
            );
        }

        if (!heatSources.add(wire)) {
            throw new IllegalStateException(
                    "Wire already heats a thermal node"
            );
        }
    }

    private <T extends AbstractElectricWire> T track(T wire) {
        wires.add(wire);
        return wire;
    }

    private void requireOwnNode(ThermalNode node) {
        Objects.requireNonNull(node, "thermalNode");

        if (!node.belongsTo(this)) {
            throw new IllegalArgumentException(
                    "Thermal node belongs to another component"
            );
        }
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