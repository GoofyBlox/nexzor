package dev.nexzor.mixin;

import dev.nexzor.culling.BlockEntityCuller;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tier 2 block entity distance culling. Returning no render state from the
 * extract step drops the block entity's drawing only; the block entity keeps
 * existing and ticking normally.
 *
 * <p>Target verified against 1.21.11 sources: {@code BlockEntityRenderDispatcher
 * .tryExtractRenderState(BlockEntity, float, ModelFeatureRenderer
 * .CrumblingOverlay)} returning {@code BlockEntityRenderState} (null means
 * "do not draw").
 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderMixin {

	@Inject(
		method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;",
		at = @At("HEAD"),
		cancellable = true,
		require = 0)
	private void nexzor$skipDistantBlockEntity(BlockEntity blockEntity, float tickDelta,
			ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
			CallbackInfoReturnable<BlockEntityRenderState> cir) {
		if (!BlockEntityCuller.enabled) return;
		try {
			if (BlockEntityCuller.shouldSkip(blockEntity)) {
				cir.setReturnValue(null);
			}
		} catch (Throwable t) {
			BlockEntityCuller.disable(t);
		}
	}
}
