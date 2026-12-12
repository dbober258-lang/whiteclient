package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;

public class NoRenderModule extends Module {

	public NoRenderModule() {
		super("NoRender", Category.RENDER);
		addSetting(new BoolSetting("HurtCam", true));
		addSetting(new BoolSetting("Fire", true));
	}
}
