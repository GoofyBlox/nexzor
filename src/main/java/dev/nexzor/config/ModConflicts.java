package dev.nexzor.config;

import dev.nexzor.NexzorClient;
import dev.nexzor.culling.BlockEntityCuller;
import dev.nexzor.culling.EntityCuller;
import dev.nexzor.culling.SkyWeather;
import dev.nexzor.culling.TextureAnimationThrottle;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConflicts {

	private ModConflicts() {
	}

	// only features whose work is already done by another mod are turned off
	public static void apply() {
		if (loaded("sodium") || loaded("embeddium")) {
			if (TextureAnimationThrottle.enabled) {
				TextureAnimationThrottle.enabled = false;
				NexzorClient.LOGGER.info("Nexzor: textureAnimation off because Sodium or Embeddium is loaded");
			}
			if (SkyWeather.enabled) {
				SkyWeather.enabled = false;
				NexzorClient.LOGGER.info("Nexzor: skyWeather off because Sodium or Embeddium is loaded");
			}
		}
		if (loaded("iris")) {
			if (SkyWeather.enabled) {
				SkyWeather.enabled = false;
				NexzorClient.LOGGER.info("Nexzor: skyWeather off because Iris is loaded");
			}
		}
		if (loaded("entityculling")) {
			if (EntityCuller.enabled) {
				EntityCuller.enabled = false;
				NexzorClient.LOGGER.info("Nexzor: entityCulling off because EntityCulling is loaded");
			}
			if (BlockEntityCuller.enabled) {
				BlockEntityCuller.enabled = false;
				NexzorClient.LOGGER.info("Nexzor: blockEntityCulling off because EntityCulling is loaded");
			}
		}
	}

	private static boolean loaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}
}
