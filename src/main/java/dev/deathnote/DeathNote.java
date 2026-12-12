//DeathNote.java
package dev.deathnote;

import dev.deathnote.item.ModItemGroups;
import dev.deathnote.item.ModItems;
import net.fabricmc.api.ModInitializer;
//? if >=1.16.2 || <1.16 {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?} else {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
*///?}

//? if >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

//? if <1.20.5 {
/*import net.minecraft.network.FriendlyByteBuf;
*///?}

//? if >=1.16.2 && <1.20.5 || <1.16 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
*///?}

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

import java.util.function.Predicate;

public class DeathNote implements ModInitializer {
	public static final String MOD_ID = "deathnote";
	//? if >=1.17 {
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	//?} else {
	/*public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	*///?}

	private static final double MAX_TARGET_DISTANCE = 128.0;

	@Override
	public void onInitialize() {
		LOGGER.info("Connecting with the Shinigami Realm..");
		ModItemGroups.registerItemGroups();
		ModItems.registerModItems();

		//? if >=1.20.6 {
		PayloadTypeRegistry.playC2S().register(DeathNoteEffectPayload.ID, DeathNoteEffectPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DeathNoteEffectPayload.ID, (payload, context) -> {
			onVictimWritten(payload.victimName(), context.player(), context.server());
		});
		//?} else if >=1.20.5 {
		/*PayloadTypeRegistry.playC2S().register(DeathNoteEffectPayload.ID, DeathNoteEffectPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DeathNoteEffectPayload.ID, (payload, context) -> {
			ServerPlayer writer = context.player();
			onVictimWritten(payload.victimName(), writer, writer.getServer());
		});
		*///?} else if >=1.16.2 || <1.16 {
		/*ServerPlayNetworking.registerGlobalReceiver(CHANNEL_ID, (server, player, handler, buf, sender) -> {
			onVictimWritten(buf.readUtf(32767), player, server);
		});
		*///?} else {
		/*ServerSidePacketRegistry.INSTANCE.register(CHANNEL_ID, (ctx, buf) -> {
			ServerPlayer player = (ServerPlayer) ctx.getPlayer();
			onVictimWritten(buf.readUtf(32767), player, player.getServer());
		});
		*///?}
	}

	private static void onVictimWritten(String victimName, ServerPlayer writer, MinecraftServer server) {
		if (server == null) {
			return;
		}
		server.execute(() -> {
			CommandSourceStack source = silentCommandSource(server);
			if (server.getPlayerList().getPlayerByName(victimName) != null) {
				executeCommand(server, source, "title " + victimName + " times 20 60 20");
				executeCommand(server, source, "title " + victimName + " subtitle {\"text\":\"Death Note claims another soul...\",\"color\":\"red\"}");
				executeCommand(server, source, "title " + victimName + " title {\"text\":\"Your name was written\",\"color\":\"dark_red\"}");
				executeCommand(server, source, "execute at " + victimName + " run playsound minecraft:entity.lightning_bolt.thunder player @a ~ ~ ~ 1 1");
				new Thread(() -> {
					try {
						Thread.sleep(5000);
						executeCommand(server, source, "execute at " + victimName + " run particle minecraft:smoke ~ ~1 ~ 0.5 0.5 0.5 0.1 100");
						executeCommand(server, source, "kill " + victimName);
					} catch (InterruptedException e) {
						LOGGER.error("Death Note effect interrupted", e);
					}
				}).start();
			} else {
				LivingEntity target = findLookedAtMob(writer);
				if (target != null) {
					String targetId = target.getStringUUID();
					executeCommand(server, source, "execute at " + targetId + " run playsound minecraft:entity.lightning_bolt.thunder player @a ~ ~ ~ 1 1");
					executeCommand(server, source, "execute at " + targetId + " run particle minecraft:smoke ~ ~1 ~ 0.5 0.5 0.5 0.1 100");
					executeCommand(server, source, "kill " + targetId);
				}
			}
		});
	}

	/**
	 * Finds the living, non-player mob the writer is aiming at, mirroring vanilla's
	 * crosshair targeting: cast the look vector from the eyes, pick the closest
	 * matching entity hitbox, then reject it if a block is in the way.
	 */
	private static LivingEntity findLookedAtMob(ServerPlayer writer) {
		//? if >=1.20 {
		Level world = writer.level();
		//?} else {
		/*Level world = writer.getLevel();
		*///?}

		Vec3 start = writer.getEyePosition(1.0F);
		Vec3 direction = writer.getViewVector(1.0F);
		Vec3 end = start.add(direction.scale(MAX_TARGET_DISTANCE));
		AABB searchBox = writer.getBoundingBox().expandTowards(direction.scale(MAX_TARGET_DISTANCE)).inflate(1.0);

		Predicate<Entity> filter = entity -> entity instanceof LivingEntity
				&& entity != writer
				&& !(entity instanceof Player)
				&& ((LivingEntity) entity).isAlive()
				&& !entity.isSpectator()
				&& entity.isPickable();

		EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(writer, start, end, searchBox, filter,
				MAX_TARGET_DISTANCE * MAX_TARGET_DISTANCE);
		if (entityHit == null) {
			return null;
		}

		BlockHitResult blockHit = world.clip(new ClipContext(start, entityHit.getLocation(),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, writer));
		if (blockHit.getType() == HitResult.Type.BLOCK
				&& start.distanceToSqr(blockHit.getLocation()) < start.distanceToSqr(entityHit.getLocation())) {
			return null;
		}

		return (LivingEntity) entityHit.getEntity();
	}

	private static CommandSourceStack silentCommandSource(MinecraftServer server) {
		// The console source reports that it cannot be silenced, so withSilent() alone
		// leaves feedback broadcasts (and the op chat spam) enabled. Replace its output
		// with a no-op first, then mark the resulting source silent.
		//? if >=1.17 {
		return server.createCommandSourceStack()
				.withSource(CommandSource.NULL)
				.withSuppressedOutput();
		//?} else {
		/*return server.createCommandSourceStack().withSuppressedOutput();
		*///?}
	}

	private static void executeCommand(MinecraftServer server, CommandSourceStack source, String command) {
		//? if >=1.19 {
		server.getCommands().performPrefixedCommand(source, command);
		//?} else {
		/*server.getCommands().performCommand(source, command);
		*///?}
	}

	// The payload types live here, not on the client-only book screen, so the
	// dedicated server can load them without touching client classes.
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
	//?} else if >=1.16.2 || <1.16 {
	/*public static final ResourceLocation CHANNEL_ID = ResourceLocation.tryParse("deathnote:death_note_item");

	public static void sendLegacy(String victimName) {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeUtf(victimName);
		ClientPlayNetworking.send(CHANNEL_ID, buf);
	}
	*///?} else {
	/*public static final ResourceLocation CHANNEL_ID = ResourceLocation.tryParse("deathnote:death_note_item");

	public static void sendLegacy(String victimName) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		buf.writeUtf(victimName);
		ClientSidePacketRegistry.INSTANCE.sendToServer(CHANNEL_ID, buf);
	}
	*///?}
}
