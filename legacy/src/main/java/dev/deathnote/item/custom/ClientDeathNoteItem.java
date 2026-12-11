package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

//? if >=1.9 {
import net.minecraft.util.Hand;
//?}

@Environment(EnvType.CLIENT)
public class ClientDeathNoteItem {
    //? if >=1.9 {
    public static ItemStack useClient(PlayerEntity user, Hand hand) {
        ItemStack book = user.getStackInHand(Hand.MAIN_HAND);
        MinecraftClient.getInstance().setScreen(new CustomBookEditScreen(user, book));
        return user.getStackInHand(hand);
    }
    //?} else {
    /*public static ItemStack useClient(PlayerEntity user) {
        ItemStack book = user.getStackInHand();
        MinecraftClient.getInstance().setScreen(new CustomBookEditScreen(user, book));
        return user.getStackInHand();
    }
    *///?}
}
