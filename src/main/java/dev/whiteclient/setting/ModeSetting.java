package dev.whiteclient.setting;

import java.util.ArrayList;
import java.util.List;

public class ModeSetting extends Setting {
	private final List<String> modes;
	private int index;

	public ModeSetting(String name, String... modes) {
		super(name);
		this.modes = new ArrayList<>(List.of(modes));
		this.index = 0;
	}

	public String getValue() {
		return modes.isEmpty() ? "" : modes.get(index);
	}

	public void setValue(String value) {
		int found = modes.indexOf(value);
		if (found >= 0) {
			index = found;
		}
	}

	public String next() {
		if (!modes.isEmpty()) {
			index = (index + 1) % modes.size();
		}
		return getValue();
	}
}
