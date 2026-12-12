package dev.whiteclient.ui;

import dev.whiteclient.ClientCore;
import dev.whiteclient.Whiteclient;
import dev.whiteclient.module.Category;
import dev.whiteclient.module.Module;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.ModeSetting;
import dev.whiteclient.setting.NumberSetting;
import dev.whiteclient.setting.Setting;
import dev.whiteclient.util.CoordMath;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClickGuiScreen extends Screen {
	private static final int TOP = 10;
	private static final int COLUMN_WIDTH = 110;
	private static final int COLUMN_GAP = 10;
	private static final int HEADER_HEIGHT = 14;
	private static final int ROW_HEIGHT = 14;
	private static final int SETTING_HEIGHT = 12;

	private static final int COLUMN_BG = 0xFF1A1A1A;
	private static final int HEADER_BG = 0xFF2B2B2B;
	private static final int HEADER_TEXT = 0xFFFFFFFF;
	private static final int MODULE_BG = 0xFF333333;
	private static final int MODULE_ON_BG = 0xFF2E7D32;
	private static final int HOVER_BG = 0xFF454545;
	private static final int SETTING_BG = 0xFF242424;
	private static final int TEXT = 0xFFFFFFFF;
	private static final int SETTING_TEXT = 0xFFCCCCCC;

	private final ClientCore core;
	private final Path configFile;
	private final Set<Module> expanded = new HashSet<>();

	public ClickGuiScreen(ClientCore core, Path configFile) {
		super(Component.literal("WhiteClient"));
		this.core = core;
		this.configFile = configFile;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);

		for (Column column : buildColumns()) {
			Rect box = column.box();
			guiGraphics.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), COLUMN_BG);

			Rect header = column.header();
			guiGraphics.fill(header.x(), header.y(), header.x() + header.width(), header.y() + header.height(), HEADER_BG);
			guiGraphics.drawString(font, column.title(), header.x() + 4, header.y() + 3, HEADER_TEXT);

			for (Row row : column.rows()) {
				Rect rect = row.rect();
				boolean hovered = rect.contains(mouseX, mouseY);

				if (row.setting() == null) {
					int background = row.module().isEnabled() ? MODULE_ON_BG : MODULE_BG;
					if (hovered) {
						background = HOVER_BG;
					}
					guiGraphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), background);
					guiGraphics.drawString(font, row.module().getName(), rect.x() + 4, rect.y() + 3, TEXT);
				} else {
					if (hovered) {
						guiGraphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), HOVER_BG);
					} else {
						guiGraphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), SETTING_BG);
					}
					guiGraphics.drawString(font, describe(row.setting()), rect.x() + 4, rect.y() + 2, SETTING_TEXT);
				}
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();

		for (Column column : buildColumns()) {
			for (Row row : column.rows()) {
				if (!row.rect().contains(mouseX, mouseY)) {
					continue;
				}
				if (row.setting() == null) {
					handleModuleClick(row.module(), button);
				} else {
					handleSettingClick(row.setting(), button);
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private void handleModuleClick(Module module, int button) {
		if (button == 0) {
			module.toggle();
			saveConfig();
		} else if (button == 1) {
			if (!expanded.remove(module)) {
				expanded.add(module);
			}
		}
	}

	private void handleSettingClick(Setting setting, int button) {
		if (setting instanceof BoolSetting bool && button == 0) {
			bool.toggle();
			saveConfig();
		} else if (setting instanceof ModeSetting mode && button == 0) {
			mode.next();
			saveConfig();
		} else if (setting instanceof NumberSetting number && (button == 0 || button == 1)) {
			double delta = button == 0 ? number.getStep() : -number.getStep();
			number.setValue(number.getValue() + delta);
			saveConfig();
		}
	}

	private void saveConfig() {
		try {
			core.saveConfig(configFile);
		} catch (IOException exception) {
			Whiteclient.LOGGER.error("Failed to save config", exception);
		}
	}

	private static String describe(Setting setting) {
		if (setting instanceof BoolSetting bool) {
			return setting.getName() + ": " + (bool.getValue() ? "ON" : "OFF");
		}
		if (setting instanceof ModeSetting mode) {
			return setting.getName() + ": " + mode.getValue();
		}
		if (setting instanceof NumberSetting number) {
			return setting.getName() + ": " + CoordMath.format(number.getValue());
		}
		return setting.getName();
	}

	private List<Column> buildColumns() {
		List<Column> columns = new ArrayList<>();
		int x = 10;

		for (Category category : Category.values()) {
			List<Module> modules = core.getModules().getByCategory(category);
			if (modules.isEmpty()) {
				continue;
			}

			int y = TOP;
			Rect header = new Rect(x, y, COLUMN_WIDTH, HEADER_HEIGHT);
			y += HEADER_HEIGHT;

			List<Row> rows = new ArrayList<>();
			for (Module module : modules) {
				rows.add(new Row(new Rect(x, y, COLUMN_WIDTH, ROW_HEIGHT), module, null));
				y += ROW_HEIGHT;

				if (expanded.contains(module)) {
					for (Setting setting : module.getSettings()) {
						rows.add(new Row(new Rect(x + 8, y, COLUMN_WIDTH - 8, SETTING_HEIGHT), module, setting));
						y += SETTING_HEIGHT;
					}
				}
			}

			columns.add(new Column(category.name(), header, rows, new Rect(x, TOP, COLUMN_WIDTH, y - TOP)));
			x += COLUMN_WIDTH + COLUMN_GAP;
		}

		return columns;
	}

	private record Rect(int x, int y, int width, int height) {
		private boolean contains(double mouseX, double mouseY) {
			return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
		}
	}

	private record Row(Rect rect, Module module, Setting setting) {
	}

	private record Column(String title, Rect header, List<Row> rows, Rect box) {
	}
}
