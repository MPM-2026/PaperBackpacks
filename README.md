# Paper Backpacks

A plugin to implement backpacks to solve some of Minecraft's inventory management issues.

## Custom Item Management

Implements a custom item management system to make it easier to register items.
CustomItemManager is the heart of the
system, with all items registered in the constructors `registerHandler` method. It also contains some helper methods to
get custom item references
AbstractItem is what all custom items are based on, handles creating generic items, and gives methods to allow for
customization, and item generation from commands.

### Examples

Wand is simple example of using Abstract Item, with a recipe, custom name, and interaction event. It has a lot of
comments to explain what is going on
Backpack also implements AbstractItem, but is significantly more complicated