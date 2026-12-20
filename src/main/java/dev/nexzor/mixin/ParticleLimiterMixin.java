package dev.nexzor.mixin;

import dev.nexzor.culling.ParticleBudget;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tier 2 particle limiting (adaptive load shedding). Every spawn passes
 * through {@code ClientLevel.addParticle}; only extra particle drawing is
 * dropped, never the simulation that requests particles.
 *
 * <p>Target verified against 1.21.11 sources: {@code ClientLevel.addParticle
 * (ParticleOptions, double, double, double, double, double, double)}.
 */
@Mixin(ClientLevel.class)
public abstract class ParticleLimiterMixin {

	@Inject(
		method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
		at = @At("HEAD"),
		cancellable = true,
		require = 0)
	private void nexzor$capParticleSpawn(ParticleOptions particle, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, CallbackInfo ci) {
		if (!ParticleBudget.enabled) return;
		try {
			if (!ParticleBudget.allow(particle, x, y, z)) {
				ci.cancel();
			}
		} catch (Throwable t) {
			ParticleBudget.disable(t);
		}
	}
}
