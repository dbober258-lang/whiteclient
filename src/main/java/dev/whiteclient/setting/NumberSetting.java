package dev.whiteclient.setting;

public class NumberSetting extends Setting {
	private final double min;
	private final double max;
	private final double step;
	private double value;

	public NumberSetting(String name, double defaultValue, double min, double max, double step) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		this.value = clamp(defaultValue);
	}

	public double getValue() {
		return value;
	}

	public void setValue(double value) {
		this.value = clamp(value);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	private double clamp(double v) {
		return Math.max(min, Math.min(max, v));
	}
}
