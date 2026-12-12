package dev.whiteclient.config;

import dev.whiteclient.module.Module;
import dev.whiteclient.module.ModuleManager;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.ModeSetting;
import dev.whiteclient.setting.NumberSetting;
import dev.whiteclient.setting.Setting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

	public void save(Path file, ModuleManager manager) throws IOException {
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");

		List<Module> modules = manager.getModules();
		for (int i = 0; i < modules.size(); i++) {
			Module module = modules.get(i);
			sb.append("  ");
			writeString(sb, module.getName());
			sb.append(": {\n");
			sb.append("    \"enabled\": ").append(module.isEnabled()).append(",\n");
			sb.append("    \"keyCode\": ").append(module.getKeyCode()).append(",\n");
			sb.append("    \"settings\": {");

			List<Setting> settings = module.getSettings();
			if (!settings.isEmpty()) {
				sb.append('\n');
				for (int j = 0; j < settings.size(); j++) {
					Setting setting = settings.get(j);
					sb.append("      ");
					writeString(sb, setting.getName());
					sb.append(": ");
					writeSettingValue(sb, setting);
					if (j < settings.size() - 1) {
						sb.append(',');
					}
					sb.append('\n');
				}
				sb.append("    ");
			}

			sb.append("}\n");
			sb.append("  }");
			if (i < modules.size() - 1) {
				sb.append(',');
			}
			sb.append('\n');
		}

		sb.append("}\n");

		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
	}

	public void load(Path file, ModuleManager manager) throws IOException {
		if (!Files.exists(file)) {
			return;
		}

		String content = Files.readString(file, StandardCharsets.UTF_8);
		Object rootValue = new JsonParser(content).parse();
		if (!(rootValue instanceof Map<?, ?> root)) {
			return;
		}

		for (Module module : manager.getModules()) {
			Object moduleValue = root.get(module.getName());
			if (!(moduleValue instanceof Map<?, ?> moduleData)) {
				continue;
			}

			Object enabledValue = moduleData.get("enabled");
			if (enabledValue instanceof Boolean enabled) {
				module.setEnabled(enabled);
			}

			Object keyCodeValue = moduleData.get("keyCode");
			if (keyCodeValue instanceof Number keyCode) {
				module.setKeyCode(keyCode.intValue());
			}

			Object settingsValue = moduleData.get("settings");
			if (settingsValue instanceof Map<?, ?> settingsData) {
				for (Setting setting : module.getSettings()) {
					if (!settingsData.containsKey(setting.getName())) {
						continue;
					}
					Object value = settingsData.get(setting.getName());
					if (setting instanceof BoolSetting bool && value instanceof Boolean boolValue) {
						bool.setValue(boolValue);
					} else if (setting instanceof NumberSetting number && value instanceof Number numberValue) {
						number.setValue(numberValue.doubleValue());
					} else if (setting instanceof ModeSetting mode && value instanceof String modeValue) {
						mode.setValue(modeValue);
					}
				}
			}
		}
	}

	private static void writeSettingValue(StringBuilder sb, Setting setting) {
		if (setting instanceof BoolSetting bool) {
			sb.append(bool.getValue());
		} else if (setting instanceof NumberSetting number) {
			sb.append(formatNumber(number.getValue()));
		} else if (setting instanceof ModeSetting mode) {
			writeString(sb, mode.getValue());
		} else {
			sb.append("null");
		}
	}

	private static String formatNumber(double value) {
		if (!Double.isFinite(value)) {
			return "0.0";
		}
		return Double.toString(value);
	}

	private static void writeString(StringBuilder sb, String value) {
		sb.append('"');
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			switch (c) {
				case '"' -> sb.append("\\\"");
				case '\\' -> sb.append("\\\\");
				case '\b' -> sb.append("\\b");
				case '\f' -> sb.append("\\f");
				case '\n' -> sb.append("\\n");
				case '\r' -> sb.append("\\r");
				case '\t' -> sb.append("\\t");
				default -> {
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
				}
			}
		}
		sb.append('"');
	}

	private static final class JsonParser {
		private final String src;
		private int pos;

		private JsonParser(String src) {
			this.src = src;
		}

		private Object parse() throws IOException {
			skipWhitespace();
			Object value = parseValue();
			skipWhitespace();
			if (pos < src.length()) {
				throw error("Unexpected trailing content");
			}
			return value;
		}

		private Object parseValue() throws IOException {
			if (pos >= src.length()) {
				throw error("Unexpected end of input");
			}
			char c = src.charAt(pos);
			return switch (c) {
				case '{' -> parseObject();
				case '[' -> parseArray();
				case '"' -> parseString();
				case 't' -> parseLiteral("true", Boolean.TRUE);
				case 'f' -> parseLiteral("false", Boolean.FALSE);
				case 'n' -> parseLiteral("null", null);
				default -> {
					if (c == '-' || (c >= '0' && c <= '9')) {
						yield parseNumber();
					}
					throw error("Unexpected character '" + c + "'");
				}
			};
		}

		private Map<String, Object> parseObject() throws IOException {
			expect('{');
			Map<String, Object> result = new LinkedHashMap<>();
			skipWhitespace();
			if (peek() == '}') {
				pos++;
				return result;
			}
			while (true) {
				skipWhitespace();
				if (peek() != '"') {
					throw error("Expected object key");
				}
				String key = parseString();
				skipWhitespace();
				expect(':');
				skipWhitespace();
				result.put(key, parseValue());
				skipWhitespace();
				char c = next();
				if (c == '}') {
					return result;
				}
				if (c != ',') {
					throw error("Expected ',' or '}' but found '" + c + "'");
				}
			}
		}

		private List<Object> parseArray() throws IOException {
			expect('[');
			List<Object> result = new ArrayList<>();
			skipWhitespace();
			if (peek() == ']') {
				pos++;
				return result;
			}
			while (true) {
				skipWhitespace();
				result.add(parseValue());
				skipWhitespace();
				char c = next();
				if (c == ']') {
					return result;
				}
				if (c != ',') {
					throw error("Expected ',' or ']' but found '" + c + "'");
				}
			}
		}

		private String parseString() throws IOException {
			expect('"');
			StringBuilder sb = new StringBuilder();
			while (true) {
				if (pos >= src.length()) {
					throw error("Unterminated string");
				}
				char c = src.charAt(pos++);
				if (c == '"') {
					return sb.toString();
				}
				if (c == '\\') {
					if (pos >= src.length()) {
						throw error("Unterminated escape");
					}
					char escaped = src.charAt(pos++);
					switch (escaped) {
						case '"' -> sb.append('"');
						case '\\' -> sb.append('\\');
						case '/' -> sb.append('/');
						case 'b' -> sb.append('\b');
						case 'f' -> sb.append('\f');
						case 'n' -> sb.append('\n');
						case 'r' -> sb.append('\r');
						case 't' -> sb.append('\t');
						case 'u' -> {
							if (pos + 4 > src.length()) {
								throw error("Invalid unicode escape");
							}
							String hex = src.substring(pos, pos + 4);
							pos += 4;
							try {
								sb.append((char) Integer.parseInt(hex, 16));
							} catch (NumberFormatException e) {
								throw error("Invalid unicode escape '\\u" + hex + "'");
							}
						}
						default -> throw error("Invalid escape '\\" + escaped + "'");
					}
				} else {
					sb.append(c);
				}
			}
		}

		private Object parseNumber() throws IOException {
			int start = pos;
			if (peek() == '-') {
				pos++;
			}
			while (pos < src.length() && isNumberChar(src.charAt(pos))) {
				pos++;
			}
			String text = src.substring(start, pos);
			try {
				return Double.valueOf(text);
			} catch (NumberFormatException e) {
				throw error("Invalid number '" + text + "'");
			}
		}

		private Object parseLiteral(String literal, Object value) throws IOException {
			if (!src.startsWith(literal, pos)) {
				throw error("Expected '" + literal + "'");
			}
			pos += literal.length();
			return value;
		}

		private static boolean isNumberChar(char c) {
			return (c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-';
		}

		private char peek() throws IOException {
			if (pos >= src.length()) {
				throw error("Unexpected end of input");
			}
			return src.charAt(pos);
		}

		private char next() throws IOException {
			char c = peek();
			pos++;
			return c;
		}

		private void expect(char expected) throws IOException {
			char c = next();
			if (c != expected) {
				throw error("Expected '" + expected + "' but found '" + c + "'");
			}
		}

		private void skipWhitespace() {
			while (pos < src.length()) {
				char c = src.charAt(pos);
				if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
					pos++;
				} else {
					break;
				}
			}
		}

		private IOException error(String message) {
			return new IOException("JSON parse error at position " + pos + ": " + message);
		}
	}
}
