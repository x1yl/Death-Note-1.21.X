package dev.deathnote.item.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

//? if >=1.21.2 {
/*import net.minecraft.world.InteractionResult;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}

//? if <1.15 {
/*import net.minecraft.world.InteractionResult;
*///?}

public class DeathNoteItem extends Item {
    //? if >=1.17 {
    public static final Logger LOGGER = LoggerFactory.getLogger(DeathNoteItem.class);
    //?} else {
    /*public static final Logger LOGGER = LogManager.getLogger(DeathNoteItem.class);
    *///?}

    public DeathNoteItem(Properties settings) {
        super(settings);
    }

    //? if >=1.21.2 {
    /*@Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (world.isClientSide()) {
            ClientDeathNoteItem.useClient(user, hand);
        }
        return InteractionResult.SUCCESS;
    }
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        //? if >=1.15 {
        if (world.isClientSide()) {
            return InteractionResultHolder.success(ClientDeathNoteItem.useClient(user, hand));
        }
        return InteractionResultHolder.success(user.getItemInHand(hand));
        //?} else {
        /*if (world.isClientSide()) {
            return new InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, ClientDeathNoteItem.useClient(user, hand));
        }
        return new InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, user.getItemInHand(hand));
        *///?}
    }
    //?}
}
