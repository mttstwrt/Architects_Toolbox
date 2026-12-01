# CLAUDE.md

Architect's Toolbox is a client-side Minecraft mod for measuring, counting and visualising block selections, with shape modes, a clipboard and ghost block previews.

This branch (`rebuild-2.0`) is the 2.0.0 rebuild. The spec is `plan/projects/Architects_Toolbox/features.md` in the kit and the steps are in its `backlog.md`. 1.0.0 stays on `master` and the `1.21.1`/`1.21.10` branches as the reference.

Mod id `architects_toolbox`; package `com.ArchitectsToolbox`. The key `key.architects_toolbox.measure`, its category `architects_toolbox:main` and `config/architects_toolbox.json` keep the names 1.0.0 gave them.

## Unit tests

`./gradlew unitTests` runs the JUnit 5 tests for every Minecraft version (1.21.1, 26.3, 26.4) and prints one line per version with how many passed. From the kit: `bin/mcg mods/Architects_Toolbox unitTests`. Tests run locally only; there is no CI.

- Shared tests go in `common/src/test/java`, tests for 26.x-only code in `common/src-26/test/java`, and tests for one version's own code in `common/versions/<mc>/src/test/java`.
- Tests run without starting Minecraft: `BlockPos`, `Vec3`, JOML and `Component` work, but anything that needs the game's registries (`Bootstrap`), `Minecraft.getInstance()` or a world does not. Move the decision into a plain method and test that. Without the game's language files, a `Component`'s text is its translation key.
- `TestOperations.create()` gives an `Operations` over a fresh store with the default settings; `RecordingCanvas` stands in for the screen in wheel tests.
- Expected values come from what the current release does. A bug fix gets a test that fails without the fix.
- Shape tests compare each case in `ShapeCases` with `shapes-2.1.txt`. After an intended change to which blocks a shape fills, re-record it with `./gradlew :common:26.3:test --tests '*ShapeFixtureTest*' -PrecordShapeFixtures` and review the diff.
