package dev.nexzor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nexzor.culling.BlockEntityCuller;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderMixin {

	@Inject(
			method = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void nexzor$cullBlockEntity(BlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, CallbackInfo ci) {
		if (!BlockEntityCuller.enabled) return;
		try {
			if (BlockEntityCuller.shouldSkip(blockEntity)) ci.cancel();
		} catch (Throwable t) {
			BlockEntityCuller.disable(t);
		}
	}
}
