package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;

public class CoordinatesModule extends Module {

	public CoordinatesModule() {
		super("Coordinates", Category.RENDER);
		addSetting(new BoolSetting("Nether", true));
	}
}
