package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.NumberSetting;

public class FullbrightModule extends Module {

	public FullbrightModule() {
		super("Fullbright", Category.RENDER);
		addSetting(new NumberSetting("Gamma", 15.0, 1.0, 15.0, 0.5));
	}
}
