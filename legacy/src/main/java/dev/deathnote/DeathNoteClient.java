package dev.deathnote;

import dev.deathnote.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.item.ItemModelShaper;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.item.Item;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;

public class DeathNoteClient implements ClientModInitializer {
    private boolean modelsRegistered;

    @Override
    public void initClient() {
        MinecraftClientEvents.READY.register(this::tryRegisterModels);
        MinecraftClientEvents.TICK_END.register(this::tryRegisterModels);
    }

    // Vanilla only registers its own items with the shaper that decides which
    // baked model an ItemStack renders with; mod items have to register
    // their default model location the same way or they render as the
    // missing-model cube. On 1.14+ the item registry is populated lazily
    // (after client startup), so keep retrying until the items exist and
    // reload resources once so their models get baked.
    private void tryRegisterModels(Minecraft client) {
        if (modelsRegistered
                || ModItems.SHINIGAMI_APPLE == null
                || ModItems.POTATO_CHIP == null
                || ModItems.DEATH_NOTE_ITEM == null) {
            return;
        }
        modelsRegistered = true;

        ItemModelShaper shaper = client.getItemRenderer().getModelShaper();
        registerDefaultModel(shaper, ModItems.SHINIGAMI_APPLE, "shinigami_apple");
        registerDefaultModel(shaper, ModItems.POTATO_CHIP, "potato_chip");
        registerDefaultModel(shaper, ModItems.DEATH_NOTE_ITEM, "death_note_item");

        //? if >=1.14 {
        /*client.reloadResources();
        *///?}
    }

    private void registerDefaultModel(ItemModelShaper shaper, Item item, String name) {
        //? if <1.13 {
        shaper.register(item, 0, new ModelIdentifier("deathnote:" + name + "#inventory"));
        //?} else {
        /*shaper.register(item, new ModelIdentifier("deathnote:" + name + "#inventory"));
        *///?}
    }
}
