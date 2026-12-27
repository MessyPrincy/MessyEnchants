package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;


public class ExecuteListener implements Listener {
    private static final double DAMAGE_INCREASE_PER_LEVEL = 1.0;

    @EventHandler (priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        if (e.getDamageSource().getDamageType().is(DamageKeys.DIRECT_DAMAGE)) return;

        Entity damager = e.getDamager();
        Entity entity = e.getEntity();
        if (!(damager instanceof LivingEntity livingDamager)) return;
        if (!(entity instanceof LivingEntity livingDamaged)) return;

        EntityDamageEvent.DamageCause damageCause = e.getCause();
        if (damageCause != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

        EntityEquipment equipment = livingDamager.getEquipment();
        if (equipment == null) return;

        ItemStack weapon = equipment.getItemInMainHand();
        int level = EnchantUtils.getLevel(weapon, EnchantKeys.EXECUTE);
        if (level < 1) return;

        AttributeInstance attribute = livingDamaged.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) return;

        double currentHealth = livingDamaged.getHealth();
        double maxHealth = attribute.getValue();
        double percentHealthMissing = 1 - (currentHealth/maxHealth);

        e.setDamage(getDamage(e.getDamage(), level, percentHealthMissing));
    }

    public static double getDamage(double damage, int level, double percentHealthMissing) {
        double damageIncrease = (level * DAMAGE_INCREASE_PER_LEVEL) * percentHealthMissing;
        return (damage + (damage * damageIncrease));
    }
}
