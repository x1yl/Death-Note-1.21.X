package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ClientDeathNoteItem {
    public static ItemStack useClient(Player user, InteractionHand hand) {
        ItemStack writableBook = user.getItemInHand(InteractionHand.MAIN_HAND);
        Minecraft.getInstance().setScreenAndShow(new CustomBookEditScreen(user, writableBook, hand));
        return user.getItemInHand(hand);
    }
}