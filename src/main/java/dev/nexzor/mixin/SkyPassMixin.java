package dev.nexzor.mixin;

import dev.nexzor.culling.SkyWeather;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Tier 2 cheap sky rendering: while enabled with {@code cheaperSky}, the sky
 * dome pass (gradient, sun, moon, stars) is skipped and the flat fog color
 * shows instead, like classic "fast sky" options. Day, night and weather
 * still read through the flat sky color.
 *
 * <p>Target verified against 1.21.11 sources: {@code LevelRenderer.renderLevel
 * (GraphicsResourceAllocator, DeltaTracker, boolean, Camera, Matrix4f,
 * Matrix4f, Matrix4f, GpuBufferSlice, Vector4f, boolean)} where the final
 * boolean is {@code renderSky}.
 */
@Mixin(LevelRenderer.class)
public abstract class SkyPassMixin {

	@ModifyVariable(
		method = "renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
		at = @At("HEAD"),
		argsOnly = true,
		index = 9,
		require = 0)
	private boolean nexzor$flatSky(boolean renderSky) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperSky) return renderSky;
		try {
			return false;
		} catch (Throwable t) {
			SkyWeather.disable(t);
			return renderSky;
		}
	}
}
