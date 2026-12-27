package dev.messyprincy.messyEnchants.items;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemType;

public class ItemKeys {
    public static final TagKey<ItemType> CRITICAL_WEAPONS = iTag("critical_weapons");

    private static TagKey<ItemType> iTag(String name) {
        return TagKey.create(RegistryKey.ITEM, Key.key("messyenchants", name));
    }
}
