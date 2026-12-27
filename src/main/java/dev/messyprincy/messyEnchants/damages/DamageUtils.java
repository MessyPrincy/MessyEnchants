package dev.messyprincy.messyEnchants.damages;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;

public class DamageUtils {
    public static DamageSource getDamageSource (TypedKey<DamageType> damageTypedKey) {
        DamageType directDamageType = RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE).get(damageTypedKey);

        if (directDamageType == null) {
            return DamageSource.builder(DamageType.GENERIC_KILL).build();
        }

        return DamageSource.builder(directDamageType).build();
    }
}
