//ModItemGroups.java
package dev.deathnote.item;

import dev.deathnote.DeathNote;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {
    public static final CreativeModeTab DEATH_NOTE_ITEMS_GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.tryParse(DeathNote.MOD_ID + ":death_note_items"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(ModItems.SHINIGAMI_APPLE)) //replace with death note
                    .title(Component.translatable("itemgroup.deathnote.death_note_items"))
                    .displayItems((displayContext, entries) -> {
                            entries.accept(ModItems.SHINIGAMI_APPLE);
                            entries.accept(ModItems.POTATO_CHIP);
                            entries.accept(ModItems.DEATH_NOTE_ITEM);
                    }).build());

    public static void registerItemGroups() {
        DeathNote.LOGGER.info("Registering Mod Item Groups for " + DeathNote.MOD_ID);
    }
}
