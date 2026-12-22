# ImmediatelyFast, unofficial 1.16.1 backport

Status: NOT yet compiled against Minecraft or tested in game.

## Build
Install JDK 21, then in this folder run `gradlew.bat build` (Windows) or `./gradlew build`.
The jar is `build/libs/ImmediatelyFast-1.1.12+1.16.1.jar` (not the `-sources` one).
Alternative: push this folder to a GitHub repository; the included workflow builds the jar.

## Ported
Universal buffer batching, glyph atlas enlargement, F3 info line, optional GL error check skip.

## Not ported
HUD batching, map atlas generation, fast buffer upload, fast text lookup.

## Config (config/immediatelyfast.json)
Set `universal_batching` or `font_atlas_resizing` to false if you see glitches or a crash.
