package dev.nexzor.mixin;

import dev.nexzor.culling.EntityCuller;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tier 2 entity distance culling. Declining the dispatcher's visibility
 * decision keeps the whole entity (extract, render state, shadow) off the
 * frame. Dropped entities are simulated normally: this is draw-only.
 *
 * <p>Target verified against 1.21.11 sources: {@code EntityRenderDispatcher
 * .shouldRender(Entity, Frustum, double, double, double)}.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderMixin {

	@Inject(
		method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
		at = @At("HEAD"),
		cancellable = true,
		require = 0)
	private void nexzor$skipDistantEntity(Entity entity, Frustum frustum, double x, double y, double z,
			CallbackInfoReturnable<Boolean> cir) {
		if (!EntityCuller.enabled) return;
		try {
			if (EntityCuller.shouldSkip(entity)) {
				cir.setReturnValue(false);
			}
		} catch (Throwable t) {
			EntityCuller.disable(t);
		}
	}
}
