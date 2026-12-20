# Nexzor

Nexzor is a client-side FPS booster for Minecraft 1.21.11 on low-end devices, especially Android phones running Zalith Launcher 2 and similar mobile launchers. It lowers and adapts rendering cost while the game stays playable. There is no settings menu, no commands and no keybinds: drop the jar in the mods folder and it works with its defaults.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.20.1 or newer
- Fabric API
- Java 21

## Install

Put the built jar and Fabric API in the mods folder. On first launch Nexzor writes `config/nexzor.json` with every setting and its default. The file is optional and may be edited; every value is clamped on load and a corrupt file is replaced with defaults.

## What it does

- First launch only: applies a low-end profile to the video settings. It only lowers values, never raises one the player set lower, and never touches the options again.
- Adaptive render distance: lowers the render distance when FPS stays below a threshold, restores it gradually when FPS is stable. It never exceeds the render distance chosen in the video settings and never goes below a safe minimum.
- Adaptive load shedding: tightens the entity and particle limits when FPS is low and relaxes them when it recovers.
- Entity distance culling with separate distances for hostile mobs, passive mobs, items, armor stands, projectiles and other players, plus name tag and shadow distance limits. The local player, the entity under the crosshair, ridden and leashed entities and the other passengers of the player's vehicle are never culled. Other players are never culled within 64 blocks.
- Block entity distance culling (chests, signs, banners, beds, skulls).
- Particle limiting: a cap per tick, lower caps for heavy particles, and particles outside the view are not spawned.
- Texture animation throttling for water, lava, fire and portal textures.
- Cheaper weather, sky, cloud and fog rendering.
- Lightmap update throttling.

Culling only stops things from being drawn. It never changes simulation distance, hitboxes, interaction or entity data, and nothing in the mod changes gameplay.

## Compatibility

The mod is client-side only (`"environment": "client"`). It works in singleplayer and on online, offline and PvP servers with nothing installed on the server. It sends no custom packets and makes no network requests.

If Sodium, Embeddium, Iris or the EntityCulling mod is loaded, only the Nexzor features that overlap them are turned off, and each one logs a line at startup. Lithium and ImmediatelyFast do not overlap Nexzor features.

Some servers prohibit client mods in their own rules. Check the rules of the server you play on.

If the game crashed or was killed before the title screen loaded, the next start runs with all Mixin features off and logs one line.

## Build

```
gradle build --no-daemon
```

Building needs a Java 25 JDK to run Gradle and Loom 1.20, the same as the official Fabric example mod for 1.21.11. The mod compiles with release 21 and runs on Java 21.

## License

MIT.
