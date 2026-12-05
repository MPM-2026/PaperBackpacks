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
		super(plugin, "Wand", Material.STICK);
	}

	@Override
	protected ItemMeta configureItem(ItemMeta meta) {

		meta.displayName(Component.text("Wand", NamedTextColor.AQUA)
				.decoration(TextDecoration.ITALIC, false));
		meta.lore(List.of(Component.text("Does cool stuff", NamedTextColor.GRAY)));

		return meta;
	}

	@Override
	protected List<Recipe> generateRecipes() {
		ShapelessRecipe recipe = new ShapelessRecipe(new NamespacedKey(plugin, "wand_recipe"), createRecipeTemplate());

		recipe.addIngredient(1, Material.STICK);
		recipe.addIngredient(1, Material.GOLD_INGOT);

		return List.of(recipe);
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		Player player = event.getPlayer();
		ItemStack item = player.getInventory().getItemInMainHand();

		if (!isApplicable(item)) return;

		Random rand = new Random();
		for (int i = 0; i < 10; i++) {
			player.getWorld().strikeLightning(player.getLocation().add(rand.nextInt(-10, 10), rand.nextInt(-10, 10), rand.nextInt(-10, 10)));
		}
	}
}
