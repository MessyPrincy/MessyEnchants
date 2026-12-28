package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class PerfectionListener implements Listener {
    private static final double BASE_CRITICAL = 1.5;
    private static final double INCREASE_PER_LEVEL = 0.25;

    @EventHandler (priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
        damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (!(e.getDamager() instanceof LivingEntity livingDamager)) return;

        if (!e.isCritical()) return;

        EntityEquipment equipment = livingDamager.getEquipment();
        if (equipment == null) return;

        ItemStack weapon = equipment.getItemInMainHand();
        int level = EnchantUtils.getLevel(weapon, EnchantKeys.PERFECTION);
        if (level < 1) return;

        double baseDamage = e.getDamage() / BASE_CRITICAL;
        e.setDamage(e.getDamage() + (baseDamage * (INCREASE_PER_LEVEL * level)));
    }
}
