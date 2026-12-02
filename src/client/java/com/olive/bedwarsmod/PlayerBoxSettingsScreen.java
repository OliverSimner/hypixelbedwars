package com.olive.bedwarsmod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PlayerBoxSettingsScreen extends Screen {
	private final Screen parent;
	private final EntityBoxConfig config;
	private Button teammateColorButton;
	private Button enemyColorButton;
	private Button playersButton;
	private Button matchModeButton;

	public PlayerBoxSettingsScreen(Screen parent, EntityBoxConfig config) {
		super(Component.literal("Player Box Settings"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(240, width - 32);
		int x = (width - buttonWidth) / 2;
		int y = height / 2 - 60;

		teammateColorButton = addRenderableWidget(Button.builder(colorLabel("Teammate", config.teammateColor()), button -> {
			config.cycleTeammateColor();
			refreshLabels();
		}).bounds(x, y, buttonWidth, 20).build());

		enemyColorButton = addRenderableWidget(Button.builder(colorLabel("Enemy", config.enemyColor()), button -> {
			config.cycleEnemyColor();
			refreshLabels();
		}).bounds(x, y + 24, buttonWidth, 20).build());

		playersButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			config.togglePlayers();
			refreshLabels();
		}).bounds(x, y + 48, buttonWidth, 20).build());

		matchModeButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			config.cycleMatchMode();
			refreshLabels();
		}).bounds(x, y + 72, buttonWidth, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
				.bounds(x, y + 108, buttonWidth, 20)
				.build());

		refreshLabels();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	private void refreshLabels() {
		teammateColorButton.setMessage(colorLabel("Teammate", config.teammateColor()));
		enemyColorButton.setMessage(colorLabel("Enemy", config.enemyColor()));
		playersButton.setMessage(toggleLabel("All Player Boxes", config.players()));
		matchModeButton.setMessage(Component.literal("Match Mode: " + switch (config.matchMode()) {
			case ON -> "On";
			case OFF -> "Off";
			case AUTOMATIC -> "Automatic";
		}));
	}

	@Override
	public void tick() {
		refreshLabels();
	}

	private static Component colorLabel(String label, EntityBoxConfig.BoxColor color) {
		return Component.literal(label + " Color: " + color.name());
	}

	private static Component toggleLabel(String name, boolean enabled) {
		return Component.literal(name + ": " + (enabled ? "On" : "Off"));
	}
}
