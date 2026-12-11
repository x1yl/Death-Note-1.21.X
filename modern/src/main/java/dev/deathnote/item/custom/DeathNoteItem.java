package dev.deathnote.item.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeathNoteItem extends Item {
    public static final Logger LOGGER = LoggerFactory.getLogger(DeathNoteItem.class);

    public DeathNoteItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (world.isClientSide()) {
            ClientDeathNoteItem.useClient(user, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
