package com.olive.bedwarsmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudLayoutScreen extends Screen {
	private final Screen parent;
	private final EntityBoxConfig config;
	private DragTarget dragTarget;
	private int dragOffsetX;
	private int dragOffsetY;

	public HudLayoutScreen(Screen parent, EntityBoxConfig config) {
		super(Component.literal("Edit HUD Positions"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int buttonWidth = 100;
		int x = (width - buttonWidth * 2 - 8) / 2;
		addRenderableWidget(Button.builder(Component.literal("Reset Positions"), button -> resetPositions())
				.bounds(x, height - 32, buttonWidth, 20)
				.build());
		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(x + buttonWidth + 8, height - 32, buttonWidth, 20)
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		Minecraft client = Minecraft.getInstance();
		HudOverlayRenderer.drawFps(graphics, client, config, true);
		HudOverlayRenderer.drawKeystrokes(graphics, client, config, true);
		graphics.centeredText(font, "Drag an overlay to move it. Positions are saved automatically.", width / 2, 12, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() == 0) {
			Minecraft client = Minecraft.getInstance();
			HudOverlayRenderer.Bounds fps = HudOverlayRenderer.fpsBounds(client, config, width, height);
			HudOverlayRenderer.Bounds keys = HudOverlayRenderer.keystrokesBounds(config, width, height);
			if (keys.contains(event.x(), event.y())) {
				beginDrag(DragTarget.KEYSTROKES, keys, event);
				return true;
			}
			if (fps.contains(event.x(), event.y())) {
				beginDrag(DragTarget.FPS, fps, event);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (dragTarget == null) {
			return super.mouseDragged(event, deltaX, deltaY);
		}

		Minecraft client = Minecraft.getInstance();
		int x = (int) Math.round(event.x()) - dragOffsetX;
		int y = (int) Math.round(event.y()) - dragOffsetY;
		if (dragTarget == DragTarget.FPS) {
			HudOverlayRenderer.Bounds bounds = HudOverlayRenderer.fpsBounds(client, config, width, height);
			config.setFpsPosition(clamp(x, width - bounds.width()), clamp(y, height - bounds.height()));
		} else {
			HudOverlayRenderer.Bounds bounds = HudOverlayRenderer.keystrokesBounds(config, width, height);
			config.setKeystrokesPosition(clamp(x, width - bounds.width()), clamp(y, height - bounds.height()));
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (dragTarget != null) {
			dragTarget = null;
			config.saveHudPositions();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		config.saveHudPositions();
		minecraft.gui.setScreen(parent);
	}

	private void beginDrag(DragTarget target, HudOverlayRenderer.Bounds bounds, MouseButtonEvent event) {
		dragTarget = target;
		dragOffsetX = (int) Math.round(event.x()) - bounds.x();
		dragOffsetY = (int) Math.round(event.y()) - bounds.y();
	}

	private void resetPositions() {
		config.setFpsPosition(8, 8);
		config.setKeystrokesPosition(8, 28);
		config.saveHudPositions();
	}

	private static int clamp(int value, int maximum) {
		return Math.max(0, Math.min(value, maximum));
	}

	private enum DragTarget {
		FPS,
		KEYSTROKES
	}
}
