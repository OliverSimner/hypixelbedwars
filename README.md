# Bedwars Enhancements

A Fabric mod for Minecraft 26.2.

It draws depth-tested boxes around other visible players; boxes are hidden by walls, and invisible players and your own camera entity are skipped. In the **O** settings menu, use **All Player Boxes** as a master switch, then cycle **Match Mode** between **On**, **Off**, and **Automatic**. Automatic mode enables boxes in single-player and when a multiplayer Bedwars match is detected.

Press **O** to open the Bedwars Enhancements menu, with separate **Player Boxes** and **HUD Overlays** sections. Player-box settings include separate teammate and enemy colors. Team classification compares server-provided player-name colors; when a player's team color cannot be detected, the enemy color is used. All mod hotkeys can be rebound in **Options > Controls > Key Binds**. Settings are saved in `config\bedwarsmod.properties`.

Hold **C** to zoom, press **B** to toggle player outlines, and press **N** to toggle client-side Night Vision. The menu's **Controls / Rebind Keys** button opens Minecraft's keybind screen. Night Vision only changes your local player's visual effect and does not send an effect to the server.

Open **O > HUD Overlays** to toggle the FPS counter and keystrokes overlay independently. In each **Customize ... Appearance** screen, choose its color, size (75%, 100%, or 125%), panel opacity, and border. Keystrokes also has Keycaps and Compact layouts. Choose **Edit HUD Positions** to drag either overlay anywhere on the screen; positions are saved automatically. The keystrokes display follows Minecraft's configured movement, jump, sneak, sprint, attack, and use bindings.

Automatic Hypixel Bed Wars detection reads the Bed Wars scoreboard title and its rendered team-formatted lines (including Diamond/Emerald event timers), excluding waiting, starting, and lobby states. Other Bedwars servers use the scoreboard title plus common active-match indicators or the local player's scoreboard team assignment; server-specific scoreboard formats may require further tuning.

## Requirements

- JDK 25

## Build and run

On Windows, run these commands from the project directory:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

The development `runClient` configuration includes DevAuth, enables it for that launch, and selects the `main` account alias from `%USERPROFILE%\.devauth\config.toml`. On the first launch, follow DevAuth's Microsoft OAuth prompt in your browser; tokens are stored locally under `%USERPROFILE%\.devauth` and are not included in the mod or source. DevAuth currently lists support through Minecraft 1.21.11, so compatibility with Minecraft 26.2 is not guaranteed.

The built mod jar is written to `build\libs\bedwars-enhancements-1.0.2.jar`.

The mod initializer is `com.olive.bedwarsmod.BedwarsMod`.

## Install in another Minecraft instance

1. Build the mod with `.\gradlew.bat build`.
2. Make sure the instance uses Fabric Loader for Minecraft 26.2 and has Fabric API `0.161.0+26.2` installed.
3. Copy `build\libs\bedwars-enhancements-1.0.2.jar` into that instance's `mods` folder. For the default launcher this is `%APPDATA%\.minecraft\mods`; other launchers have a separate `mods` folder per instance.
4. Launch the Fabric 26.2 profile.
