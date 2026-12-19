package dev.nexzor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nexzor.culling.EntityCuller;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class ShadowMixin {

	@Inject(
			method = "renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/Level;F)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private static void nexzor$cullShadow(PoseStack poseStack, MultiBufferSource bufferSource, Entity entity, float alpha, float partialTick, Level level, float scale, CallbackInfo ci) {
		if (!EntityCuller.enabled) return;
		try {
			if (EntityCuller.shouldSkipShadow(entity)) ci.cancel();
		} catch (Throwable t) {
			EntityCuller.disable(t);
		}
	}
}
