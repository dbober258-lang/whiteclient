package dev.whiteclient.module;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
	private final List<Module> modules = new ArrayList<>();

	public void register(Module module) {
		modules.add(module);
	}

	public List<Module> getModules() {
		return modules;
	}

	public List<Module> getByCategory(Category category) {
		return modules.stream()
			.filter(module -> module.getCategory() == category)
			.collect(Collectors.toList());
	}

	public Module getByName(String name) {
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase(name)) {
				return module;
			}
		}
		return null;
	}

	public void onKey(int keyCode) {
		if (keyCode < 0) {
			return;
		}
		for (Module module : modules) {
			if (module.getKeyCode() == keyCode) {
				module.toggle();
			}
		}
	}
}
