package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import io.papermc.paper.event.player.PlayerShieldDisableEvent;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

public class CleavingListener implements Listener {
    private static final int DAMAGE_PER_LEVEL = 1;
    private static final int BASE_COOLDOWN = 100;
    private static final int TICKS_COOLDOWN_PER_LEVEL = 20;

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
                damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (!(e.getDamager() instanceof Damageable damager)) return;

        EntityDamageEvent.DamageCause damageCause = e.getCause();
        if (damageCause != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

        int level = EnchantUtils.getLevel(damager.getWeapon(), EnchantKeys.CLEAVING);
        if (level < 1) return;

        e.setDamage(e.getDamage() + (DAMAGE_PER_LEVEL * level));
    }

    @EventHandler
    public void onPlayerShieldDisable(PlayerShieldDisableEvent e) {
        Entity damagerEntity = e.getDamager();
        if (!(damagerEntity instanceof Damageable damager)) return;

        ItemStack weapon = damager.getWeapon();
        int level = EnchantUtils.getLevel(weapon, EnchantKeys.CLEAVING);
        if (level < 1) return;

        e.setCancelled(true);

        Player player = e.getPlayer();
        player.clearActiveItem();

        ItemStack shield = player.getInventory().getItemInOffHand();
        player.setCooldown(shield, BASE_COOLDOWN + TICKS_COOLDOWN_PER_LEVEL * level);
    }
}
