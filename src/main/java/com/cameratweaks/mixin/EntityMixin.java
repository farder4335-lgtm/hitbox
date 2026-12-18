package com.cameratweaks.mixin;

import com.cameratweaks.CameraConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/**
	 * The crosshair target check inflates every entity's bounding box by this value,
	 * so returning a bigger number makes living entities easier to hit.
	 */
	@Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
	private void cameratweaks$bobbing(CallbackInfoReturnable<Float> cir) {
		if (!CameraConfig.isActive()) {
			return;
		}
		Entity self = (Entity) (Object) this;
		if (!(self instanceof LivingEntity)) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		// Only the client thread; never touch the integrated server's copies or ourselves.
		if (!mc.isSameThread() || self == mc.player) {
			return;
		}
		cir.setReturnValue(CameraConfig.strength());
	}
}
