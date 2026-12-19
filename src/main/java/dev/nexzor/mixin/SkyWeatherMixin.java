package dev.nexzor.mixin;

import dev.nexzor.culling.SkyWeather;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class SkyWeatherMixin {

	@Inject(method = "renderSky", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$cheaperSky(CallbackInfo ci) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperSky) return;
		try {
			ci.cancel();
		} catch (Throwable t) {
			SkyWeather.disable(t);
		}
	}

	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$cheaperClouds(CallbackInfo ci) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperClouds) return;
		try {
			ci.cancel();
		} catch (Throwable t) {
			SkyWeather.disable(t);
		}
	}

	@Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$reduceWeather(CallbackInfo ci) {
		if (!SkyWeather.enabled || !SkyWeather.reduceWeather) return;
		try {
			ci.cancel();
		} catch (Throwable t) {
			SkyWeather.disable(t);
		}
	}
}
