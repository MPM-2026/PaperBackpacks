package io.github.theblobfish8.paperbackpacks;

import io.github.theblobfish8.paperbackpacks.Item.CustomItemManager;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class PaperBackpacks extends JavaPlugin implements Listener {
	public CustomItemManager customItemManager;

	@Override
	public void onEnable() {
		this.customItemManager = new CustomItemManager(this);

		registerListener(this);

		getServer().getPluginManager().registerEvents(new ResourcePackListener(this), this);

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
