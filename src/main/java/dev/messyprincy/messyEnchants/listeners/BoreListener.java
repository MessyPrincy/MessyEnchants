package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.enchants.EnchantKeys;
import dev.messyprincy.messyEnchants.enchants.EnchantUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class BoreListener implements Listener {
    private static final List<Player> players = new ArrayList<>();

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Player player = e.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL) return;
        if (players.contains(player)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir() || !item.getType().name().endsWith("_PICKAXE")) return;

        int level = EnchantUtils.getLevelOfEnchantment(item, EnchantKeys.BORE);
        if (level < 1) return;

        Block block = e.getBlock();
        if (!block.isPreferredTool(item)) return;

        players.add(player);

        BlockFace face = getFace(player);
        List<Block> blocks = getBlocksAround(block, face, level);
        blocks.remove(block);

        blocks.forEach(b -> {
                    if (b.isPreferredTool(item)) {
                        if (b.getType().isAir()) return;
                        if (b.getType().getHardness() == -1) return;

                        player.breakBlock(b);
                    }
                });

        players.remove(player);
    }

    private static BlockFace getFace(Player player) {
        float pitch = player.getPitch();
        if (pitch > 45) return BlockFace.DOWN;
        if (pitch < -45) return BlockFace.UP;
        return player.getFacing();
    }

    private static List<Block> getBlocksAround(Block center, BlockFace face, int level) {
        List<Block> blocks = new ArrayList<>();

        for (int i = 0; i < level; i++) {
            Block layer = center.getRelative(face, i);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    Block relative;
                    if (face == BlockFace.UP || face == BlockFace.DOWN) relative = layer.getRelative(x, 0, y);
                    else if (face == BlockFace.NORTH || face == BlockFace.SOUTH) relative = layer.getRelative(x, y, 0);
                    else relative = layer.getRelative(0, y, x);
                    if (!blocks.contains(relative)) blocks.add(relative);
                }
            }
        }
        return blocks;
    }
}
