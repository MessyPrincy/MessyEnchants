package dev.messyprincy.messyEnchants.listeners;

import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ImpalingListener implements Listener {
    private static final double BASE_DAMAGE_PER_LEVEL = 0.5;
    private static final double BONUS_DISTANCE_MAX_DAMAGE_PER_LEVEL = 8;
    private static final double MAX_DISTANCE = 64;

    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Trident trident)) return;

        int level = trident.getItemStack().getEnchantmentLevel(Enchantment.IMPALING);
        if (level < 1) return;

        double baseDamageBonus = BASE_DAMAGE_PER_LEVEL * level;

        Location origin = trident.getOrigin();
        Location location = trident.getLocation();
        if (origin == null || origin.getWorld() != location.getWorld()) return;

        e.setDamage(e.getDamage() + baseDamageBonus + getDistanceBonusDamage(level, origin.distance(location)));
    }

    private static double getDistanceBonusDamage(int level, double distance) {
        double ratio = Math.min(distance / MAX_DISTANCE, 1.0);
        return (BONUS_DISTANCE_MAX_DAMAGE_PER_LEVEL * level) * ratio;
    }
}
