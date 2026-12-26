package io.github.theblobfish8.paperbackpacks.Item.Items;

import io.github.theblobfish8.paperbackpacks.Item.AbstractItem;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.util.*;


public abstract class AbstractBackpack extends AbstractItem {
	/**
	 * Backpack item key, same for every backpack
	 */
	NamespacedKey backpackKey;

	/**
	 * Backpack unique identifier, used to differentiate backpacks
	 */
	NamespacedKey uuidKey;

	/**
	 * Key of the backpack closed sprite
	 */
	NamespacedKey backpackSpriteKey;

	/**
	 * Key of the backpack open sprite
	 */
	NamespacedKey openBackpackSpriteKey;

	NamespacedKey legacyBackpackKey;

	NamespacedKey legacyUuidKey;

	/**
	 * Pretty print name of the backpack
	 */
	String backpackName;

	/**
	 * Number of slots in the backpack
	 */
	int numSlots;

	/**
	 * Simple record to hold information about currently open backpacks
	 *
	 * @param slot slot number the backpack is in
	 * @param uuid UUID of the backpack
	 */
	record Session(int slot, UUID uuid) {
	}

	/**
	 * Holds all the records about open backpacks
	 */
	private final Map<Inventory, Session> activeSessions = new HashMap<>();

	/**
	 * Creates a backpack
	 *
	 * @param plugin       Reference to the plugin
	 * @param id           String id of the backpack, must be lowercase
	 * @param backpackName Pretty name of the backpack that is displayed
	 * @param numSlots     Number of slots the backpack has
	 * @param material     Base material of the backpack
	 */
	public AbstractBackpack(JavaPlugin plugin, String id, String backpackName, int numSlots, Material material) {
		super(plugin, "backpack_" + id, material);
		this.backpackName = backpackName;
		this.numSlots = numSlots;

		backpackKey = new NamespacedKey(plugin, "backpack_contents");
		uuidKey = new NamespacedKey(plugin, "backpack_uuid");

		legacyBackpackKey = new NamespacedKey(plugin, "backpack_" + id);
		legacyUuidKey = new NamespacedKey(plugin, "uuid_backpack" + id);

		backpackSpriteKey = new NamespacedKey(plugin, itemID);
		openBackpackSpriteKey = new NamespacedKey(plugin, itemID + "_open");
	}

	@Override
	protected ItemMeta configureItem(ItemMeta meta) {
		meta.displayName(Component.text(backpackName).decoration(TextDecoration.ITALIC, false));
		meta.setMaxStackSize(1);

		meta.setItemModel(backpackSpriteKey);

		return meta;
	}

	@Override
	protected ItemStack initializeItem(ItemStack stack, Player player) {
		stack.editPersistentDataContainer(pdc ->
				pdc.set(uuidKey, PersistentDataType.STRING, UUID.randomUUID().toString()));

		return stack;
	}

	protected void migrateBackpack(ItemStack item) {
		PersistentDataContainerView veiw = item.getPersistentDataContainer();

		// only apply to old backpacks
		if (!veiw.has(legacyBackpackKey) && !veiw.has(legacyUuidKey)) {
			return;
		}

		item.editPersistentDataContainer(pdc -> {
			if (pdc.has(legacyBackpackKey, PersistentDataType.BYTE_ARRAY) && !pdc.has(backpackKey)) {
				byte[] contents = pdc.get(legacyBackpackKey, PersistentDataType.BYTE_ARRAY);

				pdc.set(backpackKey, PersistentDataType.BYTE_ARRAY, contents);
				pdc.remove(legacyBackpackKey);
			}

			if (pdc.has(legacyUuidKey, PersistentDataType.STRING) && !pdc.has(uuidKey)) {
				String uuid = pdc.get(legacyUuidKey, PersistentDataType.STRING);

				pdc.set(uuidKey, PersistentDataType.STRING, uuid);
				pdc.remove(legacyUuidKey);
			}
		});
	}

	@SuppressWarnings("UnstableApiUsage")
	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		Player player = event.getPlayer();
		ItemStack itemStack = event.getItem();

		// Checks to make sure this is a backpack
		if (itemStack == null) return;
		if (!event.getAction().isRightClick()) return;
		if (!isApplicable(itemStack)) return;

		migrateBackpack(itemStack);

		PersistentDataContainerView pdcv = itemStack.getPersistentDataContainer();
		String id = pdcv.get(uuidKey, PersistentDataType.STRING);

		ItemMeta meta = itemStack.getItemMeta();
		meta.setItemModel(openBackpackSpriteKey);
		CustomModelDataComponent model = meta.getCustomModelDataComponent();
		meta.setCustomModelDataComponent(model);
		itemStack.setItemMeta(meta);

		// create a new backpack inventory if there isn't one already found
		if (id == null) {
			id = UUID.randomUUID().toString();
			String newID = id;
			itemStack.editPersistentDataContainer(pdc ->
					pdc.set(uuidKey, PersistentDataType.STRING, newID));

			if (event.getHand() == EquipmentSlot.OFF_HAND) {
				player.getInventory().setItemInOffHand(itemStack);
			} else {
				player.getInventory().setItemInMainHand(itemStack);
			}
		}

		UUID openUUID = UUID.fromString(id);

		InventoryView view = createInventoryView(player);

		// load the backpack contents from the persistent data store
		byte[] serialized = pdcv.getOrDefault(backpackKey, PersistentDataType.BYTE_ARRAY, createEmptyInventory());
		ItemStack[] contents = ItemStack.deserializeItemsFromBytes(serialized);
		view.getTopInventory().setContents(contents);

		int slot = event.getHand() == EquipmentSlot.OFF_HAND ? 40 : player.getInventory().getHeldItemSlot();
		activeSessions.put(view.getTopInventory(), new Session(slot, openUUID));

		view.open();
	}

	/**
	 * Creates the custom inventory view for when the backpack is opened
	 *
	 * @param player Player that opened the backpack
	 * @return A fully built but not opened inventory view
	 */
	public abstract InventoryView createInventoryView(Player player);

	@SuppressWarnings("UnstableApiUsage")
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		// if there are no open backpacks, clearly return
		Session session = activeSessions.get(event.getInventory());
		if (session == null) return;

		// checks if the clicked inventory is a backpack
		Player player = (Player) event.getPlayer();
		ItemStack item = player.getInventory().getItem(session.slot());
		if (!isApplicable(item)) return;
		if (item == null) return;

		PersistentDataContainerView pdcv = item.getPersistentDataContainer();
		String savedUUID = pdcv.get(uuidKey, PersistentDataType.STRING);

		// if the uuids don't match, wrong backpack, don't save
		if (!session.uuid().toString().equals(savedUUID)) return;

		ItemStack[] contents = event.getInventory().getContents();
		List<Component> contentLore = new ArrayList<>();
		item.lore(List.of(Component.text("")));

		int extraCount = 0;
		for (ItemStack content : contents) {
			if (content == null) continue;
			if (contentLore.size() < 5) {
				contentLore.add(Component.text(content.getAmount(), NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false).append(
						Component.text(" x ", NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false).append(
						content.effectiveName())
				);
			} else {
				extraCount++;
			}
		}

		if (extraCount > 0) {
			contentLore.add(Component.text("and ", NamedTextColor.WHITE).append(
					Component.text(extraCount, NamedTextColor.WHITE)).append(
					Component.text(" more...")));
		}

		item.lore(contentLore);

		// update the backpack sprite
		ItemMeta meta = item.getItemMeta();
		meta.setItemModel(backpackSpriteKey);
		CustomModelDataComponent model = meta.getCustomModelDataComponent();
		meta.setCustomModelDataComponent(model);
		item.setItemMeta(meta);

		byte[] serialized = ItemStack.serializeItemsAsBytes(contents);
		item.editPersistentDataContainer(pdc ->
				pdc.set(backpackKey, PersistentDataType.BYTE_ARRAY, serialized));

		// remove the backpack from the active sessions
		activeSessions.remove(event.getInventory());
	}

	public boolean isBackpack(ItemStack item) {
		if (item == null || !item.hasItemMeta()) return false;

		String id = item.getItemMeta()
				.getPersistentDataContainer()
				.get(new NamespacedKey(plugin, "item_id"),
						PersistentDataType.STRING);

		return id != null && id.startsWith("backpack_");
	}

	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		InventoryView backpack = event.getView();
		Session session = activeSessions.get(backpack.getTopInventory());
		if (session == null) return;

		Player player = (Player) event.getWhoClicked();
		boolean clickedOpenSlot = event.getClickedInventory() == player.getInventory() && event.getSlot() == session.slot();
		boolean swappedHotbarSlot = event.getHotbarButton() == session.slot();
		boolean swappedOffhandSlot = event.getClick() == ClickType.SWAP_OFFHAND && session.slot() == 40;

		// if attempting to move the currently open backpack, cancel the move
		if (clickedOpenSlot || swappedHotbarSlot || swappedOffhandSlot) {
			event.setCancelled(true);
			return;
		}

		ItemStack movedItem = getMovedItem(event, backpack);

		// if attempting to put a backpack in a backpack, cancel the move
		if (isBackpack(movedItem))
			event.setCancelled(true);
	}

	/**
	 * Helper method to calculate if the item being moved should be canceled
	 *
	 * @param event    InventoryClickEvent to monitor
	 * @param backpack InventoryView of the backpack
	 * @return The moved ItemStack or null if no item was moved
	 */
	private static @Nullable ItemStack getMovedItem(InventoryClickEvent event, InventoryView backpack) {
		boolean clickedBackpack = event.getClickedInventory() == backpack.getTopInventory();
		return switch (event.getAction()) {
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
	}

	@EventHandler
	public void onInventoryDrag(InventoryDragEvent event) {
		InventoryView view = event.getView();
		Session session = activeSessions.get(view.getTopInventory());
		if (session == null) return;

		// true if attempting to drag a backpack
		Player player = (Player) event.getWhoClicked();
		ItemStack draggedItem = event.getOldCursor();

		// cancel all of the illegal drag events
		for (int rawSlot : event.getRawSlots()) {
			boolean openBackpackSlot = view.getInventory(rawSlot) == player.getInventory()
					&& view.convertSlot(rawSlot) == session.slot();
			boolean insideBackpack = rawSlot < view.getTopInventory().getSize();

			if (openBackpackSlot || (insideBackpack && isBackpack(draggedItem))) {
				event.setCancelled(true);
				return;
			}
		}
	}

	@EventHandler
	public void onBundleClick(InventoryClickEvent event) {
		// handle all the cases of bundles
		ItemStack movedItem = switch (event.getAction()) {
			case PICKUP_ALL_INTO_BUNDLE, PICKUP_SOME_INTO_BUNDLE -> event.getCurrentItem();
			case PLACE_ALL_INTO_BUNDLE, PLACE_SOME_INTO_BUNDLE -> event.getCursor();
			default -> null;
		};

		if (isBackpack(movedItem)) event.setCancelled(true);
	}

	@EventHandler
	public void onShulkerClick(InventoryClickEvent event) {
		InventoryView view = event.getView();

		if (view.getTopInventory().getType() != InventoryType.SHULKER_BOX) return;

		ItemStack movedItem = getMovedItem(event, view);

		if (isBackpack(movedItem)) event.setCancelled(true);
	}

	@EventHandler
	public void onShulkerDrag(InventoryDragEvent event) {
		Inventory top = event.getView().getTopInventory();

		if (top.getType() != InventoryType.SHULKER_BOX) return;
		if (!isBackpack(event.getOldCursor())) return;

		for (int slot : event.getRawSlots()) {
			if (slot < top.getSize()) {
				event.setCancelled(true);
				return;
			}
		}
	}

	@EventHandler
	public void onShulkerTransfer(InventoryMoveItemEvent event) {
		if (event.getDestination().getType() != InventoryType.SHULKER_BOX) return;

		if (isBackpack(event.getItem())) event.setCancelled(true);
	}

	protected abstract void CustomCrafting(PrepareItemCraftEvent event);

	@SuppressWarnings("UnstableApiUsage")
	@EventHandler
	public void onPrepareCraft(PrepareItemCraftEvent event) {
		Recipe recipe = event.getRecipe();
		if (recipe == null) return;

		if (!(recipe instanceof Keyed keyed) || !keyed.getKey().getNamespace().equals(plugin.getName().toLowerCase(Locale.ROOT))) {
			for (ItemStack item : event.getInventory().getMatrix()) {
				if (isBackpack(item)) {
					event.getInventory().setResult(null);
					return;
				}
			}
		}

		// allow children to override the crafting event without messing up backpack coloring
		CustomCrafting(event);

		if (!(event.getRecipe() instanceof ShapelessRecipe shapelessRecipe)) return;

		NamespacedKey recipeKey = new NamespacedKey(plugin, itemID + "_dyed");
		if (!shapelessRecipe.getKey().equals(recipeKey)) return;

		CraftingInventory inventory = event.getInventory();

		DyeColor newColor = null;
		ItemStack backpack = null;

		// filter out any recipes that don't have a dye and backpack
		for (ItemStack item : inventory.getMatrix()) {
			if (item == null || item.isEmpty()) continue;

			if (Tag.ITEMS_DYES.isTagged(item.getType())) {
				newColor = DyeColor.valueOf(item.getType().name().replace("_DYE", ""));
			}

			if (isApplicable(item)) {
				backpack = item;
			}
		}

		if (newColor == null || backpack == null) {
			inventory.setResult(null);
			return;
		}

		ItemStack result = backpack.clone();
		result.setAmount(1);

		ItemMeta meta = result.getItemMeta();
		CustomModelDataComponent model = meta.getCustomModelDataComponent();
		// set the color
		model.setColors(List.of(newColor.getColor()));
		meta.setCustomModelDataComponent(model);

		result.setItemMeta(meta);
		inventory.setResult(result);
	}

	protected abstract List<Recipe> generateCraftingRecipes();

	@Override
	protected List<Recipe> generateRecipes() {
		List<Recipe> recipes = new ArrayList<>(generateCraftingRecipes());

		// add a recipe that allows any dye color
		ShapelessRecipe dyeRecipe = new ShapelessRecipe(new NamespacedKey(plugin, itemID + "_dyed"), createRecipeTemplate());
		dyeRecipe.addIngredient(new RecipeChoice.MaterialChoice(Tag.ITEMS_DYES));
		dyeRecipe.addIngredient(createRecipeTemplate().getType());
		recipes.add(dyeRecipe);

		return recipes;
	}

	/**
	 * Creates an empty inventory for a new backpack based on the size passed in the constructor
	 *
	 * @return A serialized empty inventory
	 */
	private byte[] createEmptyInventory() {
		ItemStack[] empty = new ItemStack[numSlots];
		return ItemStack.serializeItemsAsBytes(empty);
	}
}
