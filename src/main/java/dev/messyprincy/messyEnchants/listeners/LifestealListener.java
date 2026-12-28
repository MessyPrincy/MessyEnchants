package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Particle;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

public class LifestealListener implements Listener {
    private static final double HEAL_PERCENT_PER_LEVEL = 0.05;

    @EventHandler (priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
                damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        EntityDamageEvent.DamageCause damageCause = e.getCause();
        if (damageCause != EntityDamageEvent.DamageCause.ENTITY_ATTACK &&
                damageCause != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK &&
                damageCause != EntityDamageEvent.DamageCause.PROJECTILE) return;

        Damageable damager;
        int level;

        if (e.getDamager() instanceof Trident trident) {
            level = EnchantUtils.getLevel(trident.getItemStack(), EnchantKeys.LIFESTEAL);

            if (!(trident.getShooter() instanceof Damageable)) return;

            damager = (Damageable) trident.getShooter();
        } else {
            if (!(e.getDamager() instanceof Damageable)) return;

            damager = (Damageable) e.getDamager();

            ItemStack weapon = damager.getWeapon();
            level = EnchantUtils.getLevel(weapon, EnchantKeys.LIFESTEAL);
        }

        if (level < 1) return;

        double damage = e.getFinalDamage();
        if (damage < 0) return;

        double healAmount = damage * (HEAL_PERCENT_PER_LEVEL * level);
        damager.heal(healAmount);

        Particle.HEART.builder()
                .location(damager.getLocation().add(0, damager.getHeight(), 0))
                .offset(1, 0.2, 1)
                .count(2 * level)
                .receivers(32, true)
                .spawn();
    }
}
