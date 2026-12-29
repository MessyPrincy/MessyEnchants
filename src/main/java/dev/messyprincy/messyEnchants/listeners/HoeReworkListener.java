package dev.messyprincy.messyEnchants.listeners;

import com.destroystokyo.paper.ParticleBuilder;
import dev.messyprincy.messyEnchants.MessyEnchants;
import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.damages.DamageUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class HoeReworkListener implements Listener {
    private record HoeStats(double damage, double speed) {}

    private static final Map<Material, HoeStats> HOE_STATS = Map.of(
            Material.WOODEN_HOE,    new HoeStats(1, 0.5),
            Material.GOLDEN_HOE,    new HoeStats(2, 0.5),
            Material.STONE_HOE,     new HoeStats(2, 1.0),
            Material.COPPER_HOE,    new HoeStats(3, 1.0),
            Material.IRON_HOE,      new HoeStats(4, 1.5),
            Material.DIAMOND_HOE,   new HoeStats(5, 2.0),
            Material.NETHERITE_HOE, new HoeStats(6, 2.0));

    private static final int BASE_ATTACK_DAMAGE = 1;
    private static final int BASE_ATTACK_SPEED = 4;
    private static final int HOE_ATTACK_RANGE = 2;
    private static final int MINECRAFT_TICK_BETWEEN_DAMAGE_TICK = 40;
    private static final int DAMAGE_TICKS = 3;

    private static final Map<UUID, AtomicInteger> bleedingEntity = new HashMap<>();

    @EventHandler (ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityEquipmentChanged(EntityEquipmentChangedEvent e) {
        var change = e.getEquipmentChanges().get(EquipmentSlot.HAND);
        if (change == null) return;

        LivingEntity entity = e.getEntity();
        if (!(entity instanceof Player player)) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();
        HoeStats stats = HOE_STATS.get(weapon.getType());
        if (stats == null) return;

        if (weapon.isDataOverridden(DataComponentTypes.ATTACK_ANIMATION)) return;

        weapon.setData(DataComponentTypes.ATTACK_ANIMATION,
                SwingAnimation.swingAnimation()
                        .type(SwingAnimation.Animation.STAB)
                        .duration((int) Math.round(20 / stats.speed()))
                        .build());

        weapon.setData(DataComponentTypes.ATTACK_RANGE,
                AttackRange.attackRange().maxReach(HOE_ATTACK_RANGE).build());

        weapon.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.itemAttributes()
                        .addModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                                NamespacedKey.minecraft("base_attack_damage"),
                                stats.damage() - BASE_ATTACK_DAMAGE,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND))
                        .addModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                                NamespacedKey.minecraft("base_attack_speed"),
                                stats.speed() - BASE_ATTACK_SPEED,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND))
                        .build());
    }

    @SuppressWarnings({"UnstableApiUsage", "deprecation"})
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
        HoeStats stats = HOE_STATS.get(weapon.getType());
        if (stats == null) return;

        AtomicInteger damageTicks = new AtomicInteger(DAMAGE_TICKS);

        UUID uuid = damaged.getUniqueId();
        if (handleBleedingMap(uuid, damageTicks)) return;

        double tickDamage = damaged instanceof Player ? stats.damage/10 : stats.damage;
        Runnable onRetired = () -> bleedingEntity.remove(uuid);

        damaged.getScheduler().runAtFixedRate(MessyEnchants.instance, bleedTask -> {
            if (damaged.isDead()) {
                bleedingEntity.remove(uuid);
                bleedTask.cancel();
                return;
            }
            int noDamageTick = damaged.getNoDamageTicks();
            double lastDamage = damaged.getLastDamage();

            damaged.damage(tickDamage/DAMAGE_TICKS, DamageUtils.getDamageSource(DamageKeys.TRUE_DAMAGE, damager));
            bleedParticles(damaged, (int) Math.round(tickDamage)).receivers(32, true).spawn();

            if (damageTicks.decrementAndGet() < 1) {
                bleedingEntity.remove(uuid);
                bleedTask.cancel();
            }

            damaged.setNoDamageTicks(noDamageTick);
            damaged.setLastDamage(lastDamage);
        }, onRetired, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK, MINECRAFT_TICK_BETWEEN_DAMAGE_TICK);
    }

    private static ParticleBuilder bleedParticles(LivingEntity target, int damage) {
        return Particle.INSTANT_EFFECT.builder()
                .location(target.getLocation().add(0, target.getHeight() / 2, 0))
                .color(Color.RED.getRGB())
                .offset(0.5, 0.2, -.5)
                .count(damage);
    }

    public static boolean handleBleedingMap(UUID uuid, AtomicInteger damageTicks) {
        if (bleedingEntity.containsKey(uuid)) {
            bleedingEntity.get(uuid).set(DAMAGE_TICKS);
            return true;
        }

        bleedingEntity.put(uuid, damageTicks);
        return false;
    }
}
