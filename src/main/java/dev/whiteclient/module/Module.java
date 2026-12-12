package dev.whiteclient.module;

import dev.whiteclient.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
	private final String name;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();
	private boolean enabled;
	private int keyCode = -1;

	protected Module(String name, Category category) {
		this.name = name;
		this.category = category;
	}

	public String getName() {
		return name;
	}

	public Category getCategory() {
		return category;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public int getKeyCode() {
		return keyCode;
	}

	public void setKeyCode(int keyCode) {
		this.keyCode = keyCode;
	}

	public void addSetting(Setting setting) {
		settings.add(setting);
	}

	public List<Setting> getSettings() {
		return settings;
	}

	public void onEnable() {
	}

	public void onDisable() {
	}
}
