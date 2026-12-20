package dev.nexzor.config;

import dev.nexzor.NexzorClient;
import dev.nexzor.culling.BlockEntityCuller;
import dev.nexzor.culling.EntityCuller;
import dev.nexzor.culling.LightmapThrottle;
import dev.nexzor.culling.ParticleBudget;
import dev.nexzor.culling.SkyWeather;
import dev.nexzor.culling.TextureAnimationThrottle;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class SafeMode {

	private static final Path MARKER = FabricLoader.getInstance().getConfigDir().resolve("nexzor_startup.marker");
	private static boolean active;

	private SafeMode() {
	}

	// the marker exists before the title screen loads and is deleted there;
	// a leftover marker means the previous session died during startup
	public static boolean checkAtStartup() {
		try {
			active = Files.exists(MARKER);
			Files.write(MARKER, new byte[0]);
		} catch (Exception e) {
			NexzorClient.LOGGER.warn("Nexzor: startup marker not writable: {}", e.toString());
		}
		return active;
	}

	public static void clearMarker() {
		try {
			Files.deleteIfExists(MARKER);
		} catch (Exception ignored) {
		}
	}

	public static void disableMixinFeatures() {
		EntityCuller.enabled = false;
		EntityCuller.limitsEnabled = false;
		BlockEntityCuller.enabled = false;
		ParticleBudget.enabled = false;
		TextureAnimationThrottle.enabled = false;
		SkyWeather.enabled = false;
		LightmapThrottle.enabled = false;
	}
}
