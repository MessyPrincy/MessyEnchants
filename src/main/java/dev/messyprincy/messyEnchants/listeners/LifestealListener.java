package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.Particle;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

public class LifestealListener implements Listener {
    private static final double HEAL_PERCENT_PER_LEVEL = 0.05;

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity entity = e.getDamager();
        if (!(entity instanceof Damageable damager)) return;

        EntityDamageEvent.DamageCause damageCause = e.getCause();
        if (damageCause != EntityDamageEvent.DamageCause.ENTITY_ATTACK &&
                damageCause != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) return;

        ItemStack weapon = damager.getWeapon();
        int level = EnchantUtils.getLevel(weapon, EnchantKeys.LIFESTEAL);
        if (level < 1) return;

        double damage = e.getFinalDamage();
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
