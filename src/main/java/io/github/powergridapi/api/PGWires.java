package io.github.powergridapi.api;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.patryk3211.powergrid.electricity.wire.WireItem;

/**
 * Registers wire items. Stats go in data/<modid>/powergrid/wire_types/<name>.json,
 * and the item must be in the powergrid wire tags.
 */
public final class PGWires {
    private final DeferredRegister.Items items;

    private PGWires(String modId) {
        items = DeferredRegister.createItems(modId);
    }

    public static PGWires create(String modId) {
        return new PGWires(modId);
    }

    public DeferredItem<WireItem> wire(String name) {
        return items.register(name, () -> new WireItem(new Item.Properties()));
    }

    public void register(IEventBus modBus) {
        items.register(modBus);
    }
}
