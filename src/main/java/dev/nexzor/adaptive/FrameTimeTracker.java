package dev.nexzor.adaptive;

import dev.nexzor.FeatureGuard;

public final class FrameTimeTracker {

	private static final long[] FRAME_NANOS = new long[64];
	private static int index;
	private static int count;
	private static long lastNanos;
	private static boolean working = true;

	private FrameTimeTracker() {
	}

	public static void init() {
		index = 0;
		count = 0;
		lastNanos = 0;
		working = true;
	}

	public static void sampleFrame() {
		if (!working) {
			return;
		}
		try {
			long now = System.nanoTime();
			if (lastNanos != 0) {
				long delta = now - lastNanos;
				// long gaps are loading screens and pauses, not frames
				if (delta > 0 && delta < 10_000_000_000L) {
					FRAME_NANOS[index] = delta;
					index = (index + 1) % FRAME_NANOS.length;
					if (count < FRAME_NANOS.length) {
						count++;
					}
				}
			}
			lastNanos = now;
		} catch (Throwable t) {
			working = false;
			FeatureGuard.logOnce("frametime", t);
		}
	}

	public static int framesPerSecond() {
		if (count < 4) {
			return -1;
		}
		long sum = 0;
		for (int i = 0; i < count; i++) {
			sum += FRAME_NANOS[i];
		}
		if (sum <= 0) {
			return -1;
		}
		return (int) (count * 1_000_000_000L / sum);
	}
}
