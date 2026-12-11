//ModItems.java
package dev.deathnote.item;

import dev.deathnote.DeathNote;
import dev.deathnote.item.custom.DeathNoteItem;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import java.util.function.Function;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.WritableBookContent;
//?}

//? if >=1.19.3 {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
//?} else {
/*import net.minecraft.world.item.CreativeModeTab;
*///?}

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}

public class ModItems {

    // Food items
    //? if >=1.21.2 {
    /*public static final Item SHINIGAMI_APPLE = registerItem("shinigami_apple",
            settings -> new Item(settings.food(ModFoodComponents.SHINIGAMI_APPLE, ModFoodComponents.SHINIGAMI_APPLE_CONSUMABLE)));
    public static final Item POTATO_CHIP = registerItem("potato_chip",
            settings -> new Item(settings.food(ModFoodComponents.POTATO_CHIP, ModFoodComponents.POTATO_CHIP_CONSUMABLE)));
    *///?} else {
    public static final Item SHINIGAMI_APPLE = registerItem("shinigami_apple",
            settings -> new Item(settings.food(ModFoodComponents.SHINIGAMI_APPLE)
            //? if <1.19.3 {
            /*.tab(CreativeModeTab.TAB_MISC)
            *///?}
            ));
    public static final Item POTATO_CHIP = registerItem("potato_chip",
            settings -> new Item(settings.food(ModFoodComponents.POTATO_CHIP)
            //? if <1.19.3 {
            /*.tab(CreativeModeTab.TAB_MISC)
            *///?}
            ));
    //?}

    // Custom items
    public static final Item DEATH_NOTE_ITEM = registerItem("death_note_item",
            settings -> new DeathNoteItem(settings.stacksTo(1).rarity(Rarity.EPIC)
            //? if >=1.20.5 {
                    .component(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY)
            //?} else if <1.19.3 {
            /*.tab(CreativeModeTab.TAB_MISC)
            *///?}
            ));

    private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
        //? if >=1.21.11 {
        /*Identifier id = Identifier.tryParse(DeathNote.MOD_ID + ":" + name);
        *///?} else {
        ResourceLocation id = ResourceLocation.tryParse(DeathNote.MOD_ID + ":" + name);
        //?}
        Item.Properties settings = new Item.Properties();
        //? if >=1.21.2 {
        /*settings.setId(ResourceKey.create(Registries.ITEM, id));
        *///?}
        //? if >=1.19.3 {
        return Registry.register(BuiltInRegistries.ITEM, id, factory.apply(settings));
        //?} else {
        /*return Registry.register(Registry.ITEM, id, factory.apply(settings));
        *///?}
    }

    public static void registerModItems() {
        DeathNote.LOGGER.info("Registering Mod Items for " + DeathNote.MOD_ID);

        //? if >=1.19.3 {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(SHINIGAMI_APPLE);
            entries.accept(POTATO_CHIP);
            entries.accept(DEATH_NOTE_ITEM);
        });
        //?}
    }
}