package com.example.exampleplugin;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/** /hello: replies to whoever ran it (player or console). */
final class HelloCommand implements BasicCommand {

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        String name = source.getSender().getName();
        source.getSender().sendMessage(Component.text("Hello, " + name + "!", NamedTextColor.GREEN));
    }
}
