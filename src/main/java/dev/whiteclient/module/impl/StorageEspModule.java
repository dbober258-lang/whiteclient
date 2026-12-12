package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;

public class StorageEspModule extends Module {

	public StorageEspModule() {
		super("StorageESP", Category.RENDER);
		addSetting(new BoolSetting("Chests", true));
		addSetting(new BoolSetting("Barrels", true));
		addSetting(new BoolSetting("Shulkers", true));
	}
}
