package io.github.powergridapi.api.cable;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

/**
 * Cable type registry. Register during mod construction, on both client and server.
 * Safe to call from parallel mod loading.
 */
public final class PGCables {

    private static final Map<ResourceLocation, CableDefinition> CABLES = new ConcurrentHashMap<>();

    private final String modId;

    private PGCables(String modId) {
        this.modId = modId;
    }

    public static PGCables create(String modId) {
        Checks.name(modId, "Mod id");
        return new PGCables(modId);
    }

    /** @return the id of the registered cable */
    public ResourceLocation register(String name, CableDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        var id = ResourceLocation.fromNamespaceAndPath(modId, name);
        if (CABLES.putIfAbsent(id, definition) != null) {
            throw new IllegalArgumentException("Cable already registered: " + id);
        }
        return id;
    }

    public static Optional<CableDefinition> get(ResourceLocation id) {
        return Optional.ofNullable(CABLES.get(id));
    }

    /** A snapshot of all registered cables. */
    public static Map<ResourceLocation, CableDefinition> all() {
        return Map.copyOf(CABLES);
    }
}