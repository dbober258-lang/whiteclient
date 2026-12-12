package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;

public class ArmorHudModule extends Module {

	public ArmorHudModule() {
		super("ArmorHUD", Category.RENDER);
		addSetting(new BoolSetting("Durability", true));
	}
}
