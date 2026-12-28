package dev.messyprincy.messyEnchants.listeners;

import dev.messyprincy.messyEnchants.MessyEnchants;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RiptideListener implements Listener {
    private static final int RIPTIDE_STRENGTH_PER_LEVEL = 2;
    private static final int CHARGE_TICKS = 10;
    private static final int COOLDOWN_TICKS = 90;
    private static final float EXHAUSTION_PER_LEVEL = 4f;
    private static final int MIN_FOOD = 7;

    private record Charge(int startTick, ScheduledTask task) {}

    private final Map<UUID, Charge> charging = new HashMap<>();

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {
        Player player = e.getPlayer();
        Charge charge = charging.remove(player.getUniqueId());
        if (charge != null && charge.task() != null) charge.task().cancel();

        if (e.isSneaking()) {
            startCharging(player);
            return;
        }

        if (charge == null || Bukkit.getCurrentTick() - charge.startTick() < CHARGE_TICKS) return;

        int level = getRiptideLevel(player);
        if (level < 1) return;

        launch(player, level);
    }

    private void startCharging(Player player) {
        if (getRiptideLevel(player) < 1) return;

        int start = Bukkit.getCurrentTick();
        ScheduledTask task = player.getScheduler().runAtFixedRate(MessyEnchants.instance, t -> {
            int ticks = Bukkit.getCurrentTick() - start;
            if (ticks > CHARGE_TICKS || getRiptideLevel(player) < 1) {
                t.cancel();
                return;
            }
            float pitch = 0.5f + 1.5f * ticks / CHARGE_TICKS;
            playSound(player, "block.note_block.pling", 0.5f, pitch);
        }, null, 1L, 1L);

        charging.put(player.getUniqueId(), new Charge(start, task));
    }

    private void launch(Player player, int level) {
        double speed = 0.375 * (level * RIPTIDE_STRENGTH_PER_LEVEL);
        player.setVelocity(player.getLocation().getDirection().multiply(speed));
        player.startRiptideAttack(20, 4f, player.getInventory().getItemInMainHand());
        player.setCooldown(Material.TRIDENT, COOLDOWN_TICKS);

        playSound(player, "item.trident.riptide_" + Math.min(level, 3), 1f, 1f);

        if (player.getGameMode() != GameMode.CREATIVE) {
            player.setExhaustion(player.getExhaustion() + EXHAUSTION_PER_LEVEL * level);
        }
    }

    private void playSound(Player player, String key, float volume, float pitch) {
        Sound sound = Sound.sound(Key.key(key), Sound.Source.PLAYER, volume, pitch);
        player.getWorld().playSound(sound, player);
    }

    private int getRiptideLevel(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.TRIDENT) return 0;
        if (player.isInWater() || player.isInRain()) return 0;
        if (player.hasCooldown(Material.TRIDENT)) return 0;
        if (player.getGameMode() != GameMode.CREATIVE && player.getFoodLevel() < MIN_FOOD) return 0;
        return item.getEnchantmentLevel(Enchantment.RIPTIDE);
    }
}