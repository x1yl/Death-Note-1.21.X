package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

//? if >=1.9 {
import net.minecraft.world.InteractionHand;
//?}

@Environment(EnvType.CLIENT)
public class ClientDeathNoteItem {
    //? if >=1.9 {
    public static ItemStack useClient(PlayerEntity user, InteractionHand hand) {
        ItemStack book = hand == InteractionHand.OFF_HAND ? user.getItemInOffHand() : user.getItemInMainHand();
        Minecraft.getInstance().openScreen(new CustomBookEditScreen(user, book, hand));
        return hand == InteractionHand.OFF_HAND ? user.getItemInOffHand() : user.getItemInMainHand();
    }
    //?} else {
    /*public static ItemStack useClient(PlayerEntity user) {
        ItemStack book = user.getItemInHand();
        Minecraft.getInstance().openScreen(new CustomBookEditScreen(user, book));
        return user.getItemInHand();
    }
    *///?}
}
