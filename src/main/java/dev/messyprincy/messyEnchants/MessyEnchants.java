package dev.messyprincy.messyEnchants;

import dev.messyprincy.messyEnchants.listeners.BoreListener;
import dev.messyprincy.messyEnchants.listeners.LifestealListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class MessyEnchants extends JavaPlugin {
    public static MessyEnchants instance;

    @Override
    public void onEnable() {
        instance = this;

        getServer().getPluginManager().registerEvents(new BoreListener(), instance);
        getServer().getPluginManager().registerEvents(new LifestealListener(), instance);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
