package io.github.powergridapi.api.cable;

/**
 * @param maxVoltage     rated volts
 * @param maxTemperature rated degrees C
 */
public record CableInsulation(String name, double maxVoltage, double maxTemperature) {
    public CableInsulation {
        Checks.name(name, "Insulation name");
        Checks.positive(maxVoltage, "Maximum voltage");
        Checks.finite(maxTemperature, "Maximum temperature");
    }
}