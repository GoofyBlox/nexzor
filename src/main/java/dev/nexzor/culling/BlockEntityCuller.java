package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.adaptive.LoadShedding;
import dev.nexzor.config.NexzorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class BlockEntityCuller {

	public static volatile boolean enabled;
	private static volatile double distance;

	private BlockEntityCuller() {
	}

	public static void init(NexzorConfig config) {
		enabled = config.blockEntityCulling.enabled;
		distance = config.blockEntityCulling.entityCullDistance;
	}

	public static void disable(Throwable error) {
		enabled = false;
		FeatureGuard.logOnce("blockEntityCulling", error);
	}

	public static boolean shouldSkip(BlockEntity blockEntity) {
		if (blockEntity == null) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null) {
			return false;
		}
		Entity viewer = minecraft.getCameraEntity();
		if (viewer == null) {
			viewer = minecraft.player;
		}
		if (viewer == null) {
			return false;
		}
		BlockPos pos = blockEntity.getBlockPos();
		double limit = distance * LoadShedding.scale();
		double dx = (pos.getX() + 0.5) - viewer.getX();
		double dy = (pos.getY() + 0.5) - viewer.getY();
		double dz = (pos.getZ() + 0.5) - viewer.getZ();
		return dx * dx + dy * dy + dz * dz > limit * limit;
	}
}
