// CustomBookEditScreen.java
package dev.deathnote.item.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

import java.lang.reflect.Field;
import java.util.List;

//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else if >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
*///?} else {
/*import net.minecraft.client.gui.GuiComponent;
*///?}

//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

//? if <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

//? if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

//? if >=1.21.2 {
/*import net.minecraft.core.component.DataComponents;
*///?}

@Environment(EnvType.CLIENT)
public class CustomBookEditScreen extends BookEditScreen {
    //? if >=1.17 {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomBookEditScreen.class);
    //?} else {
    /*private static final Logger LOGGER = LogManager.getLogger(CustomBookEditScreen.class);
    *///?}
    private static final Field pagesField;

    //? if >=1.21.11 {
    /*private static final Identifier BOOK_TEXTURE = Identifier.tryParse("deathnote:textures/gui/death_note_book.png");
    *///?} else {
    private static final ResourceLocation BOOK_TEXTURE = ResourceLocation.tryParse("deathnote:textures/gui/death_note_book.png");
    //?}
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
        //? if >=1.21.2 {
        /*super(player, book, hand, book.get(DataComponents.WRITABLE_BOOK_CONTENT));
        *///?} else {
        super(player, book, hand);
        //?}
    }

    //? if >=1.20.2 {
    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.renderTransparentBackground(context);

        int left = (this.width - BOOK_SIZE) / 2;

        //? if >=1.21.6 {
        /*context.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, left, BOOK_TOP,
                0.0F, 0.0F, BOOK_SIZE, BOOK_SIZE, 256, 256);
        *///?} else if >=1.21.2 {
        /*context.blit(RenderType::guiTextured, BOOK_TEXTURE, left, BOOK_TOP,
                0.0F, 0.0F, BOOK_SIZE, BOOK_SIZE, 256, 256);
        *///?} else {
        context.blit(BOOK_TEXTURE, left, BOOK_TOP, 0, 0, BOOK_SIZE, BOOK_SIZE);
        //?}

        for (int row = 0; row < RULE_COUNT; row++) {
            int y = RULE_FIRST_Y + row * RULE_SPACING;
            context.fill(left + RULE_LEFT, y, left + RULE_RIGHT, y + 1, RULE_COLOR);
        }
    }
    //?} else if >=1.20 {
    /*@Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int left = (this.width - BOOK_SIZE) / 2;
        for (int row = 0; row < RULE_COUNT; row++) {
            int y = RULE_FIRST_Y + row * RULE_SPACING;
            context.fill(left + RULE_LEFT, y, left + RULE_RIGHT, y + 1, RULE_COLOR);
        }
    }
    *///?} else if >=1.16 {
    /*@Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        super.render(poseStack, mouseX, mouseY, delta);

        int left = (this.width - BOOK_SIZE) / 2;
        for (int row = 0; row < RULE_COUNT; row++) {
            int y = RULE_FIRST_Y + row * RULE_SPACING;
            GuiComponent.fill(poseStack, left + RULE_LEFT, y, left + RULE_RIGHT, y + 1, RULE_COLOR);
        }
    }
    *///?} else {
    /*@Override
    public void render(int mouseX, int mouseY, float delta) {
        super.render(mouseX, mouseY, delta);

        int left = (this.width - BOOK_SIZE) / 2;
        for (int row = 0; row < RULE_COUNT; row++) {
            int y = RULE_FIRST_Y + row * RULE_SPACING;
            GuiComponent.fill(left + RULE_LEFT, y, left + RULE_RIGHT, y + 1, RULE_COLOR);
        }
    }
    *///?}

    //? if >=1.20.5 {
    public record DeathNoteEffectPayload(String victimName) implements CustomPacketPayload {
        //? if >=1.21.11 {
        /*public static final CustomPacketPayload.Type<DeathNoteEffectPayload> ID = new CustomPacketPayload.Type<>(
                Identifier.tryParse("deathnote:death_note_item"));
        *///?} else {
        public static final CustomPacketPayload.Type<DeathNoteEffectPayload> ID = new CustomPacketPayload.Type<>(
                ResourceLocation.tryParse("deathnote:death_note_item"));
        //?}
        public static final StreamCodec<RegistryFriendlyByteBuf, DeathNoteEffectPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, DeathNoteEffectPayload::victimName, DeathNoteEffectPayload::new);

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return ID;
        }

        public static void send(String victimName) {
            ClientPlayNetworking.send(new DeathNoteEffectPayload(victimName));
        }
    }
    //?} else {
    /*public static final ResourceLocation CHANNEL_ID = ResourceLocation.tryParse("deathnote:death_note_item");

    public static void sendLegacy(String victimName) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(victimName);
        ClientPlayNetworking.send(CHANNEL_ID, buf);
    }
    *///?}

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
                    //? if >=1.20.5 {
                    DeathNoteEffectPayload.send(victimName);
                    //?} else {
                    /*sendLegacy(victimName);
                    *///?}
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to process Death Note effect", e);
        }
    }
}
