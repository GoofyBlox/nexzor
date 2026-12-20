package dev.nexzor.mixin;

import dev.nexzor.culling.SkyWeather;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tier 2 cheap fog rendering: while enabled with {@code cheaperFog} and rain
 * still visible, the storm haze is replaced by clear-weather style fog that
 * ends at the render distance, using the same span formula the fog renderer
 * itself uses. Fog colors and everything else stay untouched.
 *
 * <p>Target verified against 1.21.11 sources: {@code AtmosphericFogEnvironment
 * .setupFog(FogData, Camera, ClientLevel, float, DeltaTracker)}; {@code FogData}
 * fields {@code environmentalStart} and {@code environmentalEnd}.
 */
@Mixin(AtmosphericFogEnvironment.class)
public abstract class AtmosphericFogMixin {

	@Inject(
		method = "setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V",
		at = @At("TAIL"),
		require = 0)
	private void nexzor$cheaperFog(FogData fog, Camera camera, ClientLevel level, float renderDistance,
			DeltaTracker deltaTracker, CallbackInfo ci) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperFog || SkyWeather.reduceWeather) return;
		try {
			if (level.getRainLevel(1.0F) <= 0.01F) {
				return;
			}
			// clear-weather style haze: same span the renderer uses for
			// render distance fog (clamp(rd / 10, 4, 64) blocks)
			float span = Math.max(4.0F, Math.min(renderDistance / 10.0F, 64.0F));
			fog.environmentalStart = renderDistance - span;
			fog.environmentalEnd = renderDistance;
		} catch (Throwable t) {
			SkyWeather.disable(t);
		}
	}
}
