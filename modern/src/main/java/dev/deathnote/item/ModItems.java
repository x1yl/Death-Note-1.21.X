//ModItems.java
package dev.deathnote.item;

import dev.deathnote.DeathNote;
import dev.deathnote.item.custom.DeathNoteItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.WritableBookContent;
import java.util.function.Function;

public class ModItems {

    // Food items
    public static final Item SHINIGAMI_APPLE = registerItem("shinigami_apple",
            settings -> new Item(settings.food(ModFoodComponents.SHINIGAMI_APPLE, ModFoodComponents.SHINIGAMI_APPLE_CONSUMABLE)));
    public static final Item POTATO_CHIP = registerItem("potato_chip",
            settings -> new Item(settings.food(ModFoodComponents.POTATO_CHIP, ModFoodComponents.POTATO_CHIP_CONSUMABLE)));

    // Custom items
    public static final Item DEATH_NOTE_ITEM = registerItem("death_note_item",
            settings -> new DeathNoteItem(settings.stacksTo(1).rarity(Rarity.EPIC)
                    .component(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY)));

    private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Identifier.tryParse(DeathNote.MOD_ID + ":" + name);
        Item.Properties settings = new Item.Properties();
        settings.setId(ResourceKey.create(Registries.ITEM, id));
        return Registry.register(BuiltInRegistries.ITEM, id, factory.apply(settings));
    }

    public static void registerModItems() {
        DeathNote.LOGGER.info("Registering Mod Items for " + DeathNote.MOD_ID);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(SHINIGAMI_APPLE);
            entries.accept(POTATO_CHIP);
            entries.accept(DEATH_NOTE_ITEM);
        });
    }
}
