package dev.whiteclient.util;

import java.util.Locale;

public final class CoordMath {

	private CoordMath() {
	}

	public static double[] overworldToNether(double x, double z) {
		return new double[] {x / 8.0, z / 8.0};
	}

	public static double[] netherToOverworld(double x, double z) {
		return new double[] {x * 8.0, z * 8.0};
	}

	public static String format(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}
}
