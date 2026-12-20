# ElytraPro V3

Client-side **Fabric** mod for **Minecraft 1.20.1** (and compatible 1.20.x builds). Java 17.

## Features
**Auto Firework**
- Works ONLY while a firework rocket is in your hand. Without a rocket in hand nothing happens and everything stays vanilla (eating, drinking, blocking, placing blocks). Rockets are never taken from the hotbar.
- Both hands follow the same rule: the rocket is in one hand and the other hand must not hold food, a drink or a bow. So eating and drinking always stay vanilla.
- With a rocket in hand, right-click ANY block (`triggerOnAnyBlock`, on by default; set it to false to use only the trigger block lists), **another player** (up to `playerTriggerRange` blocks away, the first block in the way stops the ray, `triggerOnPlayer` turns it off), or right-click anywhere while standing inside a cobweb (`launchInsideCobweb`): you take off with the rocket.
- Already gliding: rocket at once. In the air: wings open + rocket in the same tick. On the ground (`launchFromGround`): you jump, then wings open and the rocket fires.
- Shift never blocks the rocket (cobweb, gliding, trigger blocks), the next rocket is used only after the current one has burned out (normal rocket duration). A block in the main hand = vanilla placement (`triggerWithBlockInHand` changes that).

**Auto Elytra (Space, cobweb only)**
- With an Elytra worn and `autoElytra` on, pressing Space opens the wings at once, ONLY while you are inside a cobweb (everywhere else Space is vanilla) (holding Space does not: release and press again; a jump from the ground stays a normal jump). Turn it off in the menu ("Space ile elytra ac").
- In one-block gaps (crawling) and under low ceilings Space stays vanilla: no instant wings.
- Shift is never touched by the mod.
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

## Rate limit
Rockets are limited to at most 2 per second (and at least 10 ticks apart), regardless of config. This cannot be turned off.

## Server rules
Automation mods may be forbidden on some servers. Check the rules before use.

## License
MIT

**Menu**
- Keypad `*` opens the ElytraPro menu (settings are saved when you close it). The key can be changed under Options, Controls, ElytraPro.
- Action bar messages are off by default. They can be turned on in the menu (`debug`).

**Velocity (menu page "Velocity")**
- Ignores knockback the server sends to you (ported from the Nursultan module). Off by default.
- `noVelocityType` Cancel or Grim (same behaviour, kept from the original), `noVelocityExplosions` removes the explosion push, `noVelocityKeepGliding` keeps it off while gliding so rocket boosts are never touched.
