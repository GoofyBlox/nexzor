package dev.nexzor.adaptive;

import dev.nexzor.FeatureGuard;
import dev.nexzor.config.NexzorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

public final class AdaptiveRenderDistance {

	public static volatile boolean enabled;
	private static boolean working = true;
	private static int fpsLow;
	private static int fpsHigh;
	private static int minRenderDistance;
	private static long intervalNanos;
	private static int ceiling = -1;
	private static int current = -1;
	private static long lastChangeNanos;
	private static int highStreak;

	private AdaptiveRenderDistance() {
	}

	public static void init(NexzorConfig config) {
		NexzorConfig.AdaptiveRenderDistance adaptive = config.adaptiveRenderDistance;
		enabled = adaptive.enabled;
		fpsLow = adaptive.fpsLow;
		fpsHigh = adaptive.fpsHigh;
		minRenderDistance = adaptive.minRenderDistance;
		intervalNanos = adaptive.changeIntervalSeconds * 1_000_000_000L;
		ceiling = -1;
		current = -1;
		highStreak = 0;
		working = true;
	}

	public static void tick() {
		if (!enabled || !working) {
			return;
		}
		try {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null || minecraft.options == null || minecraft.level == null) {
				return;
			}
			OptionInstance<Integer> option = minecraft.options.getRenderDistance();
			int chosen = option.get();
			if (current < 0 || chosen != current) {
				// the player changed the option, their value is the new bound
				ceiling = chosen;
				current = chosen;
				return;
			}
			int fps = FrameTimeTracker.framesPerSecond();
			if (fps < 0) {
				return;
			}
			long now = System.nanoTime();
			if (fps < fpsLow) {
				highStreak = 0;
				if (current > minRenderDistance && now - lastChangeNanos >= intervalNanos) {
					current--;
					option.set(current);
					lastChangeNanos = now;
				}
			} else if (fps > fpsHigh) {
				highStreak++;
				// the FPS must stay high for two seconds before the distance grows
				if (highStreak >= 40 && current < ceiling && now - lastChangeNanos >= intervalNanos) {
					current++;
					option.set(current);
					lastChangeNanos = now;
					highStreak = 0;
				}
			} else {
				highStreak = 0;
			}
		} catch (Throwable t) {
			working = false;
			FeatureGuard.logOnce("adaptiveRenderDistance", t);
		}
	}
}
