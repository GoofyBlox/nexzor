package dev.nexzor.mixin;

import dev.nexzor.culling.LightmapThrottle;
import net.minecraft.client.renderer.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapThrottleMixin {

	@Inject(method = "update(F)V", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$throttleLightmap(CallbackInfo ci) {
		if (!LightmapThrottle.enabled) return;
		try {
			if (!LightmapThrottle.shouldUpdate()) ci.cancel();
		} catch (Throwable t) {
			LightmapThrottle.disable(t);
		}
	}
}
