package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class CaveFisherListener implements Listener {
    private static final double ORE_CHANCE_PER_LEVEL = 0.12;
    private static final double COMMON_WEIGHT = 63.0;
    private static final double UNCOMMON_WEIGHT = 32.0;
    private static final double RARE_WEIGHT = 5.0;
    private static final double COMMON_WEIGHT_REDUCTION_PER_LEVEL = 8.0;
    private static final double UNCOMMON_WEIGHT_ADDITION_PER_LEVEL = 5.0;
    private static final double RARE_WEIGHT_ADDITION_PER_LEVEL = 3.0;

    @EventHandler (ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        Player player = e.getPlayer();
        int level = EnchantUtils.getLevel(player.getInventory().getItemInMainHand(), EnchantKeys.CAVE_FISHER);
        if (level < 1) return;

        Location location = player.getLocation();
        if (location.getBlock().getType() != Material.CAVE_AIR && location.getBlockY() > 40) return;

        double oreChance = ORE_CHANCE_PER_LEVEL * level;

        if (ThreadLocalRandom.current().nextDouble() > oreChance) return;

        Entity entity = e.getCaught();
        if (!(entity instanceof Item item)) return;

        ItemStack ore = rollOre(level);
        item.setItemStack(ore);
    }

    private static ItemStack rollOre(int level) {
        double commonWeight = Math.max(0.0, COMMON_WEIGHT - (level * COMMON_WEIGHT_REDUCTION_PER_LEVEL));
        double uncommonWeight = Math.max(0.0, UNCOMMON_WEIGHT  + (level * UNCOMMON_WEIGHT_ADDITION_PER_LEVEL));
        double rareWeight = Math.max(0.0, RARE_WEIGHT + (level * RARE_WEIGHT_ADDITION_PER_LEVEL));

        double totalWeight = commonWeight + uncommonWeight + rareWeight;
        if (totalWeight <= 0.0) {
            return rollCommonOre(level);
        }

        double roll = ThreadLocalRandom.current().nextDouble() * totalWeight;

        if (roll < commonWeight) {
            return rollCommonOre(level);
        } else if (roll < commonWeight + uncommonWeight) {
            return rollUncommonOre(level);
        } else {
            return rollRareOre(level);
        }
    }

    private static ItemStack rollCommonOre(int level) {
        Material[] commonOres = {
                Material.COAL,
                Material.COPPER_INGOT,
                Material.IRON_INGOT
        };

        Material ore = commonOres[ThreadLocalRandom.current().nextInt(commonOres.length)];
        int amount = ThreadLocalRandom.current().nextInt(level * 3);
        return new ItemStack(ore, amount);
    }

    private static ItemStack rollUncommonOre(int level) {
        Material[] uncommonOres = {
                Material.GOLD_INGOT,
                Material.REDSTONE,
                Material.LAPIS_LAZULI
        };

        Material ore = uncommonOres[ThreadLocalRandom.current().nextInt(uncommonOres.length)];
        int amount = ThreadLocalRandom.current().nextInt(level * 2);
        return new ItemStack(ore, amount);
    }

    private static ItemStack rollRareOre(int level) {
        Material[] uncommonOres = {
                Material.EMERALD,
                Material.DIAMOND
        };

        Material ore = uncommonOres[ThreadLocalRandom.current().nextInt(uncommonOres.length)];
        int amount = ThreadLocalRandom.current().nextInt(level);
        return new ItemStack(ore, amount);
    }
}
