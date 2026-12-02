package com.olive.bedwarsmod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HudSettingsScreen extends Screen {
	private final Screen parent;
	private final EntityBoxConfig config;
	private Button fpsCounterButton;
	private Button keystrokesButton;

	public HudSettingsScreen(Screen parent, EntityBoxConfig config) {
		super(Component.literal("HUD Settings"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(240, width - 32);
		int x = (width - buttonWidth) / 2;
		int y = height / 2 - 60;

		fpsCounterButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			config.toggleFpsCounter();
			refreshLabels();
		}).bounds(x, y, buttonWidth, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Customize FPS Appearance"), button ->
				minecraft.gui.setScreen(new HudAppearanceScreen(this, config, false)))
				.bounds(x, y + 24, buttonWidth, 20)
				.build());

		keystrokesButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			config.toggleKeystrokes();
			refreshLabels();
		}).bounds(x, y + 48, buttonWidth, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Customize Keystrokes Appearance"), button ->
				minecraft.gui.setScreen(new HudAppearanceScreen(this, config, true)))
				.bounds(x, y + 72, buttonWidth, 20)
				.build());

		addRenderableWidget(Button.builder(Component.literal("Edit HUD Positions"), button ->
				minecraft.gui.setScreen(new HudLayoutScreen(this, config)))
				.bounds(x, y + 96, buttonWidth, 20)
				.build());

		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(x, y + 120, buttonWidth, 20)
				.build());

		refreshLabels();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	private void refreshLabels() {
		fpsCounterButton.setMessage(toggleLabel("FPS Counter", config.fpsCounterEnabled()));
		keystrokesButton.setMessage(toggleLabel("Keystrokes", config.keystrokesEnabled()));
	}

	private static Component toggleLabel(String name, boolean enabled) {
		return Component.literal(name + ": " + (enabled ? "On" : "Off"));
	}

}
