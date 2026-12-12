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

//? if <1.14 {
import net.minecraft.nbt.NbtList;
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

    // The written pages live in different places depending on the version:
    // the raw NBT page list (pre-1.14) or the page list itself (1.14), with
    // the wrapped display lines as a fallback. Field names are obfuscated
    // in a production jar, so fields are matched by their actual class.
    private String extractVictimName() throws Exception {
        String text = readPagesNbt();
        if (text == null) {
            text = readDisplayLines();
        }
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        String[] names = trimmed.split("\\s+");
        return names[names.length - 1];
    }

    private String readPagesNbt() throws Exception {
        for (Field field : BookEditScreen.class.getDeclaredFields()) {
            //? if >=1.14 {
            /*if (!List.class.isAssignableFrom(field.getType())) {
                continue;
            }
            *///?} else {
            if (!NbtList.class.isAssignableFrom(field.getType())) {
                continue;
            }
            //?}
            field.setAccessible(true);
            Object value = field.get(this);
            if (value == null) {
                continue;
            }
            //? if >=1.14 {
            /*List<?> pages = (List<?>) value;
            for (int i = pages.size() - 1; i >= 0; i--) {
                Object page = pages.get(i);
                if (page instanceof String && !((String) page).trim().isEmpty()) {
                    return (String) page;
                }
            }
            *///?} else {
            NbtList pages = (NbtList) value;
            for (int i = pages.size() - 1; i >= 0; i--) {
                String page = pages.getString(i);
                if (page != null && !page.trim().isEmpty()) {
                    return page;
                }
            }
            //?}
        }
        return null;
    }

    private String readDisplayLines() throws Exception {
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
            for (int i = pages.size() - 1; i >= 0; i--) {
                Object element = pages.get(i);
                String line = null;
                if (element instanceof String) {
                    line = (String) element;
                } else if (element instanceof Text) {
                    line = ((Text) element).getString();
                }
                if (line != null && !line.trim().isEmpty()) {
                    return line;
                }
            }
        }
        return null;
    }
}
