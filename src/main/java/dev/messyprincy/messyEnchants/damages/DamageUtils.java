package dev.messyprincy.messyEnchants.damages;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;

public class DamageUtils {
    public static DamageSource getDamageSource (TypedKey<DamageType> damageTypedKey) {
        DamageType damageType = getOrThrowDamageType(damageTypedKey);

        return DamageSource.builder(damageType).build();
    }

    public static DamageSource getDamageSource (TypedKey<DamageType> damageTypedKey, Entity entity) {
        DamageType damageType = getOrThrowDamageType(damageTypedKey);

        return DamageSource.builder(damageType).withCausingEntity(entity).withDirectEntity(entity).build();
    }

    private static DamageType getOrThrowDamageType (TypedKey<DamageType> damageTypedKey) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE).getOrThrow(damageTypedKey);
    }
}
