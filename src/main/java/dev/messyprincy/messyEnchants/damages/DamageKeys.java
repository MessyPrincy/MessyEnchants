package dev.messyprincy.messyEnchants.damages;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;

public class DamageKeys {
    public static final TypedKey<DamageType> TRUE_DAMAGE = dKey("true");
    public static final TypedKey<DamageType> DIRECT_DAMAGE = dKey("direct");

    private static TypedKey<DamageType> dKey(String name) {
        return TypedKey.create(RegistryKey.DAMAGE_TYPE, Key.key("messyenchants", name));
    }
}
