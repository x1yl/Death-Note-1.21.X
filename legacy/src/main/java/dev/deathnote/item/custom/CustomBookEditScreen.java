package dev.deathnote.item.custom;

import dev.deathnote.DeathNote;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.BookEditScreen;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

//? if >=1.9 {
import net.minecraft.world.InteractionHand;
//?}

//? if >=1.13 {
/*import net.minecraft.text.Text;
*///?}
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
            //? if >=1.14 {
            /*@SuppressWarnings("unchecked")
            List<String> bookText = (List<String>) pagesField.get(this);
            if (!bookText.isEmpty()) {
                String lastLine = bookText.get(bookText.size() - 1).trim();
            *///?} else if >=1.13 {
            /*@SuppressWarnings("unchecked")
            List<Text> bookText = (List<Text>) pagesField.get(this);
            if (!bookText.isEmpty()) {
                String lastLine = bookText.get(bookText.size() - 1).getString().trim();
            *///?} else {
            @SuppressWarnings("unchecked")
            List<String> bookText = (List<String>) pagesField.get(this);
            if (!bookText.isEmpty()) {
                String lastLine = bookText.get(bookText.size() - 1).trim();
            //?}
                String[] names = lastLine.split("\\s+");
                String victimName = names[names.length - 1];
                if (!victimName.isEmpty()) {
                    PacketBuffer buf = PacketBuffers.make();
                    buf.writeString(victimName);
                    ClientPlayNetworking.send(DeathNote.CHANNEL, buf);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to process Death Note effect", e);
        }
    }
}
