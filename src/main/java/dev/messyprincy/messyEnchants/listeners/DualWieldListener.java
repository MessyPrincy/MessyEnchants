package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.damages.DamageUtils;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class DualWieldListener implements Listener {
    private static final double SECOND_HIT_DAMAGE_PERCENTAGE = 0.5;

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler (ignoreCancelled = true, priority = EventPriority.NORMAL)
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

        ItemStack main = equipment.getItemInMainHand();
        ItemStack off = equipment.getItemInOffHand();
        if (main.getType() != off.getType()) return;

        int mainLevel = EnchantUtils.getLevel(main, EnchantKeys.DUAL_WIELD);
        int offLevel = EnchantUtils.getLevel(off, EnchantKeys.DUAL_WIELD);
        if (mainLevel < 1 || offLevel < 1) return;

        off.damage(1, livingDamaged);

        double secondHit = e.getDamage() * SECOND_HIT_DAMAGE_PERCENTAGE;

        livingDamaged.getScheduler().runDelayed(MessyEnchants.instance, _ -> {
            if (livingDamaged.isDead()) return;
            livingDamaged.damage(secondHit, DamageUtils.getDamageSource(DamageKeys.DIRECT_DAMAGE, livingDamager));
        }, null, 10);

    }
}
