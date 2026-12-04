package io.github.theblobfish8.testpaper.Item.Items;

import io.github.theblobfish8.testpaper.Item.AbstractItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Backpack extends AbstractItem {
    public Backpack(JavaPlugin plugin) {
        super(plugin, "backpack", Material.STICK);
    }

    private static final Map<UUID, InventoryView> VIEWS = new HashMap<>();

    @Override
    protected ItemStack generateItem(ItemStack itemStack, Player player) {
        ItemMeta meta = itemStack.getItemMeta();

        meta.displayName(Component.text("Backpack").decoration(TextDecoration.ITALIC, false));

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();

        if (!isApplicable(itemStack)) return;

        InventoryView view = VIEWS.computeIfAbsent(player.getUniqueId(), _ -> MenuType.SHULKER_BOX.builder()
                .title(Component.text("Backpack"))
                .build(player));

        view.open();
    }
}
