package dev.messyprincy.messyEnchants.listeners;

import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ImpalingListener implements Listener {
    private static final double BASE_DAMAGE_PER_LEVEL = 0.5;
    private static final double BONUS_DISTANCE_MAX_DAMAGE_PER_LEVEL = 4;
    private static final double MAX_DISTANCE = 64;

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity entity = e.getDamager();

        if (!(entity instanceof Trident trident)) return;

        int level = trident.getItemStack().getEnchantmentLevel(Enchantment.IMPALING);
        if (level < 1) return;

        double baseDamageBonus = BASE_DAMAGE_PER_LEVEL * level;

        Location origin = trident.getOrigin();
        Location location = trident.getLocation();
        if (origin == null || origin.getWorld() != location.getWorld()) return;

        double distance = origin.distance(location);
        double ratio = Math.min(distance / MAX_DISTANCE, 1.0);
        double distanceBonus = (BONUS_DISTANCE_MAX_DAMAGE_PER_LEVEL * level) * ratio;

        e.setDamage(e.getDamage() + baseDamageBonus + distanceBonus);
    }
}
