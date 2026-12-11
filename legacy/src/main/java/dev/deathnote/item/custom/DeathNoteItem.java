package dev.deathnote.item.custom;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//? if >=1.9 {
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
//?}

public class DeathNoteItem extends Item {
    public static final Logger LOGGER = LogManager.getLogger(DeathNoteItem.class);

    public DeathNoteItem() {
        //? if >=1.13 {
        /*super(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC));
        *///?} else {
        setMaxStackSize(1);
        setCreativeModeTab(CreativeModeTab.MISC);
        //?}
    }

    //? if <1.9 {
    /*@Override
    public ItemStack startUsing(ItemStack stack, World world, PlayerEntity player) {
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player);
        }
        return stack;
    }
    *///?} else if <1.11 {
    /*@Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack stack, World world, PlayerEntity player, InteractionHand hand) {
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player, hand);
        }
        return new InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, stack);
    }
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity player, InteractionHand hand) {
        ItemStack stack = hand == InteractionHand.OFF_HAND ? player.getItemInOffHand() : player.getItemInMainHand();
        if (world.isClient) {
            ClientDeathNoteItem.useClient(player, hand);
        }
        return new InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, stack);
    }
    //?}
}
