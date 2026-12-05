package com.example.exampleplugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class ExamplePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Commands: /hello
        registerCommand("hello", "Says hello back to you", new HelloCommand());

        // Listeners: welcome message on join
        getServer().getPluginManager().registerEvents(new JoinListener(), this);

        getLogger().info(getName() + " " + getPluginMeta().getVersion() + " enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info(getName() + " disabled");
    }
}
