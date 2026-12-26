package dev.messyprincy.messyEnchants;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.event.WritableRegistry;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.tag.PostFlattenTagRegistrar;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;

import java.util.Set;


class MessyEnchantsBootstrap implements PluginBootstrap {
    private static final EnchantmentRegistryEntry.EnchantmentCost MIN_3 = EnchantmentRegistryEntry.EnchantmentCost.of(15, 9);
    private static final EnchantmentRegistryEntry.EnchantmentCost MAX_3 = EnchantmentRegistryEntry.EnchantmentCost.of(65, 9);


    @Override
    public void bootstrap(final BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(RegistryKey.ENCHANTMENT), event -> {
            registerAllEnchantments(event.registry(), event);
        });

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), event -> {
            registerAllTags(event.registrar());
        });
    }

    private void registerAllEnchantments(WritableRegistry<Enchantment, EnchantmentRegistryEntry.Builder> registry,
                                         RegistryComposeEvent<Enchantment, EnchantmentRegistryEntry.Builder> event) {
        registry.register(
                EnchantKeys.BORE,
                b -> b.description(Component.text("Bore"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .anvilCost(1)
                        .maxLevel(1)
                        .weight(10)
                        .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(41, 0))
                        .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(91, 0))
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
        );

        registry.register(
                EnchantKeys.LIFESTEAL,
                b -> b.description(Component.text("Lifesteal"))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_MELEE_WEAPON))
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
    }

    private void registerAllTags(PostFlattenTagRegistrar registrar) {
        registrar.addToTag(
                EnchantmentTagKeys.IN_ENCHANTING_TABLE,
                Set.of(EnchantKeys.LIFESTEAL,
                        EnchantKeys.PULL,
                        EnchantKeys.CLEAVING)
        );

        registrar.addToTag(
                EnchantmentTagKeys.ON_MOB_SPAWN_EQUIPMENT,
                Set.of(EnchantKeys.LIFESTEAL,
                        EnchantKeys.CLEAVING)
        );

        registrar.addToTag(
                EnchantmentTagKeys.TRADEABLE,
                Set.of(EnchantKeys.CLEAVING)
        );

        registrar.addToTag(EnchantmentTagKeys.EXCLUSIVE_SET_DAMAGE,
                Set.of(EnchantKeys.CLEAVING)
        );
    }
}
