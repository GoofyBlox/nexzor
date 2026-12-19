package dev.nexzor.mixin;

import dev.nexzor.culling.ParticleBudget;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleLimiterMixin {

	// the short addParticle overloads delegate to this one
	@Inject(
			method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void nexzor$limitParticle(ParticleOptions particleOptions, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, CallbackInfo ci) {
		if (!ParticleBudget.enabled) return;
		try {
			if (!ParticleBudget.allow(particleOptions, x, y, z)) ci.cancel();
		} catch (Throwable t) {
			ParticleBudget.disable(t);
		}
	}
}
