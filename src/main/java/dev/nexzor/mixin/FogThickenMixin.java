package dev.nexzor.mixin;

import dev.nexzor.culling.SkyWeather;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BackgroundRenderer.class)
public abstract class FogThickenMixin {

	// rain thickens the fog; skipping that keeps the fog pass cheap
	@ModifyVariable(
			method = "applyFog(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/renderer/Fog;",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 0,
			require = 0
	)
	private boolean nexzor$thinWeatherFog(boolean thickenFog) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperFog) return thickenFog;
		try {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft != null && minecraft.level != null && minecraft.level.isRaining()) {
				return false;
			}
		} catch (Throwable t) {
			SkyWeather.disable(t);
		}
		return thickenFog;
	}
}
