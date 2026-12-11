//ModItemGroups.java
package dev.deathnote.item;

import dev.deathnote.DeathNote;

//? if >=1.20 {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
//?}

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public class ModItemGroups {
    //? if >=1.20 {
    //? if >=1.21.11 {
    /*public static final CreativeModeTab DEATH_NOTE_ITEMS_GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.tryParse(DeathNote.MOD_ID + ":death_note_items"),
            FabricItemGroup.builder().icon(() -> new ItemStack(ModItems.SHINIGAMI_APPLE)) //replace with death note
                    .title(Component.translatable("itemgroup.deathnote.death_note_items"))
                    .displayItems((displayContext, entries) -> {
                            entries.accept(ModItems.SHINIGAMI_APPLE);
                            entries.accept(ModItems.POTATO_CHIP);
                            entries.accept(ModItems.DEATH_NOTE_ITEM);
                    }).build());
    *///?} else {
    public static final CreativeModeTab DEATH_NOTE_ITEMS_GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceLocation.tryParse(DeathNote.MOD_ID + ":death_note_items"),
            FabricItemGroup.builder().icon(() -> new ItemStack(ModItems.SHINIGAMI_APPLE)) //replace with death note
                    .title(Component.translatable("itemgroup.deathnote.death_note_items"))
                    .displayItems((displayContext, entries) -> {
                            entries.accept(ModItems.SHINIGAMI_APPLE);
                            entries.accept(ModItems.POTATO_CHIP);
                            entries.accept(ModItems.DEATH_NOTE_ITEM);
                    }).build());
    //?}
    //?}

    public static void registerItemGroups() {
        DeathNote.LOGGER.info("Registering Mod Item Groups for " + DeathNote.MOD_ID);
    }
}
