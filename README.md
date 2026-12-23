# Paper Backpacks

A plugin to implement backpacks to solve some of Minecraft's inventory management issues.

Backpack come in 2 sizes and can be crafted as shown below. Backpacks can also be dyed using any dye color.

<img width="236" height="132" alt="Screenshot_20261223_144431" src="https://github.com/user-attachments/assets/f2b76f71-32ca-4866-b7f9-b7c68c19de7c" />
<img width="236" height="132" alt="Screenshot_20261223_144351" src="https://github.com/user-attachments/assets/67b66143-55da-4895-99c1-c6cae49f0bdc" />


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
