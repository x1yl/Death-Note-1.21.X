package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.legacyfabric.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.legacyfabric.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.PacketByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CustomBookEditScreen extends BookEditScreen {
    private static final Logger LOGGER = LogManager.getLogger(CustomBookEditScreen.class);
    private static final Field pagesField;

    static {
        Field tempField = null;
        for (Field field : BookEditScreen.class.getDeclaredFields()) {
            // The writable pages are the plain List field; the other list-like
            // field is the NbtList read from the item.
            if (field.getType() == List.class) {
                tempField = field;
                tempField.setAccessible(true);
                break;
            }
        }
        if (tempField == null) {
            throw new RuntimeException(new NoSuchFieldException("No List field found in BookEditScreen"));
        }
        pagesField = tempField;
    }

    public CustomBookEditScreen(PlayerEntity player, ItemStack book) {
        super(player, book, true);
    }

    @Override
    public void removed() {
        super.removed();

        try {
            @SuppressWarnings("unchecked")
            List<String> bookText = (List<String>) pagesField.get(this);
            if (!bookText.isEmpty()) {
                String lastLine = bookText.get(bookText.size() - 1).trim();
                String[] names = lastLine.split("\\s+");
                String victimName = names[names.length - 1];
                if (!victimName.isEmpty()) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeString(victimName);
                    ClientPlayNetworking.send("deathnote:death_note_item", buf);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to process Death Note effect", e);
        }
    }
}
