package dev.nexzor;

import dev.nexzor.adaptive.AdaptiveRenderDistance;
import dev.nexzor.adaptive.FrameTimeTracker;
import dev.nexzor.adaptive.LoadShedding;
import dev.nexzor.config.FirstLaunchSetup;
import dev.nexzor.config.ModConflicts;
import dev.nexzor.config.NexzorConfig;
import dev.nexzor.config.SafeMode;
import dev.nexzor.culling.BlockEntityCuller;
import dev.nexzor.culling.EntityCuller;
import dev.nexzor.culling.LightmapThrottle;
import dev.nexzor.culling.ParticleBudget;
import dev.nexzor.culling.SkyWeather;
import dev.nexzor.culling.TextureAnimationThrottle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side entry point. No server entrypoint exists: this mod touches
 * rendering and client-side settings only.
 */
public final class NexzorClient implements ClientModInitializer {
	public static final String MOD_ID = "nexzor";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("Nexzor starting (client only)");

		boolean safeMode = SafeMode.checkAtStartup();
		NexzorConfig config = NexzorConfig.load();

		EntityCuller.init(config);
		BlockEntityCuller.init(config);
		ParticleBudget.init(config);
		TextureAnimationThrottle.init(config);
		SkyWeather.init(config);
		LightmapThrottle.init(config);
		AdaptiveRenderDistance.init(config);
		LoadShedding.init(config);

		ModConflicts.apply();
		if (safeMode) {
			SafeMode.disableMixinFeatures();
			LOGGER.warn("Nexzor: previous session died during startup, mixin features are off this session");
		}

		FirstLaunchSetup.runIfDue(config);

		FrameTimeTracker.init();
		WorldRenderEvents.START_MAIN.register(context -> FrameTimeTracker.sampleFrame());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			try {
				ParticleBudget.resetTick();
				AdaptiveRenderDistance.tick();
				LoadShedding.tick();
			} catch (Throwable t) {
				FeatureGuard.logOnce("clientTick", t);
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof TitleScreen) {
				SafeMode.clearMarker();
			}
		});

		LOGGER.info("Nexzor ready");
	}
}
