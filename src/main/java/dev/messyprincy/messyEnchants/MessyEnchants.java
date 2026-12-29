package dev.messyprincy.messyEnchants;

import dev.messyprincy.messyEnchants.listeners.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class MessyEnchants extends JavaPlugin {
    public static MessyEnchants instance;

    @Override
    public void onEnable() {
        instance = this;

        getServer().getPluginManager().registerEvents(new BoreListener(), instance);
        getServer().getPluginManager().registerEvents(new LifestealListener(), instance);
        getServer().getPluginManager().registerEvents(new PullListener(), instance);
        getServer().getPluginManager().registerEvents(new CleavingListener(), instance);
        getServer().getPluginManager().registerEvents(new MitigateListener(), instance);
        getServer().getPluginManager().registerEvents(new ExecuteListener(), instance);
        getServer().getPluginManager().registerEvents(new DualWieldListener(), instance);
        getServer().getPluginManager().registerEvents(new PerfectionListener(), instance);
        getServer().getPluginManager().registerEvents(new InsightListener(), instance);
        getServer().getPluginManager().registerEvents(new TridentReworkListener(), instance);
        getServer().getPluginManager().registerEvents(new ImpalingListener(), instance);
        getServer().getPluginManager().registerEvents(new ChannelingListener(), instance);
        getServer().getPluginManager().registerEvents(new HoeReworkListener(), instance);
        getServer().getPluginManager().registerEvents(new PunchListener(), instance);
        getServer().getPluginManager().registerEvents(new RiptideListener(), instance);
        getServer().getPluginManager().registerEvents(new GiantSlayerEnchant(), instance);
        getServer().getPluginManager().registerEvents(new CaveFisherListener(), instance);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
