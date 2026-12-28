package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;


public class HeavyStrikeListener implements Listener {
    private static final NamespacedKey SPEED_KEY =
            NamespacedKey.fromString("messyenchants:heavy_strike_attack_speed");
    private static final double HEAVY_STRIKE_SPEED = -0.25;
    private static final double DAMAGE_PER_LEVEL = 1;

    @EventHandler
    public void onEntityEquipmentChangedEvent(EntityEquipmentChangedEvent e) {
        var change = e.getEquipmentChanges().get(EquipmentSlot.HAND);
        if (change == null) return;

        LivingEntity entity = e.getEntity();
        AttributeInstance attackSpeed = entity.getAttribute(Attribute.ATTACK_SPEED);
        if (attackSpeed == null) return;

        if (SPEED_KEY == null) return;
        attackSpeed.removeModifier(SPEED_KEY);

        int level = EnchantUtils.getLevel(change.newItem(), EnchantKeys.HEAVY_STRIKE);
        if (level < 1) return;

        attackSpeed.addTransientModifier(new AttributeModifier(
                SPEED_KEY,
                HEAVY_STRIKE_SPEED * level,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlotGroup.MAINHAND));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.DIRECT_DAMAGE) ||
                damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!(e.getDamager() instanceof LivingEntity livingDamager)) return;

        EntityEquipment equipment = livingDamager.getEquipment();
        if (equipment == null) return;

        ItemStack main = equipment.getItemInMainHand();
        int level = EnchantUtils.getLevel(main, EnchantKeys.HEAVY_STRIKE);
        if (level < 1) return;

        double bonusDamage = (level * DAMAGE_PER_LEVEL);
        if (e.isCritical()) {
            bonusDamage = bonusDamage * 1.5;
        }

        e.setDamage(e.getDamage() + bonusDamage);
    }
}