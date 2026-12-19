package dev.nexzor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nexzor.culling.EntityCuller;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderMixin {

	@Inject(
			method = "render(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void nexzor$cullEntity(Entity entity, double x, double y, double z, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
		if (!EntityCuller.enabled) return;
		try {
			if (EntityCuller.shouldSkip(entity)) ci.cancel();
		} catch (Throwable t) {
			EntityCuller.disable(t);
		}
	}
}
