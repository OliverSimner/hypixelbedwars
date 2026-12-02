package com.olive.bedwarsmod;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class EntityBoxConfig {
	private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("bedwarsmod.properties");

	private BoxColor teammateColor = BoxColor.GREEN;
	private BoxColor enemyColor = BoxColor.RED;
	private boolean players = true;
	private MatchMode matchMode = MatchMode.AUTOMATIC;
	private boolean fpsCounterEnabled = true;
	private boolean keystrokesEnabled = true;
	private BoxColor fpsColor = BoxColor.WHITE;
	private BoxColor keystrokesColor = BoxColor.CYAN;
	private OverlayScale fpsScale = OverlayScale.NORMAL;
	private OverlayScale keystrokesScale = OverlayScale.NORMAL;
	private PanelOpacity fpsPanelOpacity = PanelOpacity.MEDIUM;
	private PanelOpacity keystrokesPanelOpacity = PanelOpacity.MEDIUM;
	private KeystrokesLayout keystrokesLayout = KeystrokesLayout.COMPACT;
	private boolean fpsBorder;
	private boolean keystrokesBorder;
	private int fpsX = 8;
	private int fpsY = 8;
	private int keystrokesX = 8;
	private int keystrokesY = 28;

	private EntityBoxConfig() { }

	public static EntityBoxConfig load() {
		EntityBoxConfig config = new EntityBoxConfig();
		if (!Files.exists(CONFIG_FILE)) {
			return config;
		}

		Properties properties = new Properties();
		try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
			properties.load(input);
		} catch (IOException exception) {
			throw new IllegalStateException("Could not read entity box settings from " + CONFIG_FILE, exception);
		}

		config.teammateColor = readColor(properties, "teammateColor", BoxColor.GREEN);
		config.enemyColor = readColor(properties, "enemyColor", BoxColor.RED);
		config.players = readBoolean(properties, "players", true);
		config.matchMode = readMatchMode(properties.getProperty("matchMode", MatchMode.AUTOMATIC.name()));
		config.fpsCounterEnabled = readBoolean(properties, "fpsCounterEnabled", true);
		config.keystrokesEnabled = readBoolean(properties, "keystrokesEnabled", true);
		config.fpsColor = readColor(properties, "fpsColor", BoxColor.WHITE);
		config.keystrokesColor = readColor(properties, "keystrokesColor", BoxColor.CYAN);
		config.fpsScale = readEnum(properties, "fpsScale", OverlayScale.class, OverlayScale.NORMAL);
		config.keystrokesScale = readEnum(properties, "keystrokesScale", OverlayScale.class, OverlayScale.NORMAL);
		config.fpsPanelOpacity = readEnum(properties, "fpsPanelOpacity", PanelOpacity.class, PanelOpacity.MEDIUM);
		config.keystrokesPanelOpacity = readEnum(properties, "keystrokesPanelOpacity", PanelOpacity.class, PanelOpacity.MEDIUM);
		config.keystrokesLayout = readEnum(properties, "keystrokesLayout", KeystrokesLayout.class, KeystrokesLayout.COMPACT);
		config.fpsBorder = readBoolean(properties, "fpsBorder", false);
		config.keystrokesBorder = readBoolean(properties, "keystrokesBorder", false);
		config.fpsX = readCoordinate(properties, "fpsX", 8);
		config.fpsY = readCoordinate(properties, "fpsY", 8);
		config.keystrokesX = readCoordinate(properties, "keystrokesX", 8);
		config.keystrokesY = readCoordinate(properties, "keystrokesY", 28);
		return config;
	}

	public BoxColor teammateColor() {
		return teammateColor;
	}

	public BoxColor enemyColor() {
		return enemyColor;
	}

	public boolean players() {
		return players;
	}

	public MatchMode matchMode() {
		return matchMode;
	}

	public boolean fpsCounterEnabled() {
		return fpsCounterEnabled;
	}

	public boolean keystrokesEnabled() {
		return keystrokesEnabled;
	}

	public BoxColor fpsColor() {
		return fpsColor;
	}

	public BoxColor keystrokesColor() {
		return keystrokesColor;
	}

	public OverlayScale fpsScale() {
		return fpsScale;
	}

	public OverlayScale keystrokesScale() {
		return keystrokesScale;
	}

	public PanelOpacity fpsPanelOpacity() {
		return fpsPanelOpacity;
	}

	public PanelOpacity keystrokesPanelOpacity() {
		return keystrokesPanelOpacity;
	}

	public KeystrokesLayout keystrokesLayout() {
		return keystrokesLayout;
	}

	public boolean fpsBorder() {
		return fpsBorder;
	}

	public boolean keystrokesBorder() {
		return keystrokesBorder;
	}

	public int fpsX() {
		return fpsX;
	}

	public int fpsY() {
		return fpsY;
	}

	public int keystrokesX() {
		return keystrokesX;
	}

	public int keystrokesY() {
		return keystrokesY;
	}

	public void cycleTeammateColor() {
		teammateColor = nextColor(teammateColor);
		save();
	}

	public void cycleEnemyColor() {
		enemyColor = nextColor(enemyColor);
		save();
	}

	public void togglePlayers() {
		players = !players;
		save();
	}

	public void cycleMatchMode() {
		MatchMode[] modes = MatchMode.values();
		matchMode = modes[(matchMode.ordinal() + 1) % modes.length];
		save();
	}

	public void toggleFpsCounter() {
		fpsCounterEnabled = !fpsCounterEnabled;
		save();
	}

	public void toggleKeystrokes() {
		keystrokesEnabled = !keystrokesEnabled;
		save();
	}

	public void cycleFpsColor() {
		fpsColor = nextColor(fpsColor);
		save();
	}

	public void cycleKeystrokesColor() {
		keystrokesColor = nextColor(keystrokesColor);
		save();
	}

	public void cycleFpsScale() {
		fpsScale = next(fpsScale);
		save();
	}

	public void cycleKeystrokesScale() {
		keystrokesScale = next(keystrokesScale);
		save();
	}

	public void cycleFpsPanelOpacity() {
		fpsPanelOpacity = next(fpsPanelOpacity);
		save();
	}

	public void cycleKeystrokesPanelOpacity() {
		keystrokesPanelOpacity = next(keystrokesPanelOpacity);
		save();
	}

	public void cycleKeystrokesLayout() {
		keystrokesLayout = next(keystrokesLayout);
		save();
	}

	public void toggleFpsBorder() {
		fpsBorder = !fpsBorder;
		save();
	}

	public void toggleKeystrokesBorder() {
		keystrokesBorder = !keystrokesBorder;
		save();
	}

	public void setFpsPosition(int x, int y) {
		fpsX = Math.max(0, x);
		fpsY = Math.max(0, y);
	}

	public void setKeystrokesPosition(int x, int y) {
		keystrokesX = Math.max(0, x);
		keystrokesY = Math.max(0, y);
	}

	public void saveHudPositions() {
		save();
	}

	private static BoxColor nextColor(BoxColor color) {
		BoxColor[] colors = BoxColor.values();
		return colors[(color.ordinal() + 1) % colors.length];
	}

	private static <T extends Enum<T>> T next(T value) {
		T[] values = value.getDeclaringClass().getEnumConstants();
		return values[(value.ordinal() + 1) % values.length];
	}

	private static BoxColor readColor(Properties properties, String key, BoxColor defaultValue) {
		String value = properties.getProperty(key, defaultValue.name());
		try {
			return BoxColor.valueOf(value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException("Invalid " + key + " setting in " + CONFIG_FILE + ": " + value, exception);
		}
	}

	private static boolean readBoolean(Properties properties, String key, boolean defaultValue) {
		String value = properties.getProperty(key, Boolean.toString(defaultValue));
		if ("true".equalsIgnoreCase(value)) {
			return true;
		}
		if ("false".equalsIgnoreCase(value)) {
			return false;
		}
		throw new IllegalStateException("Invalid " + key + " setting in " + CONFIG_FILE + ": " + value);
	}

	private static <T extends Enum<T>> T readEnum(Properties properties, String key, Class<T> type, T defaultValue) {
		String value = properties.getProperty(key, defaultValue.name());
		try {
			return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException("Invalid " + key + " setting in " + CONFIG_FILE + ": " + value, exception);
		}
	}

	private static int readCoordinate(Properties properties, String key, int defaultValue) {
		String value = properties.getProperty(key, Integer.toString(defaultValue));
		try {
			int coordinate = Integer.parseInt(value);
			if (coordinate < 0 || coordinate > 65535) {
				throw new NumberFormatException("outside supported range");
			}
			return coordinate;
		} catch (NumberFormatException exception) {
			throw new IllegalStateException("Invalid " + key + " setting in " + CONFIG_FILE + ": " + value, exception);
		}
	}

	private static MatchMode readMatchMode(String value) {
		try {
			return MatchMode.valueOf(value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException("Invalid matchMode setting in " + CONFIG_FILE + ": " + value, exception);
		}
	}

	private void save() {
		Properties properties = new Properties();
		properties.setProperty("teammateColor", teammateColor.name());
		properties.setProperty("enemyColor", enemyColor.name());
		properties.setProperty("players", Boolean.toString(players));
		properties.setProperty("matchMode", matchMode.name());
		properties.setProperty("fpsCounterEnabled", Boolean.toString(fpsCounterEnabled));
		properties.setProperty("keystrokesEnabled", Boolean.toString(keystrokesEnabled));
		properties.setProperty("fpsColor", fpsColor.name());
		properties.setProperty("keystrokesColor", keystrokesColor.name());
		properties.setProperty("fpsScale", fpsScale.name());
		properties.setProperty("keystrokesScale", keystrokesScale.name());
		properties.setProperty("fpsPanelOpacity", fpsPanelOpacity.name());
		properties.setProperty("keystrokesPanelOpacity", keystrokesPanelOpacity.name());
		properties.setProperty("keystrokesLayout", keystrokesLayout.name());
		properties.setProperty("fpsBorder", Boolean.toString(fpsBorder));
		properties.setProperty("keystrokesBorder", Boolean.toString(keystrokesBorder));
		properties.setProperty("fpsX", Integer.toString(fpsX));
		properties.setProperty("fpsY", Integer.toString(fpsY));
		properties.setProperty("keystrokesX", Integer.toString(keystrokesX));
		properties.setProperty("keystrokesY", Integer.toString(keystrokesY));

		try {
			Files.createDirectories(CONFIG_FILE.getParent());
			try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
				properties.store(output, "Bedwars Enhancements player box settings");
			}
		} catch (IOException exception) {
			throw new IllegalStateException("Could not save entity box settings to " + CONFIG_FILE, exception);
		}
	}

	public enum BoxColor {
		RED(0xFFFF5555),
		ORANGE(0xFFFFAA00),
		YELLOW(0xFFFFFF55),
		GREEN(0xFF55FF55),
		CYAN(0xFF55FFFF),
		BLUE(0xFF5555FF),
		PURPLE(0xFFFF55FF),
		WHITE(0xFFFFFFFF);

		private final int argb;

		BoxColor(int argb) {
			this.argb = argb;
		}

		public int argb() {
			return argb;
		}
	}

	public enum MatchMode {
		ON,
		OFF,
		AUTOMATIC
	}

	public enum OverlayScale {
		SMALL(0.75F, "Small (75%)"),
		NORMAL(1.0F, "Normal (100%)"),
		LARGE(1.25F, "Large (125%)");

		private final float factor;
		private final String label;

		OverlayScale(float factor, String label) {
			this.factor = factor;
			this.label = label;
		}

		public float factor() {
			return factor;
		}

		public String label() {
			return label;
		}
	}

	public enum PanelOpacity {
		OFF(0x00000000, "Off"),
		LIGHT(0x55000000, "Light"),
		MEDIUM(0xA0000000, "Medium"),
		HEAVY(0xE0000000, "Heavy");

		private final int argb;
		private final String label;

		PanelOpacity(int argb, String label) {
			this.argb = argb;
			this.label = label;
		}

		public int argb() {
			return argb;
		}

		public String label() {
			return label;
		}
	}

	public enum KeystrokesLayout {
		KEYCAPS("Keycaps"),
		COMPACT("Compact");

		private final String label;

		KeystrokesLayout(String label) {
			this.label = label;
		}

		public String label() {
			return label;
		}
	}
}
