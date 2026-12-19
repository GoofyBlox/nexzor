package dev.nexzor.config;

import dev.nexzor.NexzorClient;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;

public final class FirstLaunchSetup {

	private static NexzorConfig config;
	private static boolean finished;

	private FirstLaunchSetup() {
	}

	public static void prepare(NexzorConfig configIn) {
		config = configIn;
		applyIfNeeded();
	}

	public static void applyIfNeeded() {
		if (finished || config == null) {
			return;
		}
		if (config.firstLaunchDone || !config.firstLaunch.enabled) {
			finished = true;
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			// options are not loaded yet; the CLIENT_STARTED callback retries
			return;
		}
		try {
			Options options = minecraft.options;
			NexzorConfig.FirstLaunch profile = config.firstLaunch;

			lowerInt(options.getRenderDistance(), profile.renderDistance);
			if (options.getGraphicsMode().get() != GraphicsStatus.FAST) {
				options.getGraphicsMode().set(GraphicsStatus.FAST);
			}
			if (options.getCloudsType().get() != CloudStatus.OFF) {
				options.getCloudsType().set(CloudStatus.OFF);
			}
			lowerInt(options.getBiomeBlendRadius(), profile.biomeBlendRadius);
			lowerDouble(options.getEntityDistanceScaling(), profile.entityDistanceScaling);
			if (options.getAoLevel().get() > 0) {
				options.getAoLevel().set(0);
			}
			// only ALL is above DECREASED; MINIMAL stays as the player set it
			if (options.getParticles().get() == ParticleStatus.ALL) {
				options.getParticles().set(ParticleStatus.DECREASED);
			}
			lowerInt(options.getMipmapLevels(), profile.mipmapLevels);
			options.save();

			config.firstLaunchDone = true;
			config.save();
			finished = true;
			NexzorClient.LOGGER.info("Nexzor: first-launch low-end profile applied (mipmap levels take effect after the next resource reload)");
		} catch (Throwable t) {
			finished = true;
			NexzorClient.LOGGER.warn("Nexzor: first-launch setup skipped after an error: {}", t.toString());
		}
	}

	private static void lowerInt(OptionInstance<Integer> option, int target) {
		if (option.get() > target) {
			option.set(target);
		}
	}

	private static void lowerDouble(OptionInstance<Double> option, double target) {
		if (option.get() > target) {
			option.set(target);
		}
	}
}
