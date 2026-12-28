package dev.messyprincy.messyEnchants.listeners;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class HoeReworkListener implements Listener {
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
    }
}
