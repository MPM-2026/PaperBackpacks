package io.github.theblobfish8.testpaper;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.theblobfish8.testpaper.Item.CustomItemManager;
import io.github.theblobfish8.testpaper.Item.Items.Backpack;
import io.github.theblobfish8.testpaper.Item.Items.Wand;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * /hello: replies to whoever ran it (player or console).
 */
final class HelloCommand implements BasicCommand {
    CustomItemManager customItemManager;

    public HelloCommand(CustomItemManager customItemManager) {
        this.customItemManager = customItemManager;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        String name = source.getSender().getName();
        source.getSender().sendMessage(Component.text("Hello, " + name + "!", NamedTextColor.GREEN));
        try {
            Player player = source.getPlayerOrThrow();
            ItemStack item = customItemManager.getHandler(Wand.class).getItem(player);
            player.getInventory().addItem(item);
            item = customItemManager.getHandler(Backpack.class).getItem(player);
            player.getInventory().addItem(item);
        } catch (CommandSyntaxException e) {
            source.getSender().sendMessage(Component.text("Unable to create wand!", NamedTextColor.RED));
        }
    }
}
