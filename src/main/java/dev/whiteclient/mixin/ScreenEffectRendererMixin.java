package dev.whiteclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.whiteclient.Whiteclient;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.Setting;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {

	@Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
	private static void whiteclient$cancelFireOverlay(PoseStack poseStack, MultiBufferSource bufferSource, TextureAtlasSprite sprite, CallbackInfo ci) {
		Module noRender = Whiteclient.CORE.getModules().getByName("NoRender");
		if (noRender == null || !noRender.isEnabled()) {
			return;
		}

		BoolSetting fire = findBool(noRender, "Fire");
		if (fire != null && fire.getValue()) {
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
