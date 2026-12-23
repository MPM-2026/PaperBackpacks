package io.github.theblobfish8.paperbackpacks.Item.Items;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class Backpack_Small extends AbstractBackpack {
	public Backpack_Small(JavaPlugin plugin) {
		super(plugin, "small", "Small Backpack", 27, Material.STICK);
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public InventoryView createInventoryView(Player player) {
		return MenuType.GENERIC_9X3.builder()
				.title(Component.text(backpackName))
				.build(player);
	}

	@Override
	protected void CustomCrafting(PrepareItemCraftEvent event) {
		// unused for small backpacks
	}

	@Override
	protected List<Recipe> generateCraftingRecipes() {
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, itemID + "_recipe"), createRecipeTemplate());
		recipe.shape(
				"SLS",
				"SCS",
				"LLL"
		);
		recipe.setIngredient('S', Material.STRING);
		recipe.setIngredient('L', Material.LEATHER);
		recipe.setIngredient('C', Material.CHEST);

		return List.of(recipe);
	}
}
