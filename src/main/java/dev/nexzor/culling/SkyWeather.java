package dev.nexzor.culling;

import dev.nexzor.FeatureGuard;
import dev.nexzor.config.NexzorConfig;

public final class SkyWeather {

	public static volatile boolean enabled;
	public static volatile boolean reduceWeather;
	public static volatile double weatherStrength;
	public static volatile boolean cheaperSky;
	public static volatile boolean cheaperClouds;
	public static volatile boolean cheaperFog;

	private SkyWeather() {
	}

	public static void init(NexzorConfig config) {
		NexzorConfig.SkyWeather skyWeather = config.skyWeather;
		enabled = skyWeather.enabled;
		reduceWeather = skyWeather.reduceWeather;
		weatherStrength = skyWeather.weatherStrength;
		cheaperSky = skyWeather.cheaperSky;
		cheaperClouds = skyWeather.cheaperClouds;
		cheaperFog = skyWeather.cheaperFog;
	}

	public static void disable(Throwable error) {
		enabled = false;
		FeatureGuard.logOnce("skyWeather", error);
	}
}
