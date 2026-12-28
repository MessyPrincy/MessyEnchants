package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public class InsightListener implements Listener {
    private static final double MULTIPLIER_PER_LEVEL = 0.25;

    @EventHandler (ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent e) {
        if (e.getEntity() instanceof Player) return;

        DamageSource damageSource = e.getDamageSource();
        Entity causingEntity = damageSource.getCausingEntity();
        if (!(causingEntity instanceof Player murderer)) return;

        ItemStack weapon = murderer.getWeapon();
        int level = EnchantUtils.getLevel(weapon, EnchantKeys.INSIGHT);
        if (level < 1) return;

        int droppedExp = e.getDroppedExp();
        if (droppedExp <= 0) return;

        int newDroppedExp = (int) Math.round(droppedExp + (droppedExp * (MULTIPLIER_PER_LEVEL * level)));
        e.setDroppedExp(newDroppedExp);
    }
}
