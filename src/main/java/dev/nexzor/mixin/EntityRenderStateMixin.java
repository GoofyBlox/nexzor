package dev.nexzor.mixin;

import dev.nexzor.culling.EntityCuller;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tier 2 name tag and shadow distance limits. After the base extractor has
 * filled the render state, the name tag is cleared and the shadow radius
 * zeroed for entities beyond the configured distances. Draw-only: the entity
 * itself keeps being simulated.
 *
 * <p>Target verified against 1.21.11 sources: {@code EntityRenderer
 * .extractRenderState(Entity, EntityRenderState, float)} with state fields
 * {@code nameTag}, {@code distanceToCameraSq} and {@code shadowRadius}.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRenderStateMixin {

	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
		at = @At("TAIL"),
		require = 0)
	private void nexzor$limitDistantNameTag(Entity entity, EntityRenderState state, float tickProgress,
			CallbackInfo ci) {
		if (!EntityCuller.limitsEnabled) return;
		try {
			if (EntityCuller.shouldSkipNameTag(entity)) {
				state.nameTag = null;
			}
		} catch (Throwable t) {
			EntityCuller.disableLimits(t);
		}
	}

	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
		at = @At("TAIL"),
		require = 0)
	private void nexzor$limitDistantShadow(Entity entity, EntityRenderState state, float tickProgress,
			CallbackInfo ci) {
		if (!EntityCuller.limitsEnabled) return;
		try {
			if (EntityCuller.shouldSkipShadow(entity)) {
				state.shadowRadius = 0.0F;
			}
		} catch (Throwable t) {
			EntityCuller.disableLimits(t);
		}
	}
}
