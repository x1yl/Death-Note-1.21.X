package dev.deathnote;

import dev.deathnote.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.legacyfabric.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DeathNote implements ModInitializer {
	public static final String MOD_ID = "deathnote";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	private static final double MAX_TARGET_DISTANCE = 128.0;

	@Override
	public void onInitialize() {
		LOGGER.info("Connecting with the Shinigami Realm..");
		ModItems.registerModItems();

		ServerPlayNetworking.registerGlobalReceiver("deathnote:death_note_item", (server, player, handler, buf, sender) -> {
			String victimName = buf.readString(32767);
			onVictimWritten(victimName, player, server);
		});
	}

	private static void onVictimWritten(String victimName, ServerPlayerEntity writer, MinecraftServer server) {
		if (server == null) {
			return;
		}
		server.submit(() -> {
			ServerPlayerEntity victim = server.getPlayerManager().getPlayer(victimName);
			if (victim != null) {
				executeCommand(server, "title " + victimName + " times 20 60 20");
				executeCommand(server, "title " + victimName + " subtitle {\"text\":\"Death Note claims another soul...\",\"color\":\"red\"}");
				executeCommand(server, "title " + victimName + " title {\"text\":\"Your name was written\",\"color\":\"dark_red\"}");
				executeCommand(server, "playsound entity.lightning_bolt.thunder player @a " + victim.x + " " + victim.y + " " + victim.z + " 1 1");
				new Thread(() -> {
					try {
						Thread.sleep(5000);
						server.submit(() -> {
							executeCommand(server, "particle smoke " + victim.x + " " + (victim.y + 1) + " " + victim.z + " 0.5 0.5 0.5 0.1 100");
							executeCommand(server, "kill " + victimName);
						});
					} catch (InterruptedException e) {
						LOGGER.error("Death Note effect interrupted", e);
					}
				}).start();
			} else {
				LivingEntity target = findLookedAtMob(writer);
				if (target != null) {
					executeCommand(server, "playsound entity.lightning_bolt.thunder player @a " + target.x + " " + target.y + " " + target.z + " 1 1");
					executeCommand(server, "particle smoke " + target.x + " " + (target.y + 1) + " " + target.z + " 0.5 0.5 0.5 0.1 100");
					target.setHealth(0.0F);
				}
			}
		});
	}

	/**
	 * Finds the living, non-player mob the writer is aiming at: cast the look
	 * vector from the eyes, pick the closest entity whose bounding box the ray
	 * passes through, then reject it if a block is in the way.
	 */
	private static LivingEntity findLookedAtMob(ServerPlayerEntity writer) {
		World world = writer.world;
		Vec3d start = writer.getCameraPosVec(1.0F);
		Vec3d look = writer.getRotationVector(1.0F);

		LivingEntity best = null;
		double bestDistSq = Double.MAX_VALUE;
		double bestProj = 0.0;
		for (Object o : world.loadedEntities) {
			if (!(o instanceof Entity)) {
				continue;
			}
			Entity entity = (Entity) o;
			if (!(entity instanceof LivingEntity) || entity == writer || entity instanceof PlayerEntity) {
				continue;
			}
			LivingEntity living = (LivingEntity) entity;
			if (living.getHealth() <= 0.0F) {
				continue;
			}
			Box box = entity.getBoundingBox().expand(1.0, 1.0, 1.0);
			Vec3d center = new Vec3d((box.minX + box.maxX) / 2.0, (box.minY + box.maxY) / 2.0, (box.minZ + box.maxZ) / 2.0);
			double proj = center.subtract(start).dotProduct(look);
			if (proj <= 0.0 || proj > MAX_TARGET_DISTANCE) {
				continue;
			}
			Vec3d closest = new Vec3d(
					Math.max(box.minX, Math.min(box.maxX, start.x + look.x * proj)),
					Math.max(box.minY, Math.min(box.maxY, start.y + look.y * proj)),
					Math.max(box.minZ, Math.min(box.maxZ, start.z + look.z * proj)));
			double distSq = closest.squaredDistanceTo(start.add(look.x * proj, look.y * proj, look.z * proj));
			if (distSq < bestDistSq) {
				best = living;
				bestDistSq = distSq;
				bestProj = proj;
			}
		}
		if (best == null) {
			return null;
		}

		Vec3d end = start.add(look.x * MAX_TARGET_DISTANCE, look.y * MAX_TARGET_DISTANCE, look.z * MAX_TARGET_DISTANCE);
		if (world.rayTrace(start, end) != null) {
			double blockDistSq = world.rayTrace(start, end).pos.squaredDistanceTo(start);
			if (blockDistSq < bestProj * bestProj) {
				return null;
			}
		}
		return best;
	}

	private static void executeCommand(MinecraftServer server, String command) {
		server.getCommandManager().execute(server, command);
	}
}
