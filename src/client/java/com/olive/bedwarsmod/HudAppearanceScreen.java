package com.olive.bedwarsmod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HudAppearanceScreen extends Screen {
	private final Screen parent;
	private final EntityBoxConfig config;
	private final boolean keystrokes;
	private Button colorButton;
	private Button sizeButton;
	private Button layoutButton;
	private Button backgroundButton;
	private Button borderButton;

	public HudAppearanceScreen(Screen parent, EntityBoxConfig config, boolean keystrokes) {
		super(Component.literal(keystrokes ? "Keystrokes Appearance" : "FPS Appearance"));
		this.parent = parent;
		this.config = config;
		this.keystrokes = keystrokes;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(240, width - 32);
		int x = (width - buttonWidth) / 2;
		int controlCount = keystrokes ? 5 : 4;
		int y = height / 2 - (controlCount + 1) * 12;
		int row = 0;

		colorButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			if (keystrokes) {
				config.cycleKeystrokesColor();
			} else {
				config.cycleFpsColor();
			}
			refreshLabels();
		}).bounds(x, y + row++ * 24, buttonWidth, 20).build());

		sizeButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			if (keystrokes) {
				config.cycleKeystrokesScale();
			} else {
				config.cycleFpsScale();
			}
			refreshLabels();
		}).bounds(x, y + row++ * 24, buttonWidth, 20).build());

		if (keystrokes) {
			layoutButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
				config.cycleKeystrokesLayout();
				refreshLabels();
			}).bounds(x, y + row++ * 24, buttonWidth, 20).build());
		}

		backgroundButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			if (keystrokes) {
				config.cycleKeystrokesPanelOpacity();
			} else {
				config.cycleFpsPanelOpacity();
			}
			refreshLabels();
		}).bounds(x, y + row++ * 24, buttonWidth, 20).build());

		borderButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			if (keystrokes) {
				config.toggleKeystrokesBorder();
			} else {
				config.toggleFpsBorder();
			}
			refreshLabels();
		}).bounds(x, y + row++ * 24, buttonWidth, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(x, y + row * 24, buttonWidth, 20)
				.build());

		refreshLabels();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	private void refreshLabels() {
		colorButton.setMessage(Component.literal("Color: " + selectedColor().name()));
		sizeButton.setMessage(Component.literal("Size: " + selectedScale().label()));
		if (layoutButton != null) {
			layoutButton.setMessage(Component.literal("Layout: " + config.keystrokesLayout().label()));
		}
		backgroundButton.setMessage(Component.literal("Background: " + selectedOpacity().label()));
		borderButton.setMessage(Component.literal("Border: " + (selectedBorder() ? "On" : "Off")));
	}

	private EntityBoxConfig.BoxColor selectedColor() {
		return keystrokes ? config.keystrokesColor() : config.fpsColor();
	}

	private EntityBoxConfig.OverlayScale selectedScale() {
		return keystrokes ? config.keystrokesScale() : config.fpsScale();
	}

	private EntityBoxConfig.PanelOpacity selectedOpacity() {
		return keystrokes ? config.keystrokesPanelOpacity() : config.fpsPanelOpacity();
	}

	private boolean selectedBorder() {
		return keystrokes ? config.keystrokesBorder() : config.fpsBorder();
	}
}
