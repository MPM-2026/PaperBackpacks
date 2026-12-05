package io.github.theblobfish8.paperbackpacks.Item.Items;

import io.github.theblobfish8.paperbackpacks.Item.AbstractItem;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Backpack extends AbstractItem {
	NamespacedKey backpackKey;
	NamespacedKey uuidKey;

	record Session(int slot, UUID uuid) {
	}

	private final Map<Inventory, Session> sessions = new HashMap<>();

	public Backpack(JavaPlugin plugin) {
		super(plugin, "backpack", Material.STICK);
		backpackKey = new NamespacedKey(plugin, "backpack");
		uuidKey = new NamespacedKey(plugin, "uuid");
	}

	@Override
	protected ItemStack generateItem(ItemStack itemStack, Player player) {

		itemStack.editPersistentDataContainer(pdc -> {
			pdc.set(uuidKey, PersistentDataType.STRING, UUID.randomUUID().toString());
		});


		return itemStack;
	}

	@Override
	public ItemStack configureTemplate(ItemStack stack) {
		ItemMeta meta = stack.getItemMeta();
		meta.displayName(Component.text("Backpack").decoration(TextDecoration.ITALIC, false));
		meta.setMaxStackSize(1);
		stack.setItemMeta(meta);

		return stack;
	}

	@Override
	protected Recipe generateRecipe() {
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, "backpack"), getTemplate());
		recipe.shape(
				"SLS",
				"SCS",
				"LLL"
		);
		recipe.setIngredient('S', Material.STRING);
		recipe.setIngredient('L', Material.LEATHER);
		recipe.setIngredient('C', Material.CHEST);

		return recipe;
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		Player player = event.getPlayer();
		ItemStack itemStack = event.getItem();

		if (!event.getAction().isRightClick()) return;
		if (!isApplicable(itemStack)) return;

		String id = itemStack.getPersistentDataContainer().get(uuidKey, PersistentDataType.STRING);
		if (id == null) {
			id = UUID.randomUUID().toString();
			String newid = id;
			itemStack.editPersistentDataContainer(pdc -> {
				pdc.set(uuidKey, PersistentDataType.STRING, newid);
			});

			if (event.getHand() == EquipmentSlot.OFF_HAND) {
				player.getInventory().setItemInOffHand(itemStack);
			} else {
				player.getInventory().setItemInMainHand(itemStack);
			}
		}

		UUID openUUID = UUID.fromString(id);
		PersistentDataContainerView pdcv = itemStack.getPersistentDataContainer();

		InventoryView view = MenuType.GENERIC_9X3.builder()
				.title(Component.text("Backpack"))
				.build(player);

		byte[] serialized = pdcv.getOrDefault(backpackKey, PersistentDataType.BYTE_ARRAY, createEmptyInventory());
		ItemStack[] contents = ItemStack.deserializeItemsFromBytes(serialized);
		view.getTopInventory().setContents(contents);

		int slot = event.getHand() == EquipmentSlot.OFF_HAND ? 40 : player.getInventory().getHeldItemSlot();
		sessions.put(view.getTopInventory(), new Session(slot, openUUID));

		view.open();
	}

	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		Session session = sessions.get(event.getInventory());
		if (session == null) return;

		Player player = (Player) event.getPlayer();
		ItemStack item = player.getInventory().getItem(session.slot());
		if (!isApplicable(item)) return;

		assert item != null;
		PersistentDataContainerView pdcv = item.getPersistentDataContainer();
		String savedUUID = pdcv.get(uuidKey, PersistentDataType.STRING);

		if (!session.uuid().toString().equals(savedUUID)) return;

		ItemStack[] contents = event.getInventory().getContents();
		byte[] serialized = ItemStack.serializeItemsAsBytes(contents);
		item.editPersistentDataContainer(pdc -> {
			pdc.set(backpackKey, PersistentDataType.BYTE_ARRAY, serialized);
		});

		sessions.remove(event.getInventory());
	}

	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		// also prevent the player from moving the currently open backpack
		InventoryView backpack = event.getView();
		Session session = sessions.get(backpack.getTopInventory());
		if (session == null) return;

		Player player = (Player) event.getWhoClicked();
		boolean clickedOpenSlot = event.getClickedInventory() == player.getInventory() && event.getSlot() == session.slot();
		boolean swappedHotbarSlot = event.getHotbarButton() == session.slot();
		boolean swappedOffhandSlot = event.getClick() == ClickType.SWAP_OFFHAND && session.slot() == 40;

		if (clickedOpenSlot || swappedHotbarSlot || swappedOffhandSlot) {
			event.setCancelled(true);
			return;
		}

		ItemStack movedItem = getMovedItem(event, backpack);

		if (movedItem != null &&
				(isApplicable(movedItem) ||
						Tag.ITEMS_BUNDLES.isTagged(movedItem.getType()) ||
						Tag.SHULKER_BOXES.isTagged(movedItem.getType())))
			event.setCancelled(true);
	}

	private static @Nullable ItemStack getMovedItem(InventoryClickEvent event, InventoryView backpack) {
		boolean clickedBackpack = event.getClickedInventory() == backpack.getTopInventory();
		ItemStack movedItem = switch (event.getAction()) {
			case PLACE_ALL, PLACE_SOME, PLACE_ONE, SWAP_WITH_CURSOR -> clickedBackpack ? event.getCursor() : null;
			case MOVE_TO_OTHER_INVENTORY -> clickedBackpack ? null : event.getCurrentItem();
			case HOTBAR_SWAP -> {
				if (!clickedBackpack) {
					yield null;
				}
				PlayerInventory inventory = event.getWhoClicked().getInventory();
				yield event.getHotbarButton() == -1
						? inventory.getItemInOffHand()
						: inventory.getItem(event.getHotbarButton());
			}
			default -> null;
		};
		return movedItem;
	}

	@EventHandler
	public void onInventoryDrag(InventoryDragEvent event) {
		InventoryView view = event.getView();
		Session session = sessions.get(view.getTopInventory());
		if (session == null) return;

		Player player = (Player) event.getWhoClicked();
		ItemStack draggedItem = event.getOldCursor();
		boolean forbidden = isApplicable(draggedItem)
				|| Tag.ITEMS_BUNDLES.isTagged(draggedItem.getType())
				|| Tag.SHULKER_BOXES.isTagged(draggedItem.getType());

		for (int rawSlot : event.getRawSlots()) {
			boolean openBackpackSlot = view.getInventory(rawSlot) == player.getInventory()
					&& view.convertSlot(rawSlot) == session.slot();
			boolean insideBackpack = rawSlot < view.getTopInventory().getSize();

			if (openBackpackSlot || (insideBackpack && forbidden)) {
				event.setCancelled(true);
				return;
			}
		}
	}

	private byte[] createEmptyInventory() {
		ItemStack[] empty = new ItemStack[27];
		return ItemStack.serializeItemsAsBytes(empty);
	}
}
