package io.github.theblobfish8.paperbackpacks.Item.Items;

import io.github.theblobfish8.paperbackpacks.Item.AbstractItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Random;

/**
 * Example implementation of a fairly simple item using the ItemManager
 */
public class Wand extends AbstractItem {

	public Wand(JavaPlugin plugin) {
		// itemID is what identifies the item in the ItemManager, and in this example is also used as the item's name
		// itemID has to be alphanumeric characters, and cannot contain spaces.
		// it gets converted to lowercase to be used as the id

		// Material is the base material of the item, it gets its initial properties from this item such as name, and icon
		super(plugin, "Wand", Material.STICK);
	}

	@Override
	protected ItemMeta configureItem(ItemMeta meta) {
		// use this method to configure the item's meta, which are things like name, lore, color.
		// https://hub.spigotmc.org/javadocs/spigot/org/bukkit/inventory/meta/ItemMeta.html
		// another method might be added in the future to manipulate the paper equivalent of ItemMeta
		// Components are how Minecraft renders text
		// https://docs.papermc.io/paper/dev/component-api/introduction/
		meta.displayName(Component.text("Wand", NamedTextColor.AQUA)
				.decoration(TextDecoration.ITALIC, false));
		meta.lore(List.of(Component.text("Does cool stuff", NamedTextColor.GRAY)));

		// make sure to return the modified meta at the end or all your changes won't apply
		return meta;
	}

	@Override
	protected List<Recipe> generateRecipes() {
		// This method gets called when the item is registered
		// put all recipes to craft this item in here
		// https://docs.papermc.io/paper/dev/recipes/
		// supports both shaped and shapeless recipes
		// if you don't want the item to be craftable, return an empty list
		ShapelessRecipe recipe = new ShapelessRecipe(new NamespacedKey(plugin, "wand_recipe"), createRecipeTemplate());

		recipe.addIngredient(1, Material.STICK);
		recipe.addIngredient(1, Material.GOLD_INGOT);

		return List.of(recipe);
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		// this method runs whenever an item is interacted with, not just your item
		// https://docs.papermc.io/paper/dev/event-listeners/
		// AbstractItem already implements listener
		Player player = event.getPlayer();
		ItemStack item = player.getInventory().getItemInMainHand();

		// use isApplicable(item) to determine if the item is your custom item
		// otherwise your method will be called when it shouldn't be
		// could also affect performance
		if (!isApplicable(item)) return;

		Random rand = new Random();
		for (int i = 0; i < 10; i++) {
			player.getWorld().strikeLightning(player.getLocation().add(rand.nextInt(-10, 10), rand.nextInt(-10, 10), rand.nextInt(-10, 10)));
		}
	}
}
