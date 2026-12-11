//DeathNote.java
package dev.deathnote;

import dev.deathnote.item.ModItemGroups;
import dev.deathnote.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;

public class DeathNote implements ModInitializer {
	public static final String MOD_ID = "deathnote";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final double MAX_TARGET_DISTANCE = 128.0;

	@Override
	public void onInitialize() {
		LOGGER.info("Connecting with the Shinigami Realm..");
		ModItemGroups.registerItemGroups();
		ModItems.registerModItems();

		PayloadTypeRegistry.serverboundPlay().register(DeathNoteEffectPayload.ID, DeathNoteEffectPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DeathNoteEffectPayload.ID, (payload, context) -> {
			String victimName = payload.victimName();
			ServerPlayer writer = context.player();
			MinecraftServer server = context.server();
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
		});
	}

	/**
	 * Finds the living, non-player mob the writer is aiming at, mirroring vanilla's
	 * crosshair targeting: cast the look vector from the eyes, pick the closest
	 * matching entity hitbox, then reject it if a block is in the way.
	 */
	private static LivingEntity findLookedAtMob(ServerPlayer writer) {
		Level world = writer.level();

		Vec3 start = writer.getEyePosition(1.0F);
		Vec3 direction = writer.getViewVector(1.0F);
		Vec3 end = start.add(direction.scale(MAX_TARGET_DISTANCE));
		AABB searchBox = writer.getBoundingBox().expandTowards(direction.scale(MAX_TARGET_DISTANCE)).inflate(1.0);

		Predicate<Entity> filter = entity -> entity instanceof LivingEntity living
				&& entity != writer
				&& !(entity instanceof Player)
				&& living.isAlive()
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
		return server.createCommandSourceStack()
				.withSource(CommandSource.NULL)
				.withSuppressedOutput();
	}

	private static void executeCommand(MinecraftServer server, CommandSourceStack source, String command) {
		server.getCommands().performPrefixedCommand(source, command);
	}

	// The payload type lives here, not on the client-only book screen, so the
	// dedicated server can load it without touching client classes.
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
}
