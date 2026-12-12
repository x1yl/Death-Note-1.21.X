package dev.deathnote;

import dev.deathnote.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.entrypoints.api.ModInitializer;
import net.ornithemc.osl.networking.api.ChannelRegistry;
import net.ornithemc.osl.networking.api.server.ServerPlayNetworking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DeathNote implements ModInitializer {
	public static final String MOD_ID = "deathnote";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	public static final NamespacedIdentifier CHANNEL = NamespacedIdentifiers.from("deathnote", "death_note_item");

	private static final double MAX_TARGET_DISTANCE = 128.0;

	@Override
	public void init() {
		LOGGER.info("Connecting with the Shinigami Realm..");
		ModItems.registerModItems();

		ChannelRegistry.register(CHANNEL, false, true);
		ServerPlayNetworking.registerListener(CHANNEL, (ctx, buf) -> {
			// Must come first: off the main thread this throws and OSL
			// re-runs the handler later with the same (unread) buffer.
			ctx.ensureOnMainThread();
			String victimName = buf.readString(32767);
			onVictimWritten(victimName, ctx.player(), ctx.server());
		});
	}

	private static void onVictimWritten(String victimName, ServerPlayerEntity writer, MinecraftServer server) {
		if (server == null) {
			return;
		}
		ServerPlayerEntity victim = server.getPlayerManager().get(victimName);
		if (victim != null) {
			executeCommand(server, "title " + victimName + " times 20 60 20");
			executeCommand(server, "title " + victimName + " subtitle {\"text\":\"Death Note claims another soul...\",\"color\":\"red\"}");
			executeCommand(server, "title " + victimName + " title {\"text\":\"Your name was written\",\"color\":\"dark_red\"}");
			executeCommand(server, "playsound " + soundName() + " player @a " + victim.x + " " + victim.y + " " + victim.z + " 1 1");
			new Thread(() -> {
				try {
					Thread.sleep(5000);
					//? if >=1.14 {
					/*server.execute(() -> {
					*///?} else {
					server.executeTask(() -> {
					//?}
						executeCommand(server, "particle " + particleName() + " " + victim.x + " " + (victim.y + 1) + " " + victim.z + " 0.5 0.5 0.5 0.1 100");
						executeCommand(server, "kill " + victimName);
					});
				} catch (InterruptedException e) {
					LOGGER.error("Death Note effect interrupted", e);
				}
			}).start();
		} else {
			LivingEntity target = findLookedAtMob(writer);
			if (target != null) {
				executeCommand(server, "playsound " + soundName() + " player @a " + target.x + " " + target.y + " " + target.z + " 1 1");
				executeCommand(server, "particle " + particleName() + " " + target.x + " " + (target.y + 1) + " " + target.z + " 0.5 0.5 0.5 0.1 100");
				target.setHealth(0.0F);
			}
		}
	}

	/**
	 * Finds the living, non-player mob the writer is aiming at: cast the look
	 * vector from the eyes, pick the closest entity whose bounding box the ray
	 * passes through, then reject it if a block is in the way.
	 */
	private static LivingEntity findLookedAtMob(ServerPlayerEntity writer) {
		World world = writer.world;
		Vec3d start = writer.getEyePosition(1.0F);
		Vec3d look = writer.getLookVector();

		LivingEntity best = null;
		double bestDistSq = Double.MAX_VALUE;
		double bestProj = 0.0;
		//? if >=1.14 {
		/*java.util.List<Entity> candidates = world.getEntities(writer, new Box(start.x - 1, start.y - 1, start.z - 1, start.x + look.x * MAX_TARGET_DISTANCE + 1, start.y + look.y * MAX_TARGET_DISTANCE + 1, start.z + look.z * MAX_TARGET_DISTANCE + 1), entity -> entity instanceof LivingEntity && entity != writer && !(entity instanceof PlayerEntity) && ((LivingEntity) entity).getHealth() > 0.0F);
		for (Entity entity : candidates) {
		*///?} else {
		for (Object o : world.entities) {
			if (!(o instanceof Entity)) {
				continue;
			}
			Entity entity = (Entity) o;
		//?}
			if (!(entity instanceof LivingEntity) || entity == writer || entity instanceof PlayerEntity) {
				continue;
			}
			LivingEntity living = (LivingEntity) entity;
			if (living.getHealth() <= 0.0F) {
				continue;
			}
			//? if >=1.9 {
			Box box = entity.getShape().expand(1.0);
			//?} else {
			/*Box box = entity.getShape().grown(1.0, 1.0, 1.0);
			*///?}
			//? if >=1.14 {
			/*double minX = box.min(net.minecraft.util.math.Direction.Axis.X);
			double maxX = box.max(net.minecraft.util.math.Direction.Axis.X);
			double minY = box.min(net.minecraft.util.math.Direction.Axis.Y);
			double maxY = box.max(net.minecraft.util.math.Direction.Axis.Y);
			double minZ = box.min(net.minecraft.util.math.Direction.Axis.Z);
			double maxZ = box.max(net.minecraft.util.math.Direction.Axis.Z);
			*///?} else {
			double minX = box.minX;
			double maxX = box.maxX;
			double minY = box.minY;
			double maxY = box.maxY;
			double minZ = box.minZ;
			double maxZ = box.maxZ;
			//?}
			double centerX = (minX + maxX) / 2.0;
			double centerY = (minY + maxY) / 2.0;
			double centerZ = (minZ + maxZ) / 2.0;
			double proj = (centerX - start.x) * look.x + (centerY - start.y) * look.y + (centerZ - start.z) * look.z;
			if (proj <= 0.0 || proj > MAX_TARGET_DISTANCE) {
				continue;
			}
			Vec3d onRay = start.add(look.x * proj, look.y * proj, look.z * proj);
			Vec3d clamped = new Vec3d(
					Math.max(minX, Math.min(maxX, onRay.x)),
					Math.max(minY, Math.min(maxY, onRay.y)),
					Math.max(minZ, Math.min(maxZ, onRay.z)));
			double distSq = clamped.squaredDistanceTo(onRay);
			if (distSq < bestDistSq) {
				best = living;
				bestDistSq = distSq;
				bestProj = proj;
			}
		}
		if (best == null) {
			return null;
		}

		//? if >=1.14 {
		/*HitResult hit = writer.rayTrace(bestProj, 1.0F, false);
		if (hit != null && hit.getType() == HitResult.Type.BLOCK
				&& hit.getFacePos().squaredDistanceTo(start) < bestProj * bestProj) {
			return null;
		}
		*///?} else if >=1.9 {
		Vec3d end = start.add(look.x * MAX_TARGET_DISTANCE, look.y * MAX_TARGET_DISTANCE, look.z * MAX_TARGET_DISTANCE);
		HitResult hit = world.rayTrace(start, end);
		if (hit != null && hit.type == HitResult.Type.BLOCK
				&& hit.facePos.squaredDistanceTo(start) < bestProj * bestProj) {
			return null;
		}
		//?} else {
		/*Vec3d end = start.add(look.x * MAX_TARGET_DISTANCE, look.y * MAX_TARGET_DISTANCE, look.z * MAX_TARGET_DISTANCE);
		HitResult hit = world.rayTrace(start, end);
		if (hit != null && hit.type.toString().equals("BLOCK")
				&& hit.facePos.squaredDistanceTo(start) < bestProj * bestProj) {
			return null;
		}
		*///?}
		return best;
	}

	private static void executeCommand(MinecraftServer server, String command) {
		//? if >=1.13 {
		/*server.getCommandHandler().run(server.createCommandSourceStack(), command);
		*///?} else {
		server.getCommandHandler().run(server, command);
		//?}
	}

	private static String soundName() {
		//? if >=1.13 {
		/*return "minecraft:entity.lightning_bolt.thunder";
		*///?} else {
		return "entity.lightning_bolt.thunder";
		//?}
	}

	private static String particleName() {
		//? if >=1.13 {
		/*return "minecraft:smoke";
		*///?} else {
		return "smoke";
		//?}
	}
}
