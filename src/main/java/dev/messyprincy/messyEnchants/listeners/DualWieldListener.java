package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.damages.DamageUtils;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class DualWieldListener implements Listener {
    @SuppressWarnings("UnstableApiUsage")
    @EventHandler (priority = EventPriority.NORMAL)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        Entity entity = e.getEntity();
        if (!(damager instanceof LivingEntity livingDamager)) return;
        if (!(entity instanceof LivingEntity livingDamaged)) return;

        if (e.getDamageSource().getDamageType().is(DamageKeys.DIRECT_DAMAGE)) return;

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

        double secondHit = e.getDamage() / 2;

        livingDamaged.getScheduler().runDelayed(MessyEnchants.instance, _ -> {
            if (livingDamaged.isDead()) return;
            livingDamaged.damage(secondHit, DamageUtils.getDamageSource(DamageKeys.DIRECT_DAMAGE, damager));
        }, null, 10);

    }
}
