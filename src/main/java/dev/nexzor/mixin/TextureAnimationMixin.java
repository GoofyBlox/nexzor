package dev.nexzor.mixin;

import dev.nexzor.culling.TextureAnimationThrottle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlasSprite.class)
public abstract class TextureAnimationMixin {

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexzor$throttleAnimation(CallbackInfo ci) {
		if (!TextureAnimationThrottle.enabled) return;
		try {
			if (!TextureAnimationThrottle.shouldAdvance(this)) ci.cancel();
		} catch (Throwable t) {
			TextureAnimationThrottle.disable(t);
		}
	}
}
