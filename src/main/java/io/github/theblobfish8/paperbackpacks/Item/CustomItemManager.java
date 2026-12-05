package io.github.theblobfish8.paperbackpacks.Item;

import io.github.theblobfish8.paperbackpacks.Item.Items.Backpack_Large;
import io.github.theblobfish8.paperbackpacks.Item.Items.Backpack_Small;
import io.github.theblobfish8.paperbackpacks.Item.Items.Wand;
import io.github.theblobfish8.paperbackpacks.PaperBackpacks;
import org.bukkit.inventory.Recipe;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Class to manage custom items, handles registering them and their recipes in the plugin
 */
public class CustomItemManager {
	/**
	 * Main plugin class, used to register listeners and recipes
	 */
	private final PaperBackpacks plugin;

	/**
	 * Set of all registered items
	 */
	private final Set<AbstractItem> itemRegistry = new HashSet<>();

	/**
	 * Constructor for the item manager, to add your item to the plugin, add a new instance of your AbstractItem to the
	 * registerHandler method
	 *
	 * @param plugin Main plugin class
	 */
	public CustomItemManager(PaperBackpacks plugin) {
		this.plugin = plugin;

		// ADD ITEMS HERE ==============================================================================================
		registerHandler(
				new Wand(plugin),
				new Backpack_Small(plugin),
				new Backpack_Large(plugin)
		);
	}

	/**
	 * Registers a list of item handlers
	 *
	 * @param handlers List of handlers to register
	 */
	public void registerHandler(AbstractItem... handlers) {
		for (AbstractItem itemHandler : handlers) {
			this.registerHandler(itemHandler);
		}
	}

	/**
	 * Registers an individual handler by adding it to the local registry, then registers its listeners and recipes with
	 * the plugin
	 *
	 * @param itemHandler The Item to register
	 */
	public void registerHandler(AbstractItem itemHandler) {
		if (!itemRegistry.add(itemHandler)) return;
		plugin.registerListener(itemHandler);
		registerRecipes(itemHandler);
	}

	/**
	 * Gets the handler of the who's class exactly matches the given type ignoring subclasses
	 *
	 * @param c   Class to get the handler of
	 * @param <T> The type of
	 * @return The handler, or null if not found
	 */
	@SuppressWarnings("unused")
	public <T> T getHandler(Class<? extends T> c) {
		for (AbstractItem item : itemRegistry) {
			if (item.getClass().equals(c)) {
				//noinspection unchecked
				return (T) item;
			}
		}
		return null;
	}

	/**
	 * Gets an item handler by its string based itemID
	 *
	 * @param itemID The itemID
	 * @return the item handler, or null if not found
	 */
	@SuppressWarnings("unused")
	public AbstractItem getHandler(String itemID) {
		for (AbstractItem item : itemRegistry) {
			if (item.itemID.equals(itemID)) {
				return item;
			}
		}
		return null;
	}

	/**
	 * An Internal Method that registers all of the recipes for all registered items
	 */
	private void registerRecipes(AbstractItem itemHandler) {
		List<Recipe> recipes = itemHandler.generateRecipes();
		for (Recipe recipe : recipes) {
			if (recipe != null && !plugin.getServer().addRecipe(recipe)) {
				plugin.getLogger().warning("Failed to register recipe for " + itemHandler.itemID);
			}
		}
	}
}
