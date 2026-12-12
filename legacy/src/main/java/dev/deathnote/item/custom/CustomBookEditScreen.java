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
import java.lang.reflect.Method;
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

    // The written pages live in several places depending on the version:
    // the raw NBT page list, the current page accessor, or the wrapped
    // display lines. Field and method shapes differ between versions (and
    // between the dev and production runtimes), so everything is found by
    // reflection and tried in order of how complete the text is.
    private String extractVictimName() throws Exception {
        String text = readPagesNbt();
        if (text == null) {
            text = readCurrentPageContent();
        }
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
            if (!field.getType().getSimpleName().contains("NbtList")) {
                continue;
            }
            field.setAccessible(true);
            Object nbtList = field.get(this);
            if (nbtList == null) {
                continue;
            }
            List<?> pages = asList(nbtList);
            if (pages == null) {
                continue;
            }
            for (int i = pages.size() - 1; i >= 0; i--) {
                String page = nbtStringValue(pages.get(i));
                if (page != null && !page.trim().isEmpty()) {
                    return page;
                }
            }
        }
        return null;
    }

    private String readCurrentPageContent() throws Exception {
        try {
            Method method = BookEditScreen.class.getDeclaredMethod("getCurrentPageContent");
            method.setAccessible(true);
            Object result = method.invoke(this);
            if (result instanceof String && !((String) result).trim().isEmpty()) {
                return (String) result;
            }
        } catch (NoSuchMethodException ignored) {
            // Older/newer shapes may not expose this accessor.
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

    private static List<?> asList(Object value) throws Exception {
        if (value instanceof List) {
            return (List<?>) value;
        }
        try {
            Field elements = value.getClass().getDeclaredField("elements");
            elements.setAccessible(true);
            Object inner = elements.get(value);
            return inner instanceof List ? (List<?>) inner : null;
        } catch (NoSuchFieldException ignored) {
            return null;
        }
    }

    private static String nbtStringValue(Object element) throws Exception {
        if (element == null) {
            return null;
        }
        for (String methodName : new String[]{"asString", "getString"}) {
            try {
                Method method = element.getClass().getMethod(methodName);
                Object result = method.invoke(element);
                if (result instanceof String) {
                    return (String) result;
                }
            } catch (NoSuchMethodException ignored) {
                // Try the next accessor shape.
            }
        }
        String text = element.toString();
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        return text;
    }
}
