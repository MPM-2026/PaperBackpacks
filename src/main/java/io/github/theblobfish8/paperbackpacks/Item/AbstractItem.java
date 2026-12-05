package io.github.theblobfish8.paperbackpacks.Item;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A Generic class to help with item creation and recipe initialization
 */
public abstract class AbstractItem implements Listener {
	/**
	 * Reference to the plugin
	 */
	protected final JavaPlugin plugin;
	/**
	 * ID of the item, used to identify if the item belongs to this plugin
	 */
	public final String itemID;

	/**
	 * The base material of the item, must be a vanilla material type because this is a plugin
	 */
	public final Material material;

	/**
	 * Constructs a new Item with the given item id and base material
	 *
	 * @param plugin   Reference to the plugin
	 * @param itemID   ID of the item
	 * @param material Base material of the item
	 */
	public AbstractItem(JavaPlugin plugin, String itemID, Material material) {
		this.plugin = plugin;
		this.itemID = itemID;
		this.material = material;
	}

	/**
	 * Checks if the {@link ItemStack}'s stored {@code itemID} matches this handler, use this method to determine if
	 * your event should do any further calculation
	 *
	 * @param itemStack The item stack in question
	 * @return True if the item is applicable, otherwise returns false
	 */
	public boolean isApplicable(ItemStack itemStack) {
		if (itemStack == null) return false;
		if (!itemStack.hasItemMeta()) return false;

		ItemMeta meta = itemStack.getItemMeta();
		PersistentDataContainer container = meta.getPersistentDataContainer();

		String persistentID = container.get(new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING);
		return itemID.equals(persistentID);
	}

	/**
	 * Creates a new item stack with the properties configured from {@link #initializeItem}, use when creating a
	 * backpack via command or event, not recipe
	 *
	 * @return The created item stack
	 */
	public ItemStack createItem() {
		return initializeItem(createRecipeTemplate(), null);
	}

	/**
	 * Creates a new item stack with the properties configured from {@link #initializeItem}, with a specified player,
	 * use when creating a backpack via command or event, not recipe
	 *
	 * @return The created item stack
	 */
	public ItemStack createItem(Player player) {
		return initializeItem(createRecipeTemplate(), player);
	}

	/**
	 * Creates a basic custom {@link ItemStack}, just sets the item id, if you want to configure the item further,
	 * override {@link #configureItem}
	 *
	 * @return The created item stack
	 */
	public ItemStack createRecipeTemplate() {
		ItemStack stack = new ItemStack(material);
		ItemMeta meta = stack.getItemMeta();
		meta.getPersistentDataContainer().set(
				new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING, itemID);
		stack.setItemMeta(meta);


		stack.setItemMeta(configureItem(meta));
		return stack;
	}

	/**
	 * Returns the ItemStack, override this method to configure the item's properties such as display name, lore, etc.
	 *
	 * @param meta The ItemMeta to configure
	 * @return The configured ItemMeta
	 */
	protected ItemMeta configureItem(ItemMeta meta) {
		return meta;
	}

	/**
	 * Returns the ItemStack, override this method to initialize more complex behavior when creating an instance of the
	 * {@link ItemStack}, such as setting persistent data
	 *
	 * @param stack  The ItemStack to initialize
	 * @param player The Player to initialize the ItemStack for, may be null
	 * @return The initialized ItemStack
	 */
	protected ItemStack initializeItem(ItemStack stack, @Nullable Player player) {
		return stack;
	}

	/**
	 * Abstract method to generate a recipe for the item, If the item should not have a recipe, return an empty list in
	 * the override
	 *
	 * @return A list of recipes to register
	 */
	protected abstract List<Recipe> generateRecipes();
}
