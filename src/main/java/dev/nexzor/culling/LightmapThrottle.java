package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.config.NexzorConfig;

public final class LightmapThrottle {

	public static volatile boolean enabled;

	private static volatile long intervalNanos;
	private static long lastNanos;

	private LightmapThrottle() {
	}

	public static void init(NexzorConfig config) {
		enabled = config.lightmapThrottle.enabled;
		intervalNanos = config.lightmapThrottle.intervalMs * 1_000_000L;
	}

	public static void disable(Throwable error) {
		enabled = false;
		FeatureGuard.logOnce("lightmapThrottle", error);
	}

	public static boolean shouldUpdate() {
		long now = System.nanoTime();
		if (now - lastNanos >= intervalNanos) {
			lastNanos = now;
			return true;
		}
		return false;
	}
}
