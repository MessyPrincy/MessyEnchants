package dev.messyprincy.messyEnchants;

import dev.messyprincy.messyEnchants.damages.DamageKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.items.ItemKeys;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.DamageTypeRegistryEntry;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.event.WritableRegistry;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.DamageTypeTagKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.PostFlattenTagRegistrar;
import io.papermc.paper.tag.PreFlattenTagRegistrar;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.text.Component;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageScaling;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DeathMessageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.NonNull;

import java.util.Set;

@SuppressWarnings("UnstableApiUsage")
class MessyEnchantsBootstrap implements PluginBootstrap {
    private static final EnchantmentRegistryEntry.EnchantmentCost MIN_1 = EnchantmentRegistryEntry.EnchantmentCost.of(41, 0);
    private static final EnchantmentRegistryEntry.EnchantmentCost MAX_1 = EnchantmentRegistryEntry.EnchantmentCost.of(91, 0);
    private static final EnchantmentRegistryEntry.EnchantmentCost MIN_3 = EnchantmentRegistryEntry.EnchantmentCost.of(15, 9);
    private static final EnchantmentRegistryEntry.EnchantmentCost MAX_3 = EnchantmentRegistryEntry.EnchantmentCost.of(65, 9);
    private static final EnchantmentRegistryEntry.EnchantmentCost MIN_5 = EnchantmentRegistryEntry.EnchantmentCost.of(5, 8);
    private static final EnchantmentRegistryEntry.EnchantmentCost MAX_5 = EnchantmentRegistryEntry.EnchantmentCost.of(51, 10);


    @Override
    public void bootstrap(final @NonNull BootstrapContext context) {
        expandSupportedItems(context, EnchantmentKeys.LOOTING, ItemKeys.ALL_WEAPONS);
        expandSupportedItems(context, EnchantmentKeys.SHARPNESS, ItemKeys.SHARPNESS_ITEMS);
        expandSupportedItems(context, EnchantmentKeys.SMITE, ItemKeys.SMITE_BANE_ITEMS);
        expandSupportedItems(context, EnchantmentKeys.BANE_OF_ARTHROPODS, ItemKeys.SMITE_BANE_ITEMS);
        expandSupportedItems(context, EnchantmentKeys.KNOCKBACK, ItemKeys.KNOCKBACK_ITEMS);
        expandSupportedItems(context, EnchantmentKeys.PUNCH, ItemKeys.PUNCH_ITEMS);
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(RegistryKey.ENCHANTMENT),
                event -> composeEnchantments(event.registry(), event));

        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(RegistryKey.DAMAGE_TYPE),
                event -> composeDamages(event.registry(), event));

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.preFlatten(RegistryKey.ITEM),
                event -> registerItemTags(event.registrar()));

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT),
                event -> registerEnchantmentTags(event.registrar()));

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.DAMAGE_TYPE),
                event -> registerDamageTypeTags(event.registrar()));

        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.entryAdd(RegistryKey.ENCHANTMENT)
                        .newHandler(event -> event.builder()
                                .exclusiveWith(RegistrySet.keySet(EnchantmentKeys.PUNCH)))
                        .filter(EnchantmentKeys.KNOCKBACK));

    }

    private void expandSupportedItems(BootstrapContext context,
                                      TypedKey<Enchantment> enchantment,
                                      TagKey<ItemType> items) {
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.entryAdd(RegistryKey.ENCHANTMENT)
                        .newHandler(event -> event.builder()
                                .supportedItems(event.getOrCreateTag(items)))
                        .filter(enchantment));
    }

    private void composeEnchantments(WritableRegistry<Enchantment, EnchantmentRegistryEntry.Builder> registry,
                                     RegistryComposeEvent<Enchantment, EnchantmentRegistryEntry.Builder> event) {
        registry.register(
                EnchantKeys.BORE,
                b -> b.description(Component.text("Bore"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .anvilCost(1)
                        .maxLevel(1)
                        .weight(1)
                        .minimumCost(MIN_1)
                        .maximumCost(MAX_1)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
        );

        registry.register(
                EnchantKeys.LIFESTEAL,
                b -> b.description(Component.text("Lifesteal"))
                        .supportedItems(event.getOrCreateTag(ItemKeys.LIFESTEAL_ITEMS))
                        .anvilCost(1)
                        .maxLevel(3)
                        .weight(1)
                        .minimumCost(MIN_3)
                        .maximumCost(MAX_3)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
        );

        registry.register(
                EnchantKeys.PULL,
                b -> b.description(Component.text("Pull"))
                        .supportedItems(RegistrySet.keySet(ItemTypeKeys.SHIELD))
                        .anvilCost(1)
                        .maxLevel(3)
                        .weight(5)
                        .minimumCost(MIN_3)
                        .maximumCost(MAX_3)
                        .activeSlots(EquipmentSlotGroup.OFFHAND)
        );

        registry.register(
                EnchantKeys.CLEAVING,
                b -> b.description(Component.text("Cleaving"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.AXES))
                        .anvilCost(1)
                        .maxLevel(3)
                        .weight(2)
                        .minimumCost(MIN_3)
                        .maximumCost(MAX_3)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
                        .exclusiveWith(event.getOrCreateTag(EnchantmentTagKeys.EXCLUSIVE_SET_DAMAGE))
        );

        registry.register(
                EnchantKeys.MITIGATE,
                b -> b.description(Component.text("Mitigate"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.CHEST_ARMOR))
                        .anvilCost(1)
                        .maxLevel(5)
                        .weight(1)
                        .minimumCost(MIN_5)
                        .maximumCost(MAX_5)
                        .activeSlots(EquipmentSlotGroup.CHEST)
        );

        registry.register(
                EnchantKeys.EXECUTE,
                b -> b.description(Component.text("Execute"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.HOES))
                        .anvilCost(1)
                        .maxLevel(5)
                        .weight(2)
                        .minimumCost(MIN_5)
                        .maximumCost(MAX_5)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
                        .exclusiveWith(event.getOrCreateTag(EnchantmentTagKeys.EXCLUSIVE_SET_DAMAGE))
        );

        registry.register(
                EnchantKeys.DUAL_WIELD,
                b -> b.description(Component.text("Dual Wield"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.HOES))
                        .anvilCost(1)
                        .maxLevel(1)
                        .weight(1)
                        .minimumCost(MIN_1)
                        .maximumCost(MAX_1)
                        .activeSlots(EquipmentSlotGroup.HAND)
        );

        registry.register(
                EnchantKeys.PERFECTION,
                b -> b.description(Component.text("Perfection"))
                        .supportedItems(event.getOrCreateTag(ItemKeys.CRITICAL_WEAPONS))
                        .anvilCost(1)
                        .maxLevel(1)
                        .weight(1)
                        .minimumCost(MIN_1)
                        .maximumCost(MAX_1)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
        );

        registry.register(
                EnchantKeys.INSIGHT,
                b -> b.description(Component.text("Insight"))
                        .supportedItems(event.getOrCreateTag(ItemKeys.ALL_WEAPONS))
                        .anvilCost(1)
                        .maxLevel(3)
                        .weight(1)
                        .minimumCost(MIN_3)
                        .maximumCost(MAX_3)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
                        .exclusiveWith(RegistrySet.keySet(EnchantmentKeys.LOOTING))
        );

        registry.register(
                EnchantKeys.GIANT_SLAYER,
                b -> b.description(Component.text("Giant Slayer"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.HOES))
                        .anvilCost(1)
                        .maxLevel(5)
                        .weight(2)
                        .minimumCost(MIN_5)
                        .maximumCost(MAX_5)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
                        .exclusiveWith(event.getOrCreateTag(EnchantmentTagKeys.EXCLUSIVE_SET_DAMAGE))
        );

        registry.register(
                EnchantKeys.CAVE_FISHER,
                b -> b.description(Component.text("Cave Fisher"))
                        .supportedItems(RegistrySet.keySet(ItemTypeKeys.FISHING_ROD))
                        .anvilCost(1)
                        .maxLevel(5)
                        .weight(10)
                        .minimumCost(MIN_5)
                        .maximumCost(MAX_5)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
        );
    }

    private void composeDamages(WritableRegistry<DamageType, DamageTypeRegistryEntry.Builder> registry,
                                RegistryComposeEvent<DamageType, DamageTypeRegistryEntry.Builder> event) {
        registry.register(
                DamageKeys.TRUE_DAMAGE,
                b -> b.damageEffect(DamageEffect.HURT)
                        .damageScaling(DamageScaling.NEVER)
                        .deathMessageType(DeathMessageType.DEFAULT)
                        .exhaustion(0.1F)
                        .messageId("true")
        );

        registry.register(
                DamageKeys.DIRECT_DAMAGE,
                b -> b.damageEffect(DamageEffect.HURT)
                        .damageScaling(DamageScaling.NEVER)
                        .deathMessageType(DeathMessageType.DEFAULT)
                        .exhaustion(0.1F)
                        .messageId("direct")
        );
    }

    private void registerItemTags(PreFlattenTagRegistrar<ItemType> registrar) {
        registrar.addToTag(ItemKeys.CRITICAL_WEAPONS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.HOES),
                TagEntry.tagEntry(ItemTypeTagKeys.SWORDS),
                TagEntry.tagEntry(ItemTypeTagKeys.AXES),
                TagEntry.valueEntry(ItemTypeKeys.MACE)
        ));

        registrar.addToTag(ItemKeys.ALL_WEAPONS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.HOES),
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_SHARP_WEAPON),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT),
                TagEntry.valueEntry(ItemTypeKeys.MACE)
        ));

        registrar.addToTag(ItemKeys.SHARPNESS_ITEMS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_SHARP_WEAPON),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT)
        ));

        registrar.addToTag(ItemKeys.SMITE_BANE_ITEMS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_WEAPON),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT)
        ));

        registrar.addToTag(ItemKeys.KNOCKBACK_ITEMS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_MELEE_WEAPON),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT)
        ));

        registrar.addToTag(ItemKeys.PUNCH_ITEMS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_BOW),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT)
        ));

        registrar.addToTag(ItemKeys.LIFESTEAL_ITEMS, Set.of(
                TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_MELEE_WEAPON),
                TagEntry.valueEntry(ItemTypeKeys.TRIDENT)
        ));
    }

    private void registerEnchantmentTags(PostFlattenTagRegistrar<Enchantment> registrar) {
        registrar.addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE,
                Set.of(
                        EnchantKeys.LIFESTEAL,
                        EnchantKeys.CLEAVING,
                        EnchantKeys.MITIGATE,
                        EnchantKeys.PULL,
                        EnchantKeys.EXECUTE,
                        EnchantKeys.GIANT_SLAYER,
                        EnchantKeys.INSIGHT,
                        EnchantKeys.CAVE_FISHER));

        registrar.addToTag(EnchantmentTagKeys.ON_MOB_SPAWN_EQUIPMENT,
                Set.of(
                        EnchantKeys.LIFESTEAL,
                        EnchantKeys.CLEAVING,
                        EnchantKeys.MITIGATE,
                        EnchantKeys.CAVE_FISHER));

        registrar.addToTag(EnchantmentTagKeys.TRADEABLE,
                Set.of(
                        EnchantKeys.EXECUTE,
                        EnchantKeys.CLEAVING,
                        EnchantKeys.GIANT_SLAYER,
                        EnchantKeys.INSIGHT,
                        EnchantKeys.CAVE_FISHER,
                        EnchantKeys.MITIGATE));

        registrar.addToTag(EnchantmentTagKeys.EXCLUSIVE_SET_DAMAGE, Set.of(
                EnchantKeys.CLEAVING,
                EnchantKeys.EXECUTE,
                EnchantKeys.GIANT_SLAYER));
    }

    private void registerDamageTypeTags(PostFlattenTagRegistrar<DamageType> registrar) {
        var trueOnly = Set.of(DamageKeys.TRUE_DAMAGE);

        registrar.addToTag(DamageTypeTagKeys.BYPASSES_ARMOR, trueOnly);
        registrar.addToTag(DamageTypeTagKeys.BYPASSES_EFFECTS, trueOnly);
        registrar.addToTag(DamageTypeTagKeys.NO_KNOCKBACK, trueOnly);
        registrar.addToTag(DamageTypeTagKeys.ALWAYS_HURTS_ENDER_DRAGONS, trueOnly);
        registrar.addToTag(DamageTypeTagKeys.AVOIDS_GUARDIAN_THORNS, trueOnly);
        registrar.addToTag(DamageTypeTagKeys.NO_IMPACT, trueOnly);

        registrar.addToTag(DamageTypeTagKeys.BYPASSES_COOLDOWN,
                Set.of(DamageKeys.TRUE_DAMAGE, DamageKeys.DIRECT_DAMAGE));
    }
}
