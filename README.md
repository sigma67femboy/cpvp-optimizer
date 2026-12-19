# Anchor & Crystal Optimizer (Fabric, Minecraft 26.2)

Client-side mod that lowers the right-click delay (4 ticks in vanilla) while you hold
right-click on **respawn anchors** (and glowstone) or **end crystals** (and obsidian).

## Build
1. Install **JDK 25** (Minecraft 26.x needs Java 25).
2. In this folder run:  `./gradlew build`   (Windows: `gradlew.bat build`)
3. Your mod is in `build/libs/anchor-crystal-optimizer-1.0.0.jar` (not the `-sources` one).
4. Put it in `.minecraft/mods` together with **Fabric API** (Fabric Loader 0.20.1+).

Test in the dev environment with `./gradlew runClient`.

## Use
| Key (default) | Action |
|---|---|
| K | Mod on/off |
| O | Cycle anchor speed 1x → 4x |
| I | Cycle crystal speed 1x → 4x |

Change keys in Options > Controls > Key Binds. Settings are saved in
`config/anchorcrystaloptimizer.json` (`enabled`, `anchorsEnabled`, `crystalsEnabled`, `anchorSpeed`, `crystalSpeed`).

Speed levels: 1 = vanilla, 2 = 2 ticks, 3 = 1 tick, 4 = no delay.

## Files
- `OptimizerConfig.java` – settings + JSON save/load
- `AnchorOptimizerClient.java` – startup, key binds
- `mixin/MinecraftMixin.java` – the actual speed-up
- `fabric.mod.json` / `*.mixins.json` – mod metadata

## If the build fails
Mojang names can change between versions. The mixin uses `Minecraft.tick()` and the private field
`rightClickDelay`; if the compiler or game complains about one of them, check the name in the
decompiled sources (`./gradlew genSources`).

Note: many servers (and anti-cheats) forbid reduced place delays. Higher speeds are easier to detect.
