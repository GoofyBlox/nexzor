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
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexzorClient implements ClientModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger("nexzor");

	private boolean markerCleared;

	@Override
	public void onInitializeClient() {
		boolean previousFailed = SafeMode.checkAtStartup();
		NexzorConfig config = NexzorConfig.load();
		EntityCuller.init(config);
		BlockEntityCuller.init(config);
		ParticleBudget.init(config);
		TextureAnimationThrottle.init(config);
		SkyWeather.init(config);
		LightmapThrottle.init(config);
		FrameTimeTracker.init();
		AdaptiveRenderDistance.init(config);
		LoadShedding.init(config);
		ModConflicts.apply();
		if (previousFailed) {
			SafeMode.disableMixinFeatures();
			LOGGER.warn("Nexzor: the previous start did not finish, all Mixin features are off for this session");
		}
		FirstLaunchSetup.prepare(config);

		WorldRenderEvents.START.register(context -> FrameTimeTracker.sampleFrame());
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ParticleBudget.resetTick();
			AdaptiveRenderDistance.tick();
			LoadShedding.tick();
		});
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!markerCleared && screen instanceof TitleScreen) {
				markerCleared = true;
				SafeMode.clearMarker();
			}
		});
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> FirstLaunchSetup.applyIfNeeded());
	}
}
