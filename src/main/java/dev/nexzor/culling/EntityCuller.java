package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.adaptive.LoadShedding;
import dev.nexzor.config.NexzorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class EntityCuller {

	public static volatile boolean enabled;
	// name tag and shadow limits stay on when another mod does entity culling
	public static volatile boolean limitsEnabled;

	private static volatile double hostileDistance;
	private static volatile double passiveDistance;
	private static volatile double itemDistance;
	private static volatile double armorStandDistance;
	private static volatile double projectileDistance;
	private static volatile double playerDistance;
	private static volatile double otherDistance;
	private static volatile double nameTagDistance;
	private static volatile double shadowDistance;

	private EntityCuller() {
	}

	public static void init(NexzorConfig config) {
		NexzorConfig.EntityCulling culling = config.entityCulling;
		enabled = culling.enabled;
		limitsEnabled = culling.enabled;
		hostileDistance = culling.hostileDistance;
		passiveDistance = culling.passiveDistance;
		itemDistance = culling.itemDistance;
		armorStandDistance = culling.armorStandDistance;
		projectileDistance = culling.projectileDistance;
		playerDistance = culling.playerDistance;
		otherDistance = culling.otherDistance;
		nameTagDistance = culling.nameTagDistance;
		shadowDistance = culling.shadowDistance;
	}

	public static void disable(Throwable error) {
		enabled = false;
		limitsEnabled = false;
		FeatureGuard.logOnce("entityCulling", error);
	}

	public static void disableLimits(Throwable error) {
		limitsEnabled = false;
		FeatureGuard.logOnce("nameTagShadowLimits", error);
	}

	public static boolean shouldSkip(Entity entity) {
		return beyond(entity, limitFor(entity));
	}

	public static boolean shouldSkipNameTag(Entity entity) {
		return beyond(entity, nameTagDistance);
	}

	public static boolean shouldSkipShadow(Entity entity) {
		return beyond(entity, shadowDistance);
	}

	private static boolean beyond(Entity entity, double baseDistance) {
		if (entity == null) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || isProtected(minecraft, entity)) {
			return false;
		}
		Entity viewer = viewerOf(minecraft);
		if (viewer == null) {
			return false;
		}
		double limit = baseDistance * LoadShedding.scale();
		double dx = entity.getX() - viewer.getX();
		double dy = entity.getY() - viewer.getY();
		double dz = entity.getZ() - viewer.getZ();
		return dx * dx + dy * dy + dz * dz > limit * limit;
	}

	// the local player, the entity under the crosshair, and anything the
	// player rides, holds on a leash or shares a vehicle with stays visible
	private static boolean isProtected(Minecraft minecraft, Entity entity) {
		if (entity == minecraft.player) {
			return true;
		}
		if (entity == minecraft.crosshairPickEntity) {
			return true;
		}
		HitResult hit = minecraft.hitResult;
		if (hit != null && hit.getType() == HitResult.Type.ENTITY
				&& ((EntityHitResult) hit).getEntity() == entity) {
			return true;
		}
		if (entity.getVehicle() != null || entity.getControllingPassenger() != null) {
			return true;
		}
		if (entity instanceof Leashable leashable && leashable.isLeashed()) {
			return true;
		}
		Entity viewer = viewerOf(minecraft);
		return viewer != null && viewer.getVehicle() != null && viewer.getVehicle() == entity.getVehicle();
	}

	private static Entity viewerOf(Minecraft minecraft) {
		Entity viewer = minecraft.getCameraEntity();
		return viewer != null ? viewer : minecraft.player;
	}

	private static double limitFor(Entity entity) {
		if (entity instanceof Player) return playerDistance;
		if (entity instanceof Monster) return hostileDistance;
		if (entity instanceof ItemEntity) return itemDistance;
		if (entity instanceof ArmorStand) return armorStandDistance;
		if (entity instanceof Projectile) return projectileDistance;
		if (entity instanceof Mob) return passiveDistance;
		return otherDistance;
	}
}
