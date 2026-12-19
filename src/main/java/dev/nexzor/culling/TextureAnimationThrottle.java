package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.config.NexzorConfig;

public final class TextureAnimationThrottle {

	public static volatile boolean enabled;

	private static final int SLOT_COUNT = 256;
	private static final int[] KEYS = new int[SLOT_COUNT];
	private static final long[] TIMES = new long[SLOT_COUNT];

	private static volatile long intervalNanos;

	private TextureAnimationThrottle() {
	}

	public static void init(NexzorConfig config) {
		enabled = config.textureAnimation.enabled;
		intervalNanos = config.textureAnimation.intervalMs * 1_000_000L;
	}

	public static void disable(Throwable error) {
		enabled = false;
		FeatureGuard.logOnce("textureAnimation", error);
	}

	// sprites are tracked in a fixed table keyed by identity so the render
	// path never allocates; a slot collision only animates one sprite early
	public static boolean shouldAdvance(Object sprite) {
		int hash = System.identityHashCode(sprite);
		int slot = hash & (SLOT_COUNT - 1);
		long now = System.nanoTime();
		if (KEYS[slot] != hash) {
			KEYS[slot] = hash;
			TIMES[slot] = now;
			return true;
		}
		if (now - TIMES[slot] >= intervalNanos) {
			TIMES[slot] = now;
			return true;
		}
		return false;
	}
}
