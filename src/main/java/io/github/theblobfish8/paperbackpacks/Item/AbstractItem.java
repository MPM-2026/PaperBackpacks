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

public abstract class AbstractItem implements Listener {
	protected final JavaPlugin plugin;
	public final String itemID;
	public final Material material;

	public AbstractItem(JavaPlugin plugin, String itemID, Material material) {
		this.plugin = plugin;
		this.itemID = itemID;
		this.material = material;
	}

	public boolean isApplicable(ItemStack itemStack) {
		if (itemStack == null) return false;
		if (!itemStack.hasItemMeta()) return false;

		ItemMeta meta = itemStack.getItemMeta();
		PersistentDataContainer container = meta.getPersistentDataContainer();

		String persistentID = container.get(new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING);
		return itemID.equals(persistentID);
	}

	public ItemStack getItem(Player player) {
		ItemStack stack = new ItemStack(material);
		ItemMeta meta = stack.getItemMeta();

		PersistentDataContainer container = meta.getPersistentDataContainer();
		container.set(new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING, itemID);

		stack.setItemMeta(meta);

		return generateItem(stack, player);
	}

	public ItemStack getTemplate() {
		ItemStack stack = new ItemStack(material);
		ItemMeta meta = stack.getItemMeta();
		meta.getPersistentDataContainer().set(
				new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING, itemID);
		stack.setItemMeta(meta);
		return configureTemplate(stack);
	}

	protected ItemStack configureTemplate(ItemStack stack) {
		return stack;
	}

	protected abstract ItemStack generateItem(ItemStack itemStack, Player player);

	protected abstract Recipe generateRecipe();
}
