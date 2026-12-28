package dev.messyprincy.messyEnchants.listeners;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

public class HoeReworkListener implements Listener {
    private static final int BASE_ATTACK_DAMAGE = 1;
    private static final int HOE_ATTACK_DAMAGE = 3;
    private static final int HOE_ATTACK_RANGE = 2;

    @EventHandler
    public void onEntityEquipmentChanged(EntityEquipmentChangedEvent e) {
        var change = e.getEquipmentChanges().get(EquipmentSlot.HAND);
        if (change == null) return;

        LivingEntity entity = e.getEntity();
        if (!(entity instanceof Player player)) return;

        ItemStack weapon = player.getEquipment().getItemInMainHand();
        if (!Tag.ITEMS_HOES.isTagged(weapon.getType())) return;

        if (weapon.isDataOverridden(DataComponentTypes.ATTACK_ANIMATION)) return;

        weapon.setData(DataComponentTypes.ATTACK_ANIMATION,
                SwingAnimation.swingAnimation()
                        .type(SwingAnimation.Animation.STAB)
                        .duration((int) Math.round(20.0 / player.getAttribute(Attribute.ATTACK_SPEED).getValue()))
                        .build());

        weapon.setData(DataComponentTypes.ATTACK_RANGE,
                AttackRange.attackRange().maxReach(HOE_ATTACK_RANGE).build());

        weapon.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.itemAttributes()
                        .addModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                                NamespacedKey.minecraft("base_attack_damage"), HOE_ATTACK_DAMAGE - BASE_ATTACK_DAMAGE,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND))
                        .build());
    }
}
