package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damage.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.atomic.AtomicInteger;

public class MitigateListener implements Listener {
    private static final double PERCENT_PER_LEVEL = 0.08;
    private static final int DAMAGE_TICKS = 3;
    private static final int MINECRAFT_TICK_BETWEEN_DAMAGE_TICK = 20;

    @EventHandler (ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent e) {
        Entity entity = e.getEntity();
        if (!(entity instanceof LivingEntity livingEntity)) return;

        if (e.getDamageSource().getDamageType().is(DamageKeys.TRUE_DAMAGE)) return;

        EntityEquipment equipment = livingEntity.getEquipment();
        if (equipment == null) return;

        ItemStack chestplate = equipment.getChestplate();
        int level = EnchantUtils.getLevel(chestplate, EnchantKeys.MITIGATE);
        if (level < 1) return;

        double finalDamage = e.getFinalDamage();
        e.setDamage(e.getDamage() - (e.getDamage() * (PERCENT_PER_LEVEL * level)));
        double reducedDamaged = e.getFinalDamage();
        double trueDamage = finalDamage - reducedDamaged;

        if (trueDamage >= 0) return;

        DamageType trueDamageType = RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE).get(DamageKeys.TRUE_DAMAGE);
        DamageSource damageSource = DamageSource.builder(trueDamageType).build();

        AtomicInteger damageTicks = new AtomicInteger(DAMAGE_TICKS);

        livingEntity.getScheduler().runAtFixedRate(MessyEnchants.instance, scheduledTask -> {
            if (livingEntity.isDead()) {
                scheduledTask.cancel();
                return;
            }
            int noDamageTick = livingEntity.getNoDamageTicks();
            double lastDamage = livingEntity.getLastDamage();

            livingEntity.damage(trueDamage/DAMAGE_TICKS, damageSource);
            if (damageTicks.decrementAndGet() < 1) {
                scheduledTask.cancel();
            }

            livingEntity.setNoDamageTicks(noDamageTick);
            livingEntity.setLastDamage(lastDamage);
        }, null, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK);
    }
}
