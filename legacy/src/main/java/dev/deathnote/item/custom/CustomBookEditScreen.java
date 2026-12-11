package dev.deathnote.item.custom;

import dev.deathnote.DeathNote;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.BookEditScreen;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

//? if >=1.9 {
import net.minecraft.world.InteractionHand;
//?}
import net.ornithemc.osl.networking.api.PacketBuffer;
import net.ornithemc.osl.networking.api.PacketBuffers;
import net.ornithemc.osl.networking.api.client.ClientPlayNetworking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CustomBookEditScreen extends BookEditScreen {
    private static final Logger LOGGER = LogManager.getLogger(CustomBookEditScreen.class);

    //? if >=1.14 {
    /*public CustomBookEditScreen(PlayerEntity player, ItemStack book, InteractionHand hand) {
        super(player, book, hand);
    }
    *///?} else if >=1.13.1 {
    /*public CustomBookEditScreen(PlayerEntity player, ItemStack book, InteractionHand hand) {
        super(player, book, true, hand);
    }
    *///?} else if >=1.9 {
    public CustomBookEditScreen(PlayerEntity player, ItemStack book, InteractionHand hand) {
        super(player, book, true);
    }
    //?} else {
    /*public CustomBookEditScreen(PlayerEntity player, ItemStack book) {
        super(player, book, true);
    }
    *///?}

    @Override
    public void removed() {
        super.removed();

        try {
            String victimName = extractVictimName();
            if (victimName != null && !victimName.isEmpty()) {
                PacketBuffer buf = PacketBuffers.make();
                buf.writeString(victimName);
                ClientPlayNetworking.send(DeathNote.CHANNEL, buf);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to process Death Note effect", e);
        }
    }

    // The pages list is found by value rather than by name or position: field
    // names and order differ between the dev (named) and production
    // (intermediary) runtimes, and not every List field holds page text.
    private String extractVictimName() throws Exception {
        for (Field field : BookEditScreen.class.getDeclaredFields()) {
            if (field.getType() != List.class) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(this);
            if (!(value instanceof List)) {
                continue;
            }
            List<?> pages = (List<?>) value;
            if (pages.isEmpty()) {
                continue;
            }
            Object last = pages.get(pages.size() - 1);
            if (!(last instanceof String) && !(last instanceof Text)) {
                continue;
            }
            String lastLine = last instanceof Text ? ((Text) last).getString() : (String) last;
            String trimmed = lastLine.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] names = trimmed.split("\\s+");
            return names[names.length - 1];
        }
        return null;
    }
}
