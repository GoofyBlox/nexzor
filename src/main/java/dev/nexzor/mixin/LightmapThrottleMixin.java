package dev.nexzor.mixin;

import dev.nexzor.culling.LightmapThrottle;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tier 3 lightmap update throttling. The lightmap texture is recomputed at
 * most once per configured interval; frames in between keep the previous
 * lightmap texture. Only the baked texture is affected, never light values
 * used for gameplay.
 *
 * <p>Target class verified against 1.21.11 sources: {@code net.minecraft.client
 * .renderer.LightTexture}. The update entry point is matched by name with an
 * intentionally loose handler so the mixin stays inert if the name differs.
 */
@Mixin(LightTexture.class)
public abstract class LightmapThrottleMixin {

	@Inject(method = "update", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$skipLightmapUpdate(CallbackInfo ci) {
		if (!LightmapThrottle.enabled) return;
		try {
			if (!LightmapThrottle.shouldUpdate()) {
				ci.cancel();
			}
		} catch (Throwable t) {
			LightmapThrottle.disable(t);
		}
	}
}
