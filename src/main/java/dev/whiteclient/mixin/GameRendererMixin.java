package dev.whiteclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.whiteclient.Whiteclient;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.Setting;

import net.minecraft.client.renderer.GameRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void whiteclient$cancelHurtCam(PoseStack poseStack, float partialTick, CallbackInfo ci) {
		Module noRender = Whiteclient.CORE.getModules().getByName("NoRender");
		if (noRender == null || !noRender.isEnabled()) {
			return;
		}

		BoolSetting hurtCam = findBool(noRender, "HurtCam");
		if (hurtCam != null && hurtCam.getValue()) {
			ci.cancel();
		}
	}

	private static BoolSetting findBool(Module module, String name) {
		for (Setting setting : module.getSettings()) {
			if (setting instanceof BoolSetting bool && setting.getName().equals(name)) {
				return bool;
			}
		}
		return null;
	}
}
