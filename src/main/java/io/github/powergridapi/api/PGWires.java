
package io.github.powergridapi.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.patryk321.powergrid.electricity.wire.WireItem;
import org.patryk321.powergrid.electricity.wire.registry.WireItemEntry;

public final class PGWires {

    private final String modId;
    private final DeferredRegister.Items items;
    private final Map<String, WireItemEntry> entries = new LinkedHashMap<>();

    private boolean dataProviderRegistered;

    private PGWires(String modId) {
        this.modId = modId;
        this.items = DeferredRegister.createItems(modId);
    }

    public static PGWires create(String modId) {
        if (modId == null || !modId.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid mod ID: " + modId);
        }

        return new PGWires(modId);
    }

    public DeferredItem<WireItem> wire(String name) {
        validateName(name);

        return items.register(
                name,
                () -> new WireItem(new net.minecraft.world.item.Item.Properties())
        );
    }

    public DeferredItem<WireItem> wire(
            String name,
            WireItemEntry entry
    ) {
        validateName(name);

        if (entry == null) {
            throw new IllegalArgumentException("Wire entry cannot be null");
        }

        if (entries.putIfAbsent(name, entry) != null) {
            throw new IllegalArgumentException(
                    "Wire metadata already registered: " + name
            );
        }

        return wire(name);
    }

    public void register(IEventBus modBus) {
        items.register(modBus);
    }

    public void registerDataProvider(GatherDataEvent event) {
        if (dataProviderRegistered) {
            throw new IllegalStateException(
                    "Wire data provider already registered"
            );
        }

        dataProviderRegistered = true;

        event.getGenerator().addProvider(
                event.includeServer(),
                new WireDataProvider(
                        event.getGenerator().getPackOutput(),
                        modId,
                        entries
                )
        );
    }

    private static void validateName(String name) {
        if (name == null
                || !name.matches("[a-z0-9/._-]+")
                || name.startsWith("/")
                || name.contains("..")
                || name.contains("//")) {
            throw new IllegalArgumentException(
                    "Invalid wire item name: " + name
            );
        }
    }

    private static final class WireDataProvider implements DataProvider {

        private final PackOutput output;
        private final String modId;
        private final Map<String, WireItemEntry> entries;

        private WireDataProvider(
                PackOutput output,
                String modId,
                Map<String, WireItemEntry> entries
        ) {
            this.output = output;
            this.modId = modId;
            this.entries = new LinkedHashMap<>(entries);
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            List<CompletableFuture<?>> futures = new ArrayList<>();

            var directory = output.getOutputFolder().resolve(
                    "data/" + modId + "/powergrid/wire_types"
            );

            for (var entry : entries.entrySet()) {
                var encoded = WireItemEntry.CODEC.encode(
                        entry.getValue(),
                        JsonOps.INSTANCE,
                        new JsonObject()
                );

                var json = encoded.result().orElseThrow(
                        () -> new IllegalStateException(
                                "Could not encode wire metadata: "
                                        + entry.getKey()
                        )
                );

                futures.add(DataProvider.saveStable(
                        cache,
                        json,
                        directory.resolve(entry.getKey() + ".json")
                ));
            }

            return CompletableFuture.allOf(
                    futures.toArray(CompletableFuture[]::new)
            );
        }

        @Override
        public String getName() {
            return "PowerGridAPI Wire Definitions";
        }
    }
}
