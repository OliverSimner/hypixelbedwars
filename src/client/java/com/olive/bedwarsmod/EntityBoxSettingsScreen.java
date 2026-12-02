package com.olive.bedwarsmod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public final class EntityBoxSettingsScreen extends Screen {
	private final Screen parent;
	private final EntityBoxConfig config;
	private Button nightVisionButton;
	private Button outlinesButton;

	public EntityBoxSettingsScreen(Screen parent, EntityBoxConfig config) {
		super(Component.literal("Bedwars Enhancements"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(144, (width - 48) / 2);
		int totalWidth = buttonWidth * 2 + 8;
		int x = (width - totalWidth) / 2;
		int y = height / 2 - 56;

		addRenderableWidget(Button.builder(Component.literal("Player Boxes"), button ->
				minecraft.gui.setScreen(new PlayerBoxSettingsScreen(this, config)))
				.bounds(x, y, buttonWidth, 20)
				.build());

		addRenderableWidget(Button.builder(Component.literal("HUD Overlays"), button ->
				minecraft.gui.setScreen(new HudSettingsScreen(this, config)))
				.bounds(x + buttonWidth + 8, y, buttonWidth, 20)
				.build());

		nightVisionButton = addRenderableWidget(Button.builder(nightVisionLabel(), button -> {
			BedwarsModClient.toggleNightVision(minecraft);
			nightVisionButton.setMessage(nightVisionLabel());
		}).bounds(x, y + 28, buttonWidth, 20).build());

		outlinesButton = addRenderableWidget(Button.builder(outlinesLabel(), button -> {
			BedwarsModClient.toggleOutlines();
			outlinesButton.setMessage(outlinesLabel());
		}).bounds(x + buttonWidth + 8, y + 28, buttonWidth, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Controls / Rebind Keys"), button ->
				minecraft.gui.setScreen(new KeyBindsScreen(this, minecraft.options)))
				.bounds(x, y + 56, totalWidth, 20)
				.build());

		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(x, y + 84, totalWidth, 20)
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.centeredText(font, "Zoom: hold " + BedwarsModClient.zoomKeyName() + " (rebind in Controls)",
				width / 2, height / 2 + 56, 0xFFAAAAAA);
	}

	@Override
	public void tick() {
		nightVisionButton.setMessage(nightVisionLabel());
		outlinesButton.setMessage(outlinesLabel());
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	private static Component nightVisionLabel() {
		return Component.literal("Night Vision: " + (BedwarsModClient.nightVisionEnabled() ? "On" : "Off")
				+ " (" + BedwarsModClient.nightVisionKeyName() + ")");
	}

	private static Component outlinesLabel() {
		return Component.literal("Outlines: " + (BedwarsModClient.outlinesEnabled() ? "On" : "Off")
				+ " (" + BedwarsModClient.outlinesKeyName() + ")");
	}
}
