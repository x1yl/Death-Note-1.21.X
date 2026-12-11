package dev.deathnote.item.custom;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//? if >=1.9 {
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
//?}

public class DeathNoteItem extends Item {
    public static final Logger LOGGER = LogManager.getLogger(DeathNoteItem.class);

    public DeathNoteItem() {
        setMaxCount(1);
        setItemGroup(ItemGroup.MISC);
    }

    //? if >=1.11 {
    @Override
    public TypedActionResult<ItemStack> method_13649(World world, PlayerEntity player, Hand hand) {
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player, hand);
        }
        return new TypedActionResult<ItemStack>(ActionResult.SUCCESS, player.getStackInHand(hand));
    }
    //?} else if >=1.9 {
    /*@Override
    public TypedActionResult<ItemStack> method_11373(ItemStack stack, World world, PlayerEntity player, Hand hand) {
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player, hand);
        }
        return new TypedActionResult<ItemStack>(ActionResult.SUCCESS, stack);
    }
    *///?} else {
    /*@Override
    public ItemStack onStartUse(ItemStack stack, World world, PlayerEntity player) {
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player);
        }
        return stack;
    }
    *///?}
}
