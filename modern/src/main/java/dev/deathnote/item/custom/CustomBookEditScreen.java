// CustomBookEditScreen.java
package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;

//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CustomBookEditScreen extends BookEditScreen {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomBookEditScreen.class);
    private static final Field pagesField;

    private static final Identifier BOOK_TEXTURE = Identifier.tryParse("deathnote:textures/gui/death_note_book.png");
    private static final int BOOK_SIZE = 192;
    private static final int BOOK_TOP = 2;

    // These match the vanilla writable-book text layout on every supported version:
    // text starts at x = left + 35/36 and y = 32, wraps at 114px, with 9px line spacing.
    private static final int RULE_LEFT = 35;
    private static final int RULE_RIGHT = 151;
    private static final int RULE_FIRST_Y = 41;
    private static final int RULE_SPACING = 9;
    private static final int RULE_COUNT = 14;
    private static final int RULE_COLOR = 0x66A88B4E;

    static {
        Field tempField = null;
        try {
            for (Field field : BookEditScreen.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    tempField = field;
                    tempField.setAccessible(true);
                    break;
                }
            }
            if (tempField == null) {
                throw new NoSuchFieldException("No field of type List found in BookEditScreen");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        pagesField = tempField;
    }

    public CustomBookEditScreen(Player player, ItemStack book, InteractionHand hand) {
        super(player, book, hand, book.get(DataComponents.WRITABLE_BOOK_CONTENT));
    }

    @Override
    //? if >=26.4 {
    /*public void extractBackground(GuiGraphicsExtractor context) {
    *///?} else {
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
    //?}
        this.extractTransparentBackground(context);

        int left = (this.width - BOOK_SIZE) / 2;

        //? if >=26.4 {
        /*context.blit(GuiPipeline.TEXTURED, BOOK_TEXTURE, left, BOOK_TOP,
                0.0F, 0.0F, BOOK_SIZE, BOOK_SIZE, 256, 256);
        *///?} else {
        context.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, left, BOOK_TOP,
                0.0F, 0.0F, BOOK_SIZE, BOOK_SIZE, 256, 256);
        //?}

        for (int row = 0; row < RULE_COUNT; row++) {
            int y = RULE_FIRST_Y + row * RULE_SPACING;
            context.fill(left + RULE_LEFT, y, left + RULE_RIGHT, y + 1, RULE_COLOR);
        }
    }

    public record DeathNoteEffectPayload(String victimName) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<DeathNoteEffectPayload> ID = new CustomPacketPayload.Type<>(
                Identifier.tryParse("deathnote:death_note_item"));
        public static final StreamCodec<RegistryFriendlyByteBuf, DeathNoteEffectPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, DeathNoteEffectPayload::victimName, DeathNoteEffectPayload::new);

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return ID;
        }

        public static void send(String victimName) {
            ClientPlayNetworking.send(new DeathNoteEffectPayload(victimName));
        }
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
                    DeathNoteEffectPayload.send(victimName);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to process Death Note effect", e);
        }
    }
}
