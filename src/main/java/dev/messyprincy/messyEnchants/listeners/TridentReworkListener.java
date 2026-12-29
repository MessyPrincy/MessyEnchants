package dev.messyprincy.messyEnchants.listeners;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.PiercingWeapon;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

public class TridentReworkListener implements Listener {
    private static final int BASE_ATTACK_DAMAGE = 1;
    private static final int TRIDENT_ATTACK_DAMAGE = 8;
    private static final double BASE_ATTACK_SPEED = 4.0;
    private static final double TRIDENT_ATTACK_SPEED = 0.95;
    private static final double TRIDENT_BONUS_WATER_DAMAGE = 2.5;

    @EventHandler (ignoreCancelled = true)
    public void onEntityEquipmentChanged(EntityEquipmentChangedEvent e) {
        var change = e.getEquipmentChanges().get(EquipmentSlot.HAND);
        if (change == null) return;

        LivingEntity entity = e.getEntity();
        if (!(entity instanceof Player player)) return;

        ItemStack weapon = player.getEquipment().getItemInMainHand();
        if (weapon.getType() != Material.TRIDENT) return;

        if (weapon.hasData(DataComponentTypes.PIERCING_WEAPON)) return;

        weapon.setData(DataComponentTypes.PIERCING_WEAPON,
                PiercingWeapon.piercingWeapon().dealsKnockback(true).hitSound(Sound.ITEM_SPEAR_HIT).sound(Sound.ITEM_SPEAR_ATTACK).build());

        weapon.setData(DataComponentTypes.ATTACK_ANIMATION,
                SwingAnimation.swingAnimation().type(SwingAnimation.Animation.STAB).duration((int) Math.round(20 / TRIDENT_ATTACK_SPEED)).build());

        weapon.setData(DataComponentTypes.MINIMUM_ATTACK_CHARGE, 1.0F);

        weapon.setData(DataComponentTypes.ATTACK_RANGE,
                AttackRange.attackRange().maxReach(4.5F).minReach(2.0F).build());

        weapon.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.itemAttributes()
                        .addModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                                NamespacedKey.minecraft("base_attack_damage"), TRIDENT_ATTACK_DAMAGE - BASE_ATTACK_DAMAGE,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND))
                        .addModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                                NamespacedKey.minecraft("base_attack_speed"), TRIDENT_ATTACK_SPEED - BASE_ATTACK_SPEED,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND))
                        .build());
    }

    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        if (!(e.getEntity() instanceof LivingEntity damaged)) return;

        boolean isAquatic = Tag.ENTITY_TYPES_AQUATIC.isTagged(damaged.getType());

        if (!damaged.isInWater() && !damaged.isInRain()) return;

        if (damager instanceof Trident trident) {
            double damage = e.getDamage();

            e.setDamage(damage + TRIDENT_BONUS_WATER_DAMAGE);

            if (isAquatic) {
                int impalingLevel = trident.getItemStack().getEnchantmentLevel(Enchantment.IMPALING);
                if (impalingLevel < 1) return;

                e.setDamage(e.getDamage() - (TRIDENT_BONUS_WATER_DAMAGE * impalingLevel));
            }
        } else {
            if (!(damager instanceof LivingEntity livingDamager)) return;

            EntityEquipment equipment = livingDamager.getEquipment();
            if (equipment == null) return;

            ItemStack weapon = equipment.getItemInMainHand();
            if (weapon.getType() != Material.TRIDENT) return;

            double damage = e.getDamage();

            e.setDamage(damage + TRIDENT_BONUS_WATER_DAMAGE);

            if (isAquatic) {
                int impalingLevel = weapon.getEnchantmentLevel(Enchantment.IMPALING);
                if (impalingLevel < 1) return;

                e.setDamage(e.getDamage() - (TRIDENT_BONUS_WATER_DAMAGE * impalingLevel));
            }
        }
    }
}
