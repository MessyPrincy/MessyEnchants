package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public class PunchListener implements Listener {
    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Trident trident)) return;
        if (!(e.getEntity() instanceof LivingEntity target)) return;

        int level = trident.getItemStack().getEnchantmentLevel(Enchantment.PUNCH);
        if (level < 1) return;

        AttributeInstance attribute = target.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        double resistance = attribute == null ? 0 : attribute.getValue();
        double strength = level * 0.6 * Math.max(0, 1 - resistance);

        Vector push = trident.getVelocity().setY(0);
        if (strength <= 0 || push.lengthSquared() == 0) return;

        push.normalize().multiply(strength).setY(0.1);

        target.getScheduler().run(MessyEnchants.instance,
                task -> target.setVelocity(target.getVelocity().add(push)), null);
    }
}
