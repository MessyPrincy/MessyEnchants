package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.damages.DamageUtils;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class MitigateListener implements Listener {
    private static final double PERCENT_PER_LEVEL = 0.08;
    private static final int DAMAGE_TICKS = 3;
    private static final int MINECRAFT_TICK_BETWEEN_DAMAGE_TICK = 20;

    @SuppressWarnings({"deprecation", "UnstableApiUsage"})
    @EventHandler (ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof LivingEntity livingEntity)) return;

        if (e.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) < 0) return;

        if (e.getDamageSource().getDamageType().is(DamageKeys.TRUE_DAMAGE)) return;

        EntityEquipment equipment = livingEntity.getEquipment();
        if (equipment == null) return;

        ItemStack chestplate = equipment.getChestplate();
        int level = EnchantUtils.getLevel(chestplate, EnchantKeys.MITIGATE);
        if (level < 1) return;

        double finalDamage = e.getFinalDamage();
        if (finalDamage < 1) return;

        e.setDamage(e.getDamage() - (e.getDamage() * (PERCENT_PER_LEVEL * level)));
        double reducedDamaged = e.getFinalDamage();
        double trueDamage = finalDamage - reducedDamaged;

        AtomicInteger damageTicks = new AtomicInteger(DAMAGE_TICKS);

        livingEntity.getScheduler().runAtFixedRate(MessyEnchants.instance, mitigateTask -> {
            if (livingEntity.isDead()) {
                mitigateTask.cancel();
                return;
            }
            int noDamageTick = livingEntity.getNoDamageTicks();
            double lastDamage = livingEntity.getLastDamage();

            livingEntity.damage(trueDamage/DAMAGE_TICKS, DamageUtils.getDamageSource(DamageKeys.TRUE_DAMAGE));
            if (damageTicks.decrementAndGet() < 1) {
                mitigateTask.cancel();
            }

            livingEntity.setNoDamageTicks(noDamageTick);
            livingEntity.setLastDamage(lastDamage);
        }, null, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK);
    }
}
