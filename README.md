# ElytraPro V3

Client-side **Fabric** mod for **Minecraft 1.20.1** (and compatible 1.20.x builds). Java 17.

## Features
**Auto Firework**
- Works ONLY while a firework rocket is in your hand. Without a rocket in hand nothing happens and everything stays vanilla (eating, drinking, blocking, placing blocks). Rockets are never taken from the hotbar.
- Both hands follow the same rule: the rocket is in one hand and the other hand must not hold food, a drink or a bow. So eating and drinking always stay vanilla.
- With a rocket in hand, right-click an already **placed** trigger block, **another player** (up to `playerTriggerRange` blocks away, the first block in the way stops the ray, `triggerOnPlayer` turns it off), or right-click anywhere while standing inside a cobweb (`launchInsideCobweb`): you take off with the rocket.
- Already gliding: rocket at once. In the air: wings open + rocket in the same tick. On the ground (`launchFromGround`): you jump, then wings open and the rocket fires.
- **Fast mode (all wood and bedrock only):** right-click a log, planks, wooden slab/stair/fence/door/trapdoor/sign/button/plate or bedrock with a rocket and rockets fire as fast as you click (`fastCooldownTicks`, default 2, 0 = every click). A rocket never waits for the previous one and never cuts it short: every rocket burns for its own normal duration.
- **Cobweb also uses fast rules** (clicks are never swallowed while you are stuck in a web).
- **Normal mode (players, dirt, sand, stone, leaves, obsidian and so on):** the next rocket is used only after the current one has burned out (normal rocket duration).
- **Any block** triggers the launch now (`triggerOnAnyBlock`), wood and bedrock keep fast mode, everything else is normal mode.
- Shift never blocks the rocket (cobweb, gliding, trigger blocks). A block in the main hand = vanilla placement (`triggerWithBlockInHand` changes that).
- **Cobweb:** a right click with a rocket opens the wings and fires, also when you stand on the cobweb floor (small hop, then wings). For about 25 ticks the mod keeps your vertical speed up so the web does not drop you back onto the floor (the server ends a glide on ground contact and the rocket would be wasted). Horizontal movement is never touched, the web still slows you like vanilla. If the client ever believes it glides while standing on the ground, the phantom glide is cleared after 3 ticks.

**Auto Elytra (cobweb only)**
- Shift and Space are never touched by the mod. Inside a cobweb you move exactly like vanilla: no automatic wing opening, no hop.
- Everywhere else Shift and Space are completely vanilla.
- The server can still close wings (ground contact, water, anti-cheat). The client cannot override that.

**Debug:** with `debug` on (default for now), the action bar shows why a right click with a rocket did or did not launch. Set it to false when everything works.

## Install
1. Install Fabric Loader 0.15.11+ and Fabric API 0.92.2+1.20.1.
2. Put `elytrapro-<version>.jar` in `.minecraft/mods`.

## Build
```
gradle wrapper --gradle-version 8.8   # once, creates gradle-wrapper.jar
./gradlew build                        # Windows: gradlew.bat build
```
Output: `build/libs/elytrapro-3.0.6.jar`. Requires JDK 17.
GitHub Actions builds on every push and uploads the JAR as artifact `elytrapro-jar`.

## Config
`.minecraft/config/elytrapro.json` (created on first launch; old configs are reset once on update to V3):

## Server rules
Automation mods may be forbidden on some servers. Check the rules before use.

## License
MIT

**ClickGUI (Velocity)**
- Open with **Right Shift** (rebind in Controls, category ElytraPro) or type `/clickgui` in chat. One panel, one module: **Velocity** (drops server knockback and explosion push, settings Type and Explosions).
- Tap a module to switch it on or off, tap the `>` at its right edge (or right click) to open its settings, drag the header to move the panel. Open a module's settings and tap the **Key** row, then press a key to bind it (it toggles the module in game, Backspace clears, Esc cancels). State and keys are saved in `config/elytrapro-clickgui.json`.
