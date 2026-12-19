package dev.nexzor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nexzor.culling.EntityCuller;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class NameTagMixin {

	@Inject(
			method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void nexzor$cullNameTag(Entity entity, Component name, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTick, CallbackInfo ci) {
		if (!EntityCuller.enabled) return;
		try {
			if (EntityCuller.shouldSkipNameTag(entity)) ci.cancel();
		} catch (Throwable t) {
			EntityCuller.disable(t);
		}
	}
}
