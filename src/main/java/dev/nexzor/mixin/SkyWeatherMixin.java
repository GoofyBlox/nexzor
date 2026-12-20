package dev.nexzor.mixin;

import dev.nexzor.culling.SkyWeather;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/**
 * Tier 2 weather reduction: scales (or zeroes) the client-side rain and
 * thunder render levels. Weather simulation is untouched: this only makes
 * rain, snow, weather particles and rain fog cheap to render (or not render
 * at all).
 *
 * <p>Targets verified against 1.21.11 sources: {@code Level.getRainLevel(float)}
 * and {@code Level.getThunderLevel(float)}.
 */
@Mixin(Level.class)
public abstract class SkyWeatherMixin {

	@ModifyReturnValue(method = "getRainLevel(F)F", at = @At("RETURN"))
	private float nexzor$cheaperRain(float original) {
		if (!SkyWeather.enabled) return original;
		try {
			if (SkyWeather.reduceWeather) {
				return 0.0F;
			}
			return (float) (original * SkyWeather.weatherStrength);
		} catch (Throwable t) {
			SkyWeather.disable(t);
			return original;
		}
	}

	@ModifyReturnValue(method = "getThunderLevel(F)F", at = @At("RETURN"))
	private float nexzor$cheaperThunder(float original) {
		if (!SkyWeather.enabled) return original;
		try {
			if (SkyWeather.reduceWeather) {
				return 0.0F;
			}
			return (float) (original * SkyWeather.weatherStrength);
		} catch (Throwable t) {
			SkyWeather.disable(t);
			return original;
		}
	}
}
