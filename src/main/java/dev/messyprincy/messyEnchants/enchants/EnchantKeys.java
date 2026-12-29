package dev.messyprincy.messyEnchants.enchants;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;

public final class EnchantKeys {
    public static final TypedKey<Enchantment> BORE = eKey("bore");
    public static final TypedKey<Enchantment> LIFESTEAL = eKey("lifesteal");
    public static final TypedKey<Enchantment> PULL = eKey("pull");
    public static final TypedKey<Enchantment> CLEAVING = eKey("cleaving");
    public static final TypedKey<Enchantment> MITIGATE = eKey("mitigate");
    public static final TypedKey<Enchantment> EXECUTE = eKey("execute");
    public static final TypedKey<Enchantment> DUAL_WIELD = eKey("dual_wield");
    public static final TypedKey<Enchantment> PERFECTION = eKey("perfection");
    public static final TypedKey<Enchantment> INSIGHT = eKey("insight");
    public static final TypedKey<Enchantment> GIANT_SLAYER = eKey("giant_slayer");
    public static final TypedKey<Enchantment> CAVE_FISHER = eKey("cave_fisher");

    private static TypedKey<Enchantment> eKey(String name) {
        return TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("messyenchants", name));
    }
}
