package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.attribute.Attribute;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;

public class GiantSlayerEnchant implements Listener {
    private static final double DAMAGE_PER_LEVEL = 0.15;

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler (ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
                damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!(e.getDamager() instanceof LivingEntity damager)) return;
        if (!(e.getEntity() instanceof LivingEntity damaged)) return;

        EntityEquipment equipment = damager.getEquipment();
        if (equipment == null) return;

        int level = EnchantUtils.getLevel(equipment.getItemInMainHand(), EnchantKeys.GIANT_SLAYER);
        if (level < 1) return;

        double damagerMaxHp = damager.getAttribute(Attribute.MAX_HEALTH).getValue();
        double damagedMaxHp = damaged.getAttribute(Attribute.MAX_HEALTH).getValue();
        double hpDifference = damagedMaxHp - damagerMaxHp;
        if (hpDifference <= 0) return;

        double currentDamage = e.getDamage();

        e.setDamage(currentDamage + (currentDamage * (level * DAMAGE_PER_LEVEL)));
    }
}
