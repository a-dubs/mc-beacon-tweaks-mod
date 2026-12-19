# Beacon Tweaks

Two independent tweaks for Fabric on Minecraft Java 1.21.11. Put the jar and Fabric API in the server's `mods/` directory. Use Fabric Loader 0.19.3 or newer and Java 21. For single-player, install both on the client.

## Cap a beam

Place **tinted glass** anywhere vertically above a beacon. You can build a solid roof above the glass. The beacon still needs its pyramid and a clear beam path up to the glass. Stained glass below the cap still colors the beam.

Players can join with a vanilla client. They receive the server's beacon effects but see no beam from a capped beacon. Install the same jar and Fabric API on the client to see the beam reach the top of the tinted glass. Leave a gap if you want a visible beam segment. The client also applies the cap rule locally, so use it on servers running Beacon Tweaks to keep visuals in sync.

## Ward off slimes

Right-click the beacon with a **slimeball in your main hand**. Enabling costs one slimeball in survival. Click again with a slimeball to disable for free. Use an empty hand for the normal beacon menu. The ward works alongside regular powers and needs no selected potion effect.

Green sparkles mark an active ward. Its setting saves with the beacon. Blocking the beam or removing the pyramid suspends protection until power returns. Allow up to four seconds for vanilla pyramid checks. Breaking the beacon clears the setting.

The ward prevents natural slime-chunk spawns below Y 40. Existing slimes, splitting, swamp surface spawns, spawners, and commands are unaffected. Like beacon effects, the area is square and extends upward and a limited distance downward. Pyramid tiers 1–4 cover 20, 30, 40, and 50 blocks respectively in each horizontal direction and down. A full beacon at Y 64 reaches Y 14. Build lower to protect deeper caves. Only loaded, ticking beacons provide protection.

## Development

Run `./gradlew build` with JDK 21. The installable jar is `build/libs/beacontweaks-1.0.0.jar`. Run `./gradlew runGameTest` for the server integration tests and `./gradlew runClientGameTest` for a client launch smoke test.

For a multiplayer check, join with a vanilla client and a modded client. Select Speed on a powered beacon, place tinted glass three blocks above it, and add stone above the glass. Both players should receive Speed and see ward particles when enabled. Only the modded player should see the short beam. Move the stone below the glass and verify that both the ward and effect refresh stop.
