package com.olive.bedwarsmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

public final class HudOverlayRenderer {
	private static final int KEY_WIDTH = 20;
	private static final int KEY_HEIGHT = 18;
	private static final int KEY_GAP = 3;
	private static final int KEY_STEP = KEY_WIDTH + 4;
	private static final int KEY_PADDING = 5;
	private static final int KEYCAPS_BODY_WIDTH = KEY_STEP * 2 + KEY_WIDTH;
	private static final int KEYCAPS_BODY_HEIGHT = KEY_STEP * 4 + KEY_HEIGHT;
	private static final int COMPACT_BODY_WIDTH = 146;
	private static final int COMPACT_BODY_HEIGHT = 62;

	private HudOverlayRenderer() { }

	public static Bounds fpsBounds(Minecraft client, EntityBoxConfig config, int guiWidth, int guiHeight) {
		float scale = config.fpsScale().factor();
		int width = scaled(client.font.width("FPS: " + client.getFps()) + 12, scale);
		int height = scaled(client.font.lineHeight + 10, scale);
		return new Bounds(clamp(config.fpsX(), guiWidth - width), clamp(config.fpsY(), guiHeight - height), width, height);
	}

	public static Bounds keystrokesBounds(EntityBoxConfig config, int guiWidth, int guiHeight) {
		float scale = config.keystrokesScale().factor();
		int bodyWidth = config.keystrokesLayout() == EntityBoxConfig.KeystrokesLayout.KEYCAPS
				? KEYCAPS_BODY_WIDTH
				: COMPACT_BODY_WIDTH;
		int bodyHeight = config.keystrokesLayout() == EntityBoxConfig.KeystrokesLayout.KEYCAPS
				? KEYCAPS_BODY_HEIGHT
				: COMPACT_BODY_HEIGHT;
		int width = scaled(bodyWidth + KEY_PADDING * 2, scale);
		int height = scaled(bodyHeight + KEY_PADDING * 2, scale);
		return new Bounds(
				clamp(config.keystrokesX(), guiWidth - width),
				clamp(config.keystrokesY(), guiHeight - height),
				width,
				height
		);
	}

	public static void drawFps(GuiGraphicsExtractor graphics, Minecraft client, EntityBoxConfig config, boolean force) {
		if (!force && !config.fpsCounterEnabled()) {
			return;
		}

		Bounds bounds = fpsBounds(client, config, graphics.guiWidth(), graphics.guiHeight());
		float scale = config.fpsScale().factor();
		int baseWidth = client.font.width("FPS: " + client.getFps()) + 12;
		int baseHeight = client.font.lineHeight + 10;
		graphics.pose().pushMatrix();
		graphics.pose().translate(bounds.x(), bounds.y());
		graphics.pose().scale(scale, scale);
		if (config.fpsPanelOpacity().argb() != 0) {
			graphics.fill(0, 0, baseWidth, baseHeight, config.fpsPanelOpacity().argb());
		}
		if (config.fpsBorder()) {
			graphics.outline(0, 0, baseWidth, baseHeight, config.fpsColor().argb());
		}
		graphics.text(client.font, "FPS: " + client.getFps(), 7, 5, config.fpsColor().argb(), true);
		graphics.pose().popMatrix();
	}

	public static void drawKeystrokes(
			GuiGraphicsExtractor graphics,
			Minecraft client,
			EntityBoxConfig config,
			boolean force
	) {
		if (!force && !config.keystrokesEnabled()) {
			return;
		}

		Bounds bounds = keystrokesBounds(config, graphics.guiWidth(), graphics.guiHeight());
		float scale = config.keystrokesScale().factor();
		int bodyWidth = config.keystrokesLayout() == EntityBoxConfig.KeystrokesLayout.KEYCAPS
				? KEYCAPS_BODY_WIDTH
				: COMPACT_BODY_WIDTH;
		int bodyHeight = config.keystrokesLayout() == EntityBoxConfig.KeystrokesLayout.KEYCAPS
				? KEYCAPS_BODY_HEIGHT
				: COMPACT_BODY_HEIGHT;
		graphics.pose().pushMatrix();
		graphics.pose().translate(bounds.x(), bounds.y());
		graphics.pose().scale(scale, scale);
		drawKeystrokesPanel(graphics, client, config, bodyWidth, bodyHeight);
		if (config.keystrokesLayout() == EntityBoxConfig.KeystrokesLayout.KEYCAPS) {
			drawKeycaps(graphics, client, config);
		} else {
			drawCompact(graphics, client, config);
		}
		graphics.pose().popMatrix();
	}

	private static void drawKeystrokesPanel(
			GuiGraphicsExtractor graphics,
			Minecraft client,
			EntityBoxConfig config,
			int bodyWidth,
			int bodyHeight
	) {
		int width = bodyWidth + KEY_PADDING * 2;
		int height = bodyHeight + KEY_PADDING * 2;
		if (config.keystrokesPanelOpacity().argb() != 0) {
			graphics.fill(0, 0, width, height, config.keystrokesPanelOpacity().argb());
		}
		if (config.keystrokesBorder()) {
			graphics.outline(0, 0, width, height, config.keystrokesColor().argb());
		}
	}

	private static void drawKeycaps(
			GuiGraphicsExtractor graphics,
			Minecraft client,
			EntityBoxConfig config
	) {
		int x = KEY_PADDING;
		int y = KEY_PADDING;
		drawKey(graphics, client.font, config, "W", x + KEY_STEP, y, KEY_WIDTH, client.options.keyUp.isDown());
		drawKey(graphics, client.font, config, "A", x, y + KEY_STEP, KEY_WIDTH, client.options.keyLeft.isDown());
		drawKey(graphics, client.font, config, "S", x + KEY_STEP, y + KEY_STEP, KEY_WIDTH, client.options.keyDown.isDown());
		drawKey(graphics, client.font, config, "D", x + KEY_STEP * 2, y + KEY_STEP, KEY_WIDTH, client.options.keyRight.isDown());
		drawKey(graphics, client.font, config, "SPACE", x, y + KEY_STEP * 2, KEYCAPS_BODY_WIDTH, client.options.keyJump.isDown());
		drawKey(graphics, client.font, config, "SNEAK", x, y + KEY_STEP * 3, 32, client.options.keyShift.isDown());
		drawKey(graphics, client.font, config, "SPRINT", x + 36, y + KEY_STEP * 3, 32, client.options.keySprint.isDown());
		drawKey(graphics, client.font, config, "LMB", x, y + KEY_STEP * 4, 32, client.options.keyAttack.isDown());
		drawKey(graphics, client.font, config, "RMB", x + 36, y + KEY_STEP * 4, 32, client.options.keyUse.isDown());
	}

	private static void drawCompact(GuiGraphicsExtractor graphics, Minecraft client, EntityBoxConfig config) {
		int x = KEY_PADDING;
		int y = KEY_PADDING;
		int compactStep = KEY_WIDTH + KEY_GAP;
		int rowStep = KEY_HEIGHT + 4;
		drawKey(graphics, client.font, config, "W", x, y, KEY_WIDTH, client.options.keyUp.isDown());
		drawKey(graphics, client.font, config, "A", x + compactStep, y, KEY_WIDTH, client.options.keyLeft.isDown());
		drawKey(graphics, client.font, config, "S", x + compactStep * 2, y, KEY_WIDTH, client.options.keyDown.isDown());
		drawKey(graphics, client.font, config, "D", x + compactStep * 3, y, KEY_WIDTH, client.options.keyRight.isDown());
		drawKey(graphics, client.font, config, "SPACE", x, y + rowStep, 48, client.options.keyJump.isDown());
		drawKey(graphics, client.font, config, "SNEAK", x + 51, y + rowStep, 44, client.options.keyShift.isDown());
		drawKey(graphics, client.font, config, "SPRINT", x + 98, y + rowStep, 48, client.options.keySprint.isDown());
		drawKey(graphics, client.font, config, "LMB", x, y + rowStep * 2, 36, client.options.keyAttack.isDown());
		drawKey(graphics, client.font, config, "RMB", x + 39, y + rowStep * 2, 36, client.options.keyUse.isDown());
	}

	private static void drawKey(
			GuiGraphicsExtractor graphics,
			Font font,
			EntityBoxConfig config,
			String label,
			int x,
			int y,
			int width,
			boolean pressed
	) {
		int height = KEY_HEIGHT;
		int fillColor = pressed ? config.keystrokesColor().argb() : config.keystrokesPanelOpacity().argb();
		if ((fillColor >>> 24) != 0) {
			graphics.fill(x, y, x + width, y + height, fillColor);
		}
		if (config.keystrokesBorder()) {
			graphics.outline(x, y, width, height, pressed ? config.keystrokesColor().argb() : 0xFF777777);
		}
		int textColor = pressed ? 0xFFFFFFFF : 0xFFE0E0E0;
		graphics.centeredText(font, label, x + width / 2, y + (height - font.lineHeight) / 2, textColor);
	}

	private static int clamp(int value, int maximum) {
		return Math.max(0, Math.min(value, maximum));
	}

	private static int scaled(int value, float scale) {
		return (int) Math.ceil(value * scale);
	}

	public record Bounds(int x, int y, int width, int height) {
		public boolean contains(double mouseX, double mouseY) {
			return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
		}
	}
}
