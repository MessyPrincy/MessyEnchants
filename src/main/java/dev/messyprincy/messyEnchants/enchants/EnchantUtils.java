package dev.messyprincy.messyEnchants.enchants;

import io.papermc.paper.registry.TypedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class EnchantUtils {
    public static int getLevelOfEnchantment(ItemStack item, TypedKey<Enchantment> enchantment) {
        if (item == null || enchantment == null) return 0;

        Map<Enchantment, Integer> itemEnchantments = item.getEnchantments();

        for (Enchantment itemEnchantment : itemEnchantments.keySet()) {
            if (itemEnchantment.is(enchantment)) {
                return itemEnchantments.get(itemEnchantment);
            }
        }

        return 0;
    }
}
