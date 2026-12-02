package com.olive.bedwarsmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public class BedwarsModClient implements ClientModInitializer {
	private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(BedwarsMod.id("controls"));
	private static final KeyMapping OPEN_SETTINGS_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.bedwarsmod.open_settings",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_O,
			KEY_CATEGORY
	));
	private static final KeyMapping TOGGLE_NIGHT_VISION_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.bedwarsmod.toggle_night_vision",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_N,
			KEY_CATEGORY
	));
	private static final KeyMapping ZOOM_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.bedwarsmod.zoom",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_C,
			KEY_CATEGORY
	));
	private static final KeyMapping TOGGLE_OUTLINES_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.bedwarsmod.toggle_outlines",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_B,
			KEY_CATEGORY
	));
	private static volatile List<EntityBox> entityBoxes = List.of();
	private static volatile boolean matchActive;
	private static boolean nightVisionEnabled;
	private static LocalPlayer nightVisionPlayer;
	private static MobEffectInstance appliedNightVision;
	private static boolean zoomActive;
	private static int originalFov;
	private static EntityBoxConfig config;

	@Override
	public void onInitializeClient() {
		config = EntityBoxConfig.load();

		HudElementRegistry.addLast(BedwarsMod.id("hud_overlays"), (graphics, deltaTracker) -> {
			Minecraft client = Minecraft.getInstance();
			if (client.player == null || client.gui.screen() != null) {
				return;
			}
			HudOverlayRenderer.drawFps(graphics, client, config, false);
			HudOverlayRenderer.drawKeystrokes(graphics, client, config, false);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			matchActive = isBedwarsMatchActive(client);
			while (TOGGLE_NIGHT_VISION_KEY.consumeClick()) {
				toggleNightVision(client);
			}
			while (TOGGLE_OUTLINES_KEY.consumeClick()) {
				toggleOutlines();
			}
			updateNightVision(client);
			updateZoom(client);
			while (OPEN_SETTINGS_KEY.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new EntityBoxSettingsScreen(null, config));
				}
			}
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(BedwarsModClient::restoreZoom);

		LevelExtractionEvents.END_EXTRACTION.register(context -> {
			Entity cameraEntity = context.camera().entity();
			if (cameraEntity == null || !config.players() || !shouldShowBoxes()) {
				entityBoxes = List.of();
				return;
			}

			Frustum frustum = context.levelState().cameraRenderState.cullFrustum;
			float partialTick = context.deltaTracker().getGameTimeDeltaPartialTick(false);
			List<EntityBox> boxes = new ArrayList<>();
			Player localPlayer = Minecraft.getInstance().player;
			Integer localPlayerColor = localPlayer == null ? null : usernameColor(localPlayer);

			for (Entity entity : context.level().entitiesForRendering()) {
				if (!(entity instanceof Player target) || entity == cameraEntity || entity.isInvisible()) {
					continue;
				}

				Vec3 renderOffset = entity.getPosition(partialTick).subtract(entity.position());
				AABB box = entity.getBoundingBox().move(renderOffset);
				if (frustum == null || frustum.isVisible(box)) {
					boxes.add(new EntityBox(box, colorFor(target, localPlayerColor)));
				}
			}

			entityBoxes = List.copyOf(boxes);
		});

		LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
			List<EntityBox> boxes = entityBoxes;
			if (boxes.isEmpty()) {
				return;
			}

			try (Gizmos.TemporaryCollection ignored = context.levelRenderer().collectPerFrameRenderThreadGizmos()) {
				for (EntityBox box : boxes) {
					Gizmos.cuboid(box.bounds(), GizmoStyle.stroke(box.color(), 1.5F));
				}
			}
		});
	}

	static boolean nightVisionEnabled() {
		return nightVisionEnabled;
	}

	static String nightVisionKeyName() {
		return TOGGLE_NIGHT_VISION_KEY.getTranslatedKeyMessage().getString();
	}

	static boolean outlinesEnabled() {
		return config.players();
	}

	static String zoomKeyName() {
		return ZOOM_KEY.getTranslatedKeyMessage().getString();
	}

	static String outlinesKeyName() {
		return TOGGLE_OUTLINES_KEY.getTranslatedKeyMessage().getString();
	}

	static void toggleOutlines() {
		config.togglePlayers();
	}

	static void toggleNightVision(Minecraft client) {
		nightVisionEnabled = !nightVisionEnabled;
		if (nightVisionEnabled) {
			updateNightVision(client);
		} else {
			removeAppliedNightVision();
		}
	}

	private static void updateNightVision(Minecraft client) {
		if (!nightVisionEnabled) {
			return;
		}

		LocalPlayer player = client.player;
		if (player != nightVisionPlayer) {
			removeAppliedNightVision();
			nightVisionPlayer = player;
		}
		if (player == null) {
			return;
		}

		MobEffectInstance currentEffect = player.getEffect(MobEffects.NIGHT_VISION);
		if (currentEffect != null) {
			if (currentEffect != appliedNightVision) {
				appliedNightVision = null;
			}
			return;
		}

		MobEffectInstance effect = new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, true, false, false);
		if (player.addEffect(effect)) {
			appliedNightVision = player.getEffect(MobEffects.NIGHT_VISION);
		}
	}

	private static void removeAppliedNightVision() {
		if (nightVisionPlayer != null && appliedNightVision != null
				&& nightVisionPlayer.getEffect(MobEffects.NIGHT_VISION) == appliedNightVision) {
			nightVisionPlayer.removeEffect(MobEffects.NIGHT_VISION);
		}
		nightVisionPlayer = null;
		appliedNightVision = null;
	}

	private static void updateZoom(Minecraft client) {
		boolean shouldZoom = ZOOM_KEY.isDown() && client.player != null && client.gui.screen() == null;
		if (shouldZoom && !zoomActive) {
			originalFov = client.options.fov().get();
			int zoomFov = Math.max(30, Math.round(originalFov / 3.0F));
			client.options.fov().set(zoomFov);
			zoomActive = true;
		} else if (!shouldZoom && zoomActive) {
			restoreZoom(client);
		}
	}

	private static void restoreZoom(Minecraft client) {
		if (zoomActive) {
			client.options.fov().set(originalFov);
			zoomActive = false;
		}
	}

	private static int colorFor(Player target, Integer localPlayerColor) {
		if (localPlayerColor != null) {
			Integer targetColor = usernameColor(target);
			if (targetColor != null) {
				return localPlayerColor.equals(targetColor)
						? config.teammateColor().argb()
						: config.enemyColor().argb();
			}
		}

		return config.enemyColor().argb();
	}

	private static boolean shouldShowBoxes() {
		return switch (config.matchMode()) {
			case ON -> true;
			case OFF -> false;
			case AUTOMATIC -> matchActive;
		};
	}

	private static boolean isBedwarsMatchActive(Minecraft client) {
		if (client.level == null || client.player == null) {
			return false;
		}
		if (!client.isMultiplayerServer()) {
			return true;
		}

		Scoreboard scoreboard = client.level.getScoreboard();
		String text = visibleBedwarsScoreboardText(scoreboard);
		if (text.isEmpty()) {
			return false;
		}
		if (containsAny(text, "waiting", "starting", "pregame", "lobby")) {
			return false;
		}

		ServerData server = client.getCurrentServer();
		boolean hypixel = server != null && isHypixelServer(server.ip);
		if (hypixel) {
			return containsAny(text, "diamond ii", "diamond iii", "emerald ii", "emerald iii");
		}

		return containsAny(text, "diamond ii", "diamond iii", "emerald ii", "emerald iii",
				"time left", "final kill", "final kills", "bed destroyed", "bed broken", "beds broken")
				|| client.player.getTeam() != null;
	}

	private static String visibleBedwarsScoreboardText(Scoreboard scoreboard) {
		StringBuilder text = new StringBuilder();
		for (DisplaySlot slot : DisplaySlot.values()) {
			Objective objective = scoreboard.getDisplayObjective(slot);
			if (objective == null) {
				continue;
			}

			Component displayName = objective.getFormattedDisplayName();
			String title = normalize(displayName.getString());
			if (!title.contains("bedwars")) {
				continue;
			}

			text.append(' ').append(title);
			for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
				text.append(' ').append(normalize(entry.owner()));
				text.append(' ').append(normalize(entry.ownerName().getString()));
				if (entry.display() != null) {
					text.append(' ').append(normalize(entry.display().getString()));
				}

				PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
				if (team != null) {
					text.append(' ').append(normalize(team.getPlayerPrefix().getString()));
					text.append(' ').append(normalize(team.getFormattedName(entry.ownerName()).getString()));
					text.append(' ').append(normalize(team.getPlayerSuffix().getString()));
				}
			}
		}
		return text.toString();
	}

	private static boolean isHypixelServer(String address) {
		String host = address.toLowerCase(Locale.ROOT).trim();
		int portSeparator = host.lastIndexOf(':');
		if (portSeparator >= 0 && host.indexOf(':') == portSeparator) {
			host = host.substring(0, portSeparator);
		}
		return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
	}

	private static String normalize(String text) {
		return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	private static boolean containsAny(String text, String... markers) {
		for (String marker : markers) {
			if (text.contains(normalize(marker))) {
				return true;
			}
		}
		return false;
	}

	private static Integer usernameColor(Player player) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		PlayerInfo playerInfo = connection == null ? null : connection.getPlayerInfo(player.getUUID());
		Integer color = componentColor(playerInfo == null ? null : playerInfo.getTabListDisplayName());
		if (color != null) {
			return color;
		}

		color = componentColor(player.getDisplayName());
		if (color != null) {
			return color;
		}

		return player.getTeam() != null && player.getTeam().getColor().isPresent()
				? player.getTeamColor()
				: null;
	}

	private static Integer componentColor(Component component) {
		if (component == null) {
			return null;
		}

		TextColor color = component.getStyle().getColor();
		return color == null ? null : color.getValue();
	}

	private record EntityBox(AABB bounds, int color) { }
}
