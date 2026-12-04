package io.github.theblobfish8.testpaper;

import io.github.theblobfish8.testpaper.Item.CustomItemManager;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class TestPaper extends JavaPlugin implements Listener {
    public CustomItemManager customItemManager;

    @Override
    public void onEnable() {
        this.customItemManager = new CustomItemManager(this);

        registerListener(this);

        // Commands: /hello
        registerCommand("hello", "Says hello back to you", new HelloCommand(customItemManager));

        // Listeners: welcome message on join
        getServer().getPluginManager().registerEvents(new JoinListener(), this);

        getLogger().info(getName() + " " + getPluginMeta().getVersion() + " enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info(getName() + " disabled");
    }

    public void registerListener(Listener... listeners) {
        for (Listener listener : listeners) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
    }
}
