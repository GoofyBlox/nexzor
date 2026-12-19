package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.adaptive.LoadShedding;
import dev.nexzor.config.NexzorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

import java.util.HashSet;
import java.util.Set;

public final class ParticleBudget {

	public static volatile boolean enabled;

	private static final Set<ParticleType<?>> HEAVY = new HashSet<>();

	static {
		HEAVY.add(ParticleTypes.EXPLOSION);
		HEAVY.add(ParticleTypes.EXPLOSION_EMITTER);
		HEAVY.add(ParticleTypes.LARGE_SMOKE);
		HEAVY.add(ParticleTypes.SMOKE);
		HEAVY.add(ParticleTypes.DUST);
	}

	private static volatile double particleCap;
	private static volatile double heavyParticleCap;
	private static volatile double viewDistance;
	private static int spawned;
	private static int heavySpawned;

	private ParticleBudget() {
	}

	public static void init(NexzorConfig config) {
		NexzorConfig.Particles particles = config.particles;
		enabled = particles.enabled;
		particleCap = particles.particleCap;
		heavyParticleCap = particles.heavyParticleCap;
		viewDistance = particles.viewDistance;
		spawned = 0;
		heavySpawned = 0;
	}

	public static void resetTick() {
		spawned = 0;
		heavySpawned = 0;
	}

	public static void disable(Throwable error) {
		enabled = false;
		FeatureGuard.logOnce("particles", error);
	}

	public static boolean allow(ParticleOptions particleOptions, double x, double y, double z) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null) {
			return true;
		}
		Entity viewer = minecraft.getCameraEntity();
		if (viewer == null) {
			viewer = minecraft.player;
		}
		double scale = LoadShedding.scale();
		if (viewer != null) {
			double limit = viewDistance * scale;
			double dx = x - viewer.getX();
			double dy = y - viewer.getY();
			double dz = z - viewer.getZ();
			if (dx * dx + dy * dy + dz * dz > limit * limit) {
				return false;
			}
		}
		if (spawned >= particleCap * scale) {
			return false;
		}
		boolean heavy = HEAVY.contains(particleOptions.getType());
		if (heavy && heavySpawned >= heavyParticleCap * scale) {
			return false;
		}
		spawned++;
		if (heavy) {
			heavySpawned++;
		}
		return true;
	}
}
