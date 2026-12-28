package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.damages.DamageUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class HoeReworkListener implements Listener {
    private static final int BASE_ATTACK_DAMAGE = 1;
    private static final int HOE_ATTACK_DAMAGE = 3;
    private static final int HOE_ATTACK_RANGE = 2;
    private static final int MINECRAFT_TICK_BETWEEN_DAMAGE_TICK = 40;
    private static final int DAMAGE_TICKS = 3;
    private static final double TICK_DAMAGE = 1;

    private static final Map<UUID, AtomicInteger> bleedingEntity = new HashMap<>();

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

    @EventHandler (ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        DamageType damageType = e.getDamageSource().getDamageType();
        if (damageType.is(DamageKeys.TRUE_DAMAGE)) return;

        if (e.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) < 0) return;

        if (!(e.getDamager() instanceof LivingEntity damager)) return;
        if (!(e.getEntity() instanceof LivingEntity damaged)) return;

        EntityEquipment equipment = damager.getEquipment();
        if (equipment == null) return;

        ItemStack weapon = equipment.getItemInMainHand();
        if (!Tag.ITEMS_HOES.isTagged(weapon.getType())) return;

        AtomicInteger damageTicks = new AtomicInteger(DAMAGE_TICKS);

        UUID uuid = damaged.getUniqueId();
        if (bleedingEntity.containsKey(uuid)) {
            bleedingEntity.get(uuid).set(DAMAGE_TICKS);
            return;
        }

        bleedingEntity.put(uuid, damageTicks);

        Runnable onRetired = () -> bleedingEntity.remove(uuid);

        double tickDamage = damaged instanceof Player ? TICK_DAMAGE/10 : TICK_DAMAGE;

        damaged.getScheduler().runAtFixedRate(MessyEnchants.instance, bleedTask -> {
            if (damaged.isDead()) {
                bleedingEntity.remove(uuid);
                bleedTask.cancel();
                return;
            }
            int noDamageTick = damaged.getNoDamageTicks();
            double lastDamage = damaged.getLastDamage();

            damaged.damage(TICK_DAMAGE/DAMAGE_TICKS, DamageUtils.getDamageSource(DamageKeys.TRUE_DAMAGE));
            if (damageTicks.decrementAndGet() < 1) {
                bleedingEntity.remove(uuid);
                bleedTask.cancel();
            }

            damaged.setNoDamageTicks(noDamageTick);
            damaged.setLastDamage(lastDamage);
        }, onRetired, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK);
    }
}
