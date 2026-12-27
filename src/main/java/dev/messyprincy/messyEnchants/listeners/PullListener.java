package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Collection;

public class PullListener implements Listener {
    private static final int BLOCKS_PER_LEVEL = 5;
    private static final int TICKS_PER_LEVEL = 60;
    private static final double PULL_PERCENTAGE = 0.3;

    @SuppressWarnings("deprecation")
    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity entity = e.getEntity();
        if (!(entity instanceof Player player)) return;
        if (!player.isBlocking()) return;
        if (e.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) >= 0) return;

        ItemStack offHand = player.getInventory().getItemInOffHand();
        int level = EnchantUtils.getLevel(offHand, EnchantKeys.PULL);
        if (level < 1) return;

        Collection<LivingEntity> entities = player.getLocation().getNearbyLivingEntities(level * BLOCKS_PER_LEVEL);

        entities.stream()
                .filter(livingEntity -> livingEntity != player)
                .forEach(livingEntity -> {
                    livingEntity.addPotionEffect(new PotionEffect(
                            PotionEffectType.FREEZING,
                            TICKS_PER_LEVEL * level,
                            0,
                            true));
                    livingEntity.setVelocity(getPullVector(player, livingEntity).multiply(PULL_PERCENTAGE));
                    offHand.damage(1, livingEntity);
                });
    }

    private static Vector getPullVector(LivingEntity puller, LivingEntity pulled) {
        return puller.getLocation().toVector()
                .subtract(pulled.getLocation().toVector())
                .multiply(PULL_PERCENTAGE);
    }
}