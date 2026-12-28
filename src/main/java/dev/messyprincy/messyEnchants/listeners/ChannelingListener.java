package dev.messyprincy.messyEnchants.listeners;

import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.concurrent.ThreadLocalRandom;

public class ChannelingListener implements Listener {
    private static final int CHANCE_OF_LIGHTNING = 25;

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity entity = e.getEntity();
        Entity damager = e.getDamager();

        if (!(damager instanceof Trident trident)) return;

        int level = trident.getItemStack().getEnchantmentLevel(Enchantment.CHANNELING);
        if (level < 1) return;

        World world = trident.getWorld();

        if (world.isThundering()) return;

        int random = ThreadLocalRandom.current().nextInt(0, 100);
        int lightningStrike = world.isClearWeather() ? CHANCE_OF_LIGHTNING : CHANCE_OF_LIGHTNING * 2;

        if (lightningStrike > random) {
            world.strikeLightning(entity.getLocation());
        }
    }
}
