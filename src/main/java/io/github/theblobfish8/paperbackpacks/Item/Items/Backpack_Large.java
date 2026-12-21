package io.github.theblobfish8.paperbackpacks.Item.Items;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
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
				"SLS",
				"SBS",
				"LLL"
		);

		ItemStack smallBackpack = new Backpack_Small(plugin).createRecipeTemplate();

		recipe.setIngredient('S', Material.STRING);
		recipe.setIngredient('B', smallBackpack.getType());
		recipe.setIngredient('L', Material.LEATHER);

		return List.of(recipe);
	}

	@EventHandler
	public void onPrepareCraft(PrepareItemCraftEvent event) {
		if (event.getRecipe() instanceof ShapelessRecipe) {
			return;
		}

		List<ItemStack> craftingItems = new ArrayList<>();
		for (ItemStack stack : event.getInventory().getMatrix()) {
			if (stack == null || stack.getType().isAir()) {
				continue;
			}
			craftingItems.add(stack);
		}

		plugin.getSLF4JLogger().info("hi");
	}
}
