package dev.nexzor.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nexzor.NexzorClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NexzorConfig {

	public static final class FirstLaunch {
		public boolean enabled = true;
		public int renderDistance = 8;
		public double entityDistanceScaling = 0.75;
		public int biomeBlendRadius = 2;
		public int mipmapLevels = 0;
	}

	public static final class AdaptiveRenderDistance {
		public boolean enabled = true;
		public int fpsLow = 30;
		public int fpsHigh = 55;
		public int minRenderDistance = 4;
		public int changeIntervalSeconds = 5;
	}

	public static final class LoadShedding {
		public boolean enabled = true;
		public int fpsLow = 25;
		public int fpsHigh = 50;
		public int changeIntervalSeconds = 4;
		public int maxLevel = 3;
	}

	public static final class EntityCulling {
		public boolean enabled = true;
		public int hostileDistance = 48;
		public int passiveDistance = 40;
		public int itemDistance = 32;
		public int armorStandDistance = 32;
		public int projectileDistance = 24;
		public int playerDistance = 96;
		public int otherDistance = 40;
		public int nameTagDistance = 48;
		public int shadowDistance = 24;
	}

	public static final class BlockEntityCulling {
		public boolean enabled = true;
		public int entityCullDistance = 48;
	}

	public static final class Particles {
		public boolean enabled = true;
		public int particleCap = 600;
		public int heavyParticleCap = 60;
		public int viewDistance = 64;
	}

	public static final class TextureAnimation {
		public boolean enabled = true;
		public int intervalMs = 100;
	}

	public static final class SkyWeather {
		public boolean enabled = true;
		public boolean reduceWeather = true;
		public double weatherStrength = 0.35;
		public boolean cheaperSky = true;
		public boolean cheaperClouds = true;
		public boolean cheaperFog = true;
	}

	public static final class LightmapThrottle {
		public boolean enabled = true;
		public int intervalMs = 50;
	}

	public FirstLaunch firstLaunch = new FirstLaunch();
	public AdaptiveRenderDistance adaptiveRenderDistance = new AdaptiveRenderDistance();
	public LoadShedding loadShedding = new LoadShedding();
	public EntityCulling entityCulling = new EntityCulling();
	public BlockEntityCulling blockEntityCulling = new BlockEntityCulling();
	public Particles particles = new Particles();
	public TextureAnimation textureAnimation = new TextureAnimation();
	public SkyWeather skyWeather = new SkyWeather();
	public LightmapThrottle lightmapThrottle = new LightmapThrottle();
	public boolean firstLaunchDone = false;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("nexzor.json");

	public static NexzorConfig load() {
		NexzorConfig config = null;
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				config = GSON.fromJson(reader, NexzorConfig.class);
			} catch (Exception e) {
				config = null;
			}
		}
		if (config == null) {
			config = new NexzorConfig();
		}
		config.fillMissing();
		config.clamp();
		config.save();
		return config;
	}

	public void save() {
		try (Writer writer = Files.newBufferedWriter(PATH)) {
			GSON.toJson(this, writer);
		} catch (Exception e) {
			NexzorClient.LOGGER.warn("Nexzor: could not write {}: {}", PATH, e.toString());
		}
	}

	private void fillMissing() {
		if (firstLaunch == null) firstLaunch = new FirstLaunch();
		if (adaptiveRenderDistance == null) adaptiveRenderDistance = new AdaptiveRenderDistance();
		if (loadShedding == null) loadShedding = new LoadShedding();
		if (entityCulling == null) entityCulling = new EntityCulling();
		if (blockEntityCulling == null) blockEntityCulling = new BlockEntityCulling();
		if (particles == null) particles = new Particles();
		if (textureAnimation == null) textureAnimation = new TextureAnimation();
		if (skyWeather == null) skyWeather = new SkyWeather();
		if (lightmapThrottle == null) lightmapThrottle = new LightmapThrottle();
	}

	private void clamp() {
		firstLaunch.renderDistance = clampInt(firstLaunch.renderDistance, 2, 32);
		firstLaunch.entityDistanceScaling = clampDouble(firstLaunch.entityDistanceScaling, 0.5, 1.0);
		firstLaunch.biomeBlendRadius = clampInt(firstLaunch.biomeBlendRadius, 0, 7);
		firstLaunch.mipmapLevels = clampInt(firstLaunch.mipmapLevels, 0, 4);

		adaptiveRenderDistance.fpsLow = clampInt(adaptiveRenderDistance.fpsLow, 5, 240);
		adaptiveRenderDistance.fpsHigh = clampInt(adaptiveRenderDistance.fpsHigh, 5, 240);
		if (adaptiveRenderDistance.fpsHigh <= adaptiveRenderDistance.fpsLow) {
			adaptiveRenderDistance.fpsHigh = adaptiveRenderDistance.fpsLow + 1;
		}
		adaptiveRenderDistance.minRenderDistance = clampInt(adaptiveRenderDistance.minRenderDistance, 2, 32);
		adaptiveRenderDistance.changeIntervalSeconds = clampInt(adaptiveRenderDistance.changeIntervalSeconds, 1, 60);

		loadShedding.fpsLow = clampInt(loadShedding.fpsLow, 5, 240);
		loadShedding.fpsHigh = clampInt(loadShedding.fpsHigh, 5, 240);
		if (loadShedding.fpsHigh <= loadShedding.fpsLow) {
			loadShedding.fpsHigh = loadShedding.fpsLow + 1;
		}
		loadShedding.changeIntervalSeconds = clampInt(loadShedding.changeIntervalSeconds, 1, 60);
		loadShedding.maxLevel = clampInt(loadShedding.maxLevel, 1, 3);

		entityCulling.hostileDistance = clampInt(entityCulling.hostileDistance, 8, 256);
		entityCulling.passiveDistance = clampInt(entityCulling.passiveDistance, 8, 256);
		entityCulling.itemDistance = clampInt(entityCulling.itemDistance, 8, 256);
		entityCulling.armorStandDistance = clampInt(entityCulling.armorStandDistance, 8, 256);
		entityCulling.projectileDistance = clampInt(entityCulling.projectileDistance, 8, 256);
		// PvP targets must stay visible, so the player distance never drops below 64
		entityCulling.playerDistance = clampInt(entityCulling.playerDistance, 64, 256);
		entityCulling.otherDistance = clampInt(entityCulling.otherDistance, 8, 256);
		entityCulling.nameTagDistance = clampInt(entityCulling.nameTagDistance, 8, 256);
		entityCulling.shadowDistance = clampInt(entityCulling.shadowDistance, 4, 256);

		skyWeather.weatherStrength = clampDouble(skyWeather.weatherStrength, 0.0, 1.0);

		blockEntityCulling.entityCullDistance = clampInt(blockEntityCulling.entityCullDistance, 8, 256);

		particles.particleCap = clampInt(particles.particleCap, 50, 5000);
		particles.heavyParticleCap = clampInt(particles.heavyParticleCap, 5, 500);
		particles.viewDistance = clampInt(particles.viewDistance, 16, 256);

		textureAnimation.intervalMs = clampInt(textureAnimation.intervalMs, 16, 1000);
		lightmapThrottle.intervalMs = clampInt(lightmapThrottle.intervalMs, 16, 500);
	}

	private static int clampInt(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static double clampDouble(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
