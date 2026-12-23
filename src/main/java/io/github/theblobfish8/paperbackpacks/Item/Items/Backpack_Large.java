package io.github.theblobfish8.paperbackpacks.Item.Items;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class Backpack_Large extends AbstractBackpack {
	Backpack_Small backpackSmall;

	public Backpack_Large(JavaPlugin plugin) {
		super(plugin, "large", "Large Backpack", 54, Material.BLAZE_ROD);
		backpackSmall = new Backpack_Small(plugin);
	}


	@SuppressWarnings("UnstableApiUsage")
	@Override
	public InventoryView createInventoryView(Player player) {
		return MenuType.GENERIC_9X6.builder()
				.title(Component.text("Large Backpack"))
				.build(player);
	}

	@Override
	protected List<Recipe> generateCraftingRecipes() {
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, itemID + "_recipe"), createRecipeTemplate());
		recipe.shape(
				"SCS",
				"SBS",
				"LLL"
		);

		recipe.setIngredient('C', Material.CHEST);
		recipe.setIngredient('S', Material.STRING);
		recipe.setIngredient('B', backpackSmall.createRecipeTemplate().getType());
		recipe.setIngredient('L', Material.LEATHER);

		return List.of(recipe);
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public void CustomCrafting(PrepareItemCraftEvent event) {
		if (!(event.getRecipe() instanceof ShapedRecipe recipe)) return;

		NamespacedKey recipeKey = new NamespacedKey(plugin, itemID + "_recipe");
		if (!recipe.getKey().equals(recipeKey)) return;

		CraftingInventory inventory = event.getInventory();
		ItemStack center = inventory.getMatrix()[4];

		if (center == null || !backpackSmall.isApplicable(center)) {
			inventory.setResult(null);
			return;
		}

		ItemStack result = createItem();

		byte[] serialized = center.getPersistentDataContainer().get(
				backpackSmall.backpackKey,
				PersistentDataType.BYTE_ARRAY
		);

		if (serialized != null) {
			ItemStack[] contents = ItemStack.deserializeItemsFromBytes(serialized);
			ItemStack[] expanded = Arrays.copyOf(contents, numSlots);

			result.editPersistentDataContainer(pdc -> pdc.set(
					backpackKey,
					PersistentDataType.BYTE_ARRAY,
					ItemStack.serializeItemsAsBytes(expanded)));
		}

		ItemMeta meta = result.getItemMeta();
		CustomModelDataComponent model = meta.getCustomModelDataComponent();
		// set the color
		model.setColors(center.getItemMeta().getCustomModelDataComponent().getColors());
		meta.setCustomModelDataComponent(model);
		result.setItemMeta(meta);

		result.lore(center.lore());
		inventory.setResult(result);
	}
}
