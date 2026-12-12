package dev.whiteclient.module.impl;

import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.NumberSetting;

public class TriggerBotModule extends Module {

	public TriggerBotModule() {
		super("TriggerBot", Category.COMBAT);
		addSetting(new BoolSetting("PlayersOnly", true));
		addSetting(new BoolSetting("IgnoreFriends", true));
		addSetting(new NumberSetting("MinCooldown", 0.92, 0.5, 1.0, 0.01));
	}
}
