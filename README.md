# Paper Backpacks

A plugin to implement backpacks to solve some of Minecraft's inventory management issues.

Backpack come in 2 sizes and can be crafted as shown below. Backpacks can also be dyed using any dye color.

![Screenshot_20261223_144431.png](../../Pictures/Screenshots/Screenshot_20261223_144431.png)
![Screenshot_20261223_144351.png](../../Pictures/Screenshots/Screenshot_20261223_144351.png)

Backpacks cannot be put into bundles, shulker boxes, or other backpacks. Backpacks can be put into bundles in creative
mode because paper is weird like that, so don't chunk ban yourself

Shulker boxes and bundles are allowed within backpacks.

## Custom Item Management

Implements a custom item management system to make it easier to register items.
CustomItemManager is the heart of the
system, with all items registered in the constructors `registerHandler` method. It also contains some helper methods to
get custom item references
AbstractItem is what all custom items are based on, handles creating generic items, and gives methods to allow for
customization, and item generation from commands.