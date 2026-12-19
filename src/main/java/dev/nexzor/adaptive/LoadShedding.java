package dev.nexzor.adaptive;

import dev.nexzor.FeatureGuard;
import dev.nexzor.config.NexzorConfig;

public final class LoadShedding {

	private static final double[] SCALES = {1.0, 0.85, 0.7, 0.55};

	public static volatile boolean enabled;
	private static boolean working = true;
	private static int fpsLow;
	private static int fpsHigh;
	private static int maxLevel;
	private static long intervalNanos;
	private static int level;
	private static long lastChangeNanos;
	private static int highStreak;

	private LoadShedding() {
	}

	public static void init(NexzorConfig config) {
		NexzorConfig.LoadShedding shedding = config.loadShedding;
		enabled = shedding.enabled;
		fpsLow = shedding.fpsLow;
		fpsHigh = shedding.fpsHigh;
		maxLevel = shedding.maxLevel;
		intervalNanos = shedding.changeIntervalSeconds * 1_000_000_000L;
		level = 0;
		highStreak = 0;
		working = true;
	}

	// applied to cull distances and particle caps while the level is raised
	public static double scale() {
		return SCALES[Math.min(level, SCALES.length - 1)];
	}

	public static void tick() {
		if (!enabled || !working) {
			return;
		}
		try {
			int fps = FrameTimeTracker.framesPerSecond();
			if (fps < 0) {
				return;
			}
			long now = System.nanoTime();
			if (fps < fpsLow) {
				highStreak = 0;
				if (level < maxLevel && now - lastChangeNanos >= intervalNanos) {
					level++;
					lastChangeNanos = now;
				}
			} else if (fps > fpsHigh) {
				highStreak++;
				if (highStreak >= 40 && level > 0 && now - lastChangeNanos >= intervalNanos) {
					level--;
					lastChangeNanos = now;
					highStreak = 0;
				}
			} else {
				highStreak = 0;
			}
		} catch (Throwable t) {
			working = false;
			level = 0;
			FeatureGuard.logOnce("loadShedding", t);
		}
	}
}
