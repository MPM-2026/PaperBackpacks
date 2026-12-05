package io.github.theblobfish8.paperbackpacks.Item;

import io.github.theblobfish8.paperbackpacks.Item.Items.Backpack;
import io.github.theblobfish8.paperbackpacks.Item.Items.Wand;
import io.github.theblobfish8.paperbackpacks.PaperBackpacks;
import org.bukkit.inventory.Recipe;

import java.util.HashSet;
import java.util.Set;

public class CustomItemManager {
	private final PaperBackpacks plugin;
	private final Set<AbstractItem> itemRegistry = new HashSet<>();

	public CustomItemManager(PaperBackpacks plugin) {
		this.plugin = plugin;


		registerHandler(
				new Wand(plugin),
				new Backpack(plugin)
		);

		registerRecipes();
	}

	public void registerHandler(AbstractItem... handlers) {
		for (AbstractItem itemHandler : handlers) {
			this.registerHandler(itemHandler);
		}
	}

	public void registerHandler(AbstractItem itemHandler) {
		itemRegistry.add(itemHandler);
		plugin.registerListener(itemHandler);
	}

	public <T> T getHandler(Class<? extends T> c) {
		for (AbstractItem item : itemRegistry) {
			if (item.getClass().equals(c)) {
				return (T) item;
			}
		}
		return null;
	}

	public AbstractItem getHandler(String itemID) {
		for (AbstractItem item : itemRegistry) {
			if (item.itemID.equals(itemID)) {
				return item;
			}
		}
		return null;
	}

	public void registerRecipes() {
		for (AbstractItem handler : itemRegistry) {
			Recipe recipe = handler.generateRecipe();
			if (recipe != null && !plugin.getServer().addRecipe(recipe)) {
				plugin.getLogger().warning("Failed to register recipe for " + handler.itemID);
			}
		}
	}
}
