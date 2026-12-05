package io.github.theblobfish8.paperbackpacks.Item.Items;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class Backpack_Large extends AbstractBackpack {
	public Backpack_Large(JavaPlugin plugin) {
		super(plugin, "large", "Large Backpack", 54, Material.BLAZE_ROD);
	}

	@Override
	public InventoryView createInventoryView(Player player) {
		return MenuType.GENERIC_9X6.builder()
				.title(Component.text("Large Backpack"))
				.build(player);
	}

	@Override
	protected List<Recipe> generateRecipes() {
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, itemID + "_recipe"), createRecipeTemplate());
		recipe.shape(
				"SCS",
				"SBS",
				"LLL"
		);

		ItemStack smallBackpack = new Backpack_Small(plugin).createRecipeTemplate();

		recipe.setIngredient('S', Material.STRING);
		recipe.setIngredient('C', Material.CHEST);
		recipe.setIngredient('B', RecipeChoice.exactChoice(smallBackpack));
		recipe.setIngredient('L', Material.LEATHER);

		return List.of(recipe);
	}
}
