package dev.nexzor.config;

import dev.nexzor.FeatureGuard;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One-time first-launch setup for low-end devices. Applies the low-end
 * profile only while {@code firstLaunchDone} is false, then records the flag
 * so settings are never touched again. Only lowers values, never raises
 * anything, and never alters simulation distance, hitboxes or interaction.
 *
 * <p>Profile: render distance 8, graphics FAST, clouds OFF, biome blend 2,
 * smooth lighting OFF, entity distance 75%, particles DECREASED, mipmap 0.
 * The first four numeric knobs live in the config; the rest are fixed values.
 *
 * <p>Option accessors verified against 1.21.11 sources: {@code renderDistance()},
 * {@code graphicsPreset()}, {@code cloudStatus()}, {@code particles()},
 * {@code entityDistanceScaling()}, {@code ambientOcclusion()}, {@code save()}.
 */
public final class FirstLaunchSetup {
	private static final Logger LOGGER = LoggerFactory.getLogger("nexzor.firstlaunch");

	private FirstLaunchSetup() {
	}

	public static void runIfDue(NexzorConfig config) {
		try {
			if (config.firstLaunchDone || !config.firstLaunch.enabled) {
				return;
			}
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null || minecraft.options == null) {
				return;
			}
			Options options = minecraft.options;
			NexzorConfig.FirstLaunch firstLaunch = config.firstLaunch;

			lowerInt(options.renderDistance(), firstLaunch.renderDistance);
			lowerDouble(options.entityDistanceScaling(), firstLaunch.entityDistanceScaling);
			lowerInt(options.biomeBlendRadius(), firstLaunch.biomeBlendRadius);
			lowerInt(options.mipmapLevels(), firstLaunch.mipmapLevels);
			lowerPreset(options, GraphicsPreset.FAST);
			lowerClouds(options, CloudStatus.OFF);
			offLighting(options);
			lowerParticles(options, ParticleStatus.DECREASED);

			options.save();
			config.firstLaunchDone = true;
			config.save();
			LOGGER.info("Low-end profile applied once; these settings are yours to keep");
		} catch (Throwable t) {
			FeatureGuard.logOnce("firstLaunch", t);
		}
	}

	private static void lowerInt(OptionInstance<Integer> option, int value) {
		if (option == null || value < 0) {
			return;
		}
		Integer current = option.get();
		if (current != null && value < current) {
			option.set(value);
		}
	}

	private static void lowerDouble(OptionInstance<Double> option, double value) {
		if (option == null || value < 0) {
			return;
		}
		Double current = option.get();
		if (current != null && value < current) {
			option.set(value);
		}
	}

	private static void lowerPreset(Options options, GraphicsPreset target) {
		GraphicsPreset current = options.graphicsPreset().get();
		if (current != null && presetRank(target) < presetRank(current)) {
			options.graphicsPreset().set(target);
		}
	}

	private static int presetRank(GraphicsPreset preset) {
		return switch (preset.name()) {
			case "FAST" -> 0;
			case "FANCY" -> 1;
			case "FABULOUS" -> 2;
			default -> 3;
		};
	}

	private static void lowerClouds(Options options, CloudStatus target) {
		CloudStatus current = options.cloudStatus().get();
		if (current != null && cloudRank(target) < cloudRank(current)) {
			options.cloudStatus().set(target);
		}
	}

	private static int cloudRank(CloudStatus status) {
		return switch (status.name()) {
			case "OFF" -> 0;
			case "FAST" -> 1;
			case "FANCY" -> 2;
			default -> 3;
		};
	}

	private static void offLighting(Options options) {
		Boolean current = options.ambientOcclusion().get();
		if (Boolean.TRUE.equals(current)) {
			options.ambientOcclusion().set(false);
		}
	}

	private static void lowerParticles(Options options, ParticleStatus target) {
		ParticleStatus current = options.particles().get();
		if (current != null && particleRank(target) < particleRank(current)) {
			options.particles().set(target);
		}
	}

	private static int particleRank(ParticleStatus status) {
		return switch (status.name()) {
			case "ALL" -> 2;
			case "DECREASED" -> 1;
			case "MINIMAL" -> 0;
			default -> -1;
		};
	}
}
