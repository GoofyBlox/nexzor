package dev.nexzor.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.nexzor.culling.SkyWeather;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tier 2 cheap cloud rendering. While the sky and weather feature runs with
 * {@code cheaperClouds}, reads of the cloud status option report OFF, so the
 * cloud layer is never extracted or drawn. The stored option is never
 * written; when the feature is off, clouds render exactly as configured.
 *
 * <p>Target verified against 1.21.11 sources: {@code OptionInstance.get()}
 * (read as {@code options.cloudStatus().get()}).
 */
@Mixin(OptionInstance.class)
public abstract class CloudOverrideMixin {

	@ModifyReturnValue(method = "get()Ljava/lang/Object;", at = @At("RETURN"))
	private Object nexzor$cheaperCloudRead(Object original) {
		if (!SkyWeather.enabled || !SkyWeather.cheaperClouds) return original;
		try {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null || minecraft.options == null
					|| minecraft.options.cloudStatus() != (Object) this) {
				return original;
			}
			return CloudStatus.OFF;
		} catch (Throwable t) {
			SkyWeather.disable(t);
			return original;
		}
	}
}
