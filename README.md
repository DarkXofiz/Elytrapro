# ElyFix V3

Client-side **Fabric** mod for **Minecraft 1.20.1** (and compatible 1.20.x builds). Java 17.

## Features
**Auto Firework**
- Works ONLY while a firework rocket is in your hand. Without a rocket in hand nothing happens and everything stays vanilla (eating, drinking, blocking, placing blocks). Rockets are never taken from the hotbar.
- Both hands follow the same rule: the rocket is in one hand and the other hand must not hold food, a drink or a bow. So eating and drinking always stay vanilla.
- With a rocket in hand, right-click **another player** (up to `playerTriggerRange` blocks, `triggerOnPlayer`), `oak_planks` or `bedrock` (list `triggerBlocks`): you take off with the rocket at once. Nothing else triggers it (no "any block", no "anywhere").
- Stuck in a cobweb while gliding: no waiting (no cooldown, no "wait for rocket to burn out"); quick repeated right clicks on a trigger fire `webMinRockets` (2) up to `webMaxRockets` (6) rockets per click. `launchInsideCobweb` (off by default) makes any right click work inside a web.
- Already gliding: rocket at once. In the air: wings open + rocket in the same tick. On the ground (`launchFromGround`): you jump, then wings open and the rocket fires.
- Shift never blocks the rocket (cobweb, gliding, trigger blocks), the next rocket is used only after the current one has burned out (normal rocket duration). A block in the main hand = vanilla placement (`triggerWithBlockInHand` changes that).

**Auto Elytra (cobweb only)**
- Shift and Space are never touched by the mod. Inside a cobweb you move exactly like vanilla: no automatic wing opening, no hop.
- Everywhere else Shift and Space are completely vanilla.
- The server can still close wings (ground contact, water, anti-cheat). The client cannot override that.

**Debug:** with `debug` on (default for now), the action bar shows why a right click with a rocket did or did not launch. Set it to false when everything works.

## Install
1. Install Fabric Loader 0.15.11+ and Fabric API 0.92.2+1.20.1.
2. Put `elyfix-<version>.jar` in `.minecraft/mods`.

## Build
```
gradle wrapper --gradle-version 8.8   # once, creates gradle-wrapper.jar
./gradlew build                        # Windows: gradlew.bat build
```
Output: `build/libs/elyfix-3.0.6.jar`. Requires JDK 17.
GitHub Actions builds on every push and uploads the JAR as artifact `elyfix-jar`.

## Config
`.minecraft/config/elyfix.json` (created on first launch; old configs are reset once on update to V3):

## Server rules
Automation mods may be forbidden on some servers. Check the rules before use.

## License
MIT

**Menu**
- Keypad `*` opens the ElyFix menu (settings are saved when you close it). The key can be changed under Options, Controls, ElyFix.
- Action bar messages are off by default. They can be turned on in the menu (`debug`).

**Velocity (menu page "Velocity")**
- Ignores knockback the server sends to you (ported from the Nursultan module). Off by default.
- `noVelocityType` Cancel or Grim (same behaviour, kept from the original), `noVelocityExplosions` removes the explosion push, `noVelocityKeepGliding` keeps it off while gliding so rocket boosts are never touched.
