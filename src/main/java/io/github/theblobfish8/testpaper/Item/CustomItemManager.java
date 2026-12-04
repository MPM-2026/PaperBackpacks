package io.github.theblobfish8.testpaper.Item;

import io.github.theblobfish8.testpaper.Item.Items.Backpack;
import io.github.theblobfish8.testpaper.Item.Items.Wand;
import io.github.theblobfish8.testpaper.TestPaper;

import java.util.HashSet;
import java.util.Set;

public class CustomItemManager {
    private final TestPaper plugin;
    private final Set<AbstractItem> itemRegistry = new HashSet<>();

    public CustomItemManager(TestPaper plugin) {
        this.plugin = plugin;

        registerHandler(new Wand(plugin));
        registerHandler(new Backpack(plugin));
    }

    public void registerHandler(AbstractItem... handlers) {
        for (AbstractItem itemHandler : handlers) {
            this.registerHandler(itemHandler);
        }
    }

    public void registerHandler(AbstractItem itemHandler) {
        itemRegistry.add(itemHandler);
        plugin.registerListener(itemHandler);
    }

    public <T> T getHandler(Class<? extends T> c) {
        for (AbstractItem item : itemRegistry) {
            if (item.getClass().equals(c)) {
                return (T) item;
            }
        }
        return null;
    }

    public AbstractItem getHandler(String itemID) {
        for (AbstractItem item : itemRegistry) {
            if (item.itemID.equals(itemID)) {
                return item;
            }
        }
        return null;
    }
}
