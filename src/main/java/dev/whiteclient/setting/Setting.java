package dev.whiteclient.setting;

public abstract class Setting {
	protected final String name;

	protected Setting(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}
}
