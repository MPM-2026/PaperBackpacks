package io.github.theblobfish8.paperbackpacks.Item.Items;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class Backpack_Large extends AbstractBackpack {
	public Backpack_Large(JavaPlugin plugin) {
		super(plugin, "large", "Large Backpack", 54, Material.STICK);
	}

	@Override
	public InventoryView createInventoryView(Player player) {
		return MenuType.GENERIC_9X6.builder()
				.title(Component.text("Large Backpack"))
				.build(player);
	}

	@Override
	protected List<Recipe> generateRecipes() {
		return List.of();
	}
}
