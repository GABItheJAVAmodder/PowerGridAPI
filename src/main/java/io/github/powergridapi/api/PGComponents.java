package io.github.powergridapi.api;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.components.ComponentRegistry;

import java.util.function.Supplier;

public final class PGComponents {

    private final DeferredRegister<Component> components;

    private PGComponents(String modId) {
        components = DeferredRegister.create(ComponentRegistry.REGISTRY_KEY, modId);
    }

    public static PGComponents create(String modId) {
        return new PGComponents(modId);
    }

    // Register a component from a reusable definition.
    public Supplier<Component> register(String name, ComponentDefinition definition) {
        return components.register(name, () ->
                new ModuleComponent(
                        definition.footprint(),
                        definition.circuit(),
                        definition.behavior(),
                        definition.properties()
                )
        );
    }

    // Register a custom Power Grid Component implementation.
    public <T extends Component> Supplier<T> component(
            String name,
            Supplier<T> factory
    ) {
        return components.register(name, factory);
    }

    // Attach this registry to the mod event bus.
    public void register(IEventBus modBus) {
        components.register(modBus);
    }
}