package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;

public class ExecuteListener implements Listener {
    private static final double DAMAGE_INCREASE_PER_LEVEL = 0.4;

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler (priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
                damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (!(e.getDamager() instanceof LivingEntity livingDamager)) return;
        if (!(e.getEntity() instanceof LivingEntity livingDamaged)) return;

        EntityDamageEvent.DamageCause damageCause = e.getCause();
        if (damageCause != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

        EntityEquipment equipment = livingDamager.getEquipment();
        if (equipment == null) return;

        int level = EnchantUtils.getLevel(equipment.getItemInMainHand(), EnchantKeys.EXECUTE);
        if (level < 1) return;

        AttributeInstance attribute = livingDamaged.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) return;

        double percentHealthMissing = getPercentHealthMissing(livingDamaged.getHealth(), attribute.getValue());

        e.setDamage(getDamage(e.getDamage(), level, percentHealthMissing));
    }

    public static double getDamage(double damage, int level, double percentHealthMissing) {
        double damageIncrease = (level * DAMAGE_INCREASE_PER_LEVEL) * percentHealthMissing;
        return (damage + (damage * damageIncrease));
    }

    public static double getPercentHealthMissing(double currentHp, double maxHp) {
        return 1 - (currentHp/maxHp);
    }
}
