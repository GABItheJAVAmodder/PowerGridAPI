package io.github.powergridapi.api.cable;

/**
 * A conductor material.
 *
 * @param name                   display-independent name
 * @param resistivity            ohm metres at 20 degrees C
 * @param temperatureCoefficient relative resistance change per degree C
 */
public record ConductorMaterial(String name, double resistivity, double temperatureCoefficient) {

    public static final ConductorMaterial COPPER = new ConductorMaterial("copper", 1.68e-8, 0.00393);
    public static final ConductorMaterial ALUMINUM = new ConductorMaterial("aluminum", 2.65e-8, 0.00429);
    public static final ConductorMaterial GOLD = new ConductorMaterial("gold", 2.44e-8, 0.0034);
    public static final ConductorMaterial IRON = new ConductorMaterial("iron", 9.7e-8, 0.005);

    public ConductorMaterial {
        Checks.name(name, "Material name");
        Checks.positive(resistivity, "Resistivity");
        Checks.finite(temperatureCoefficient, "Temperature coefficient");
    }

    /** Siemens per metre at 20 degrees C. */
    public double conductivity() {
        return 1 / resistivity;
    }
}