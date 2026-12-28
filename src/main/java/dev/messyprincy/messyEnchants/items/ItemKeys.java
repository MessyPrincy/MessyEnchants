package dev.messyprincy.messyEnchants.items;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemType;

public class ItemKeys {
    public static final TagKey<ItemType> CRITICAL_WEAPONS = iTag("critical_weapons");
    public static final TagKey<ItemType> ALL_WEAPONS = iTag("all_weapons");
    public static final TagKey<ItemType> SHARPNESS_ITEMS = iTag("sharpness_items");
    public static final TagKey<ItemType> SMITE_BANE_ITEMS = iTag("smite_bane_items");
    public static final TagKey<ItemType> KNOCKBACK_ITEMS = iTag("smite_bane_items");
    public static final TagKey<ItemType> PUNCH_ITEMS = iTag("smite_bane_items");
    public static final TagKey<ItemType> LIFESTEAL_ITEMS = iTag("lifesteal_items");


    private static TagKey<ItemType> iTag(String name) {
        return TagKey.create(RegistryKey.ITEM, Key.key("messyenchants", name));
    }
}
