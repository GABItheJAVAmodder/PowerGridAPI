package io.github.powergridapi.api;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.components.ComponentRegistry;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;

import java.util.function.Supplier;

/** Entry point for addons: registers circuit board components under your mod id. */
public final class PGComponents {
    private final DeferredRegister<Component> components;

    private PGComponents(String modId) {
        components = DeferredRegister.create(ComponentRegistry.REGISTRY_KEY, modId);
    }

    public static PGComponents create(String modId) {
        return new PGComponents(modId);
    }

    /** A multi-pin module (chip) whose insides are described by a Circuit. */
    public Supplier<Component> module(String name, ComponentFootprint footprint, Circuit circuit) {
        return components.register(name, () -> new ModuleComponent(footprint, circuit));
    }

    /** Any component class of your own. */
    public <T extends Component> Supplier<T> component(String name, Supplier<T> factory) {
        return components.register(name, factory);
    }

    public void register(IEventBus modBus) {
        components.register(modBus);
    }
}
