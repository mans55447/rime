# Rime (Minecraft 1.21.11, Fabric, client-side)

## Build
No wrapper jar is included (binary, could not be fetched here). Either open the folder in IntelliJ IDEA and let
Gradle import, or install Gradle 9.2.1 and run once:

    gradle wrapper
    gradlew build        (Windows)   /   ./gradlew build

Jar: `build/libs/rime-0.1.0.jar`. Needs Java 21 to build. Put it in `mods/` next to Fabric API 0.141.3+1.21.11
with Fabric Loader 0.18.4+ on Minecraft 1.21.11.

## Use
Chat commands: `/rime list`, `/rime toggle <module>`, `/rime bind <module> <key>`,
`/rime set <module> <setting> <value>`, `/rime chunks`. Config: `config/rime.properties` (keys and settings;
enabled state is not saved). Freelook defaults to holding LALT.

Modules: Sprint, Fullbright, Freelook, ESP (players / monsters / items, range), SusChunks (minscore, interval, notify),
AutoTotem (delay), Aura (range, playersonly).

## Not in this drop
HUD, ClickGUI, tracers, storage boxes, xray: all need custom rendering, and the world-render events were redesigned
in 1.21.10. I will not write those against an API I have not seen. ESP uses the vanilla glow outline instead.

## Build values (provenance)
| value | set to | source |
|---|---|---|
| minecraft_version | 1.21.11 | you |
| fabric_version | 0.141.3+1.21.11 | Modrinth release page (exists) |
| loader_version | 0.18.4 | a 1.21.11 server log showing it loaded; not confirmed as "recommended" |
| yarn_mappings | 1.21.11+build.4 | third-party repos citing it; Fabric maven index I saw listed build.1 |
| loom_version | 1.14-SNAPSHOT | Fabric blog says Loom 1.14 for 1.21.11; exact snapshot tag unverified |
| Gradle | 9.2.1 | third-party snippet; unverified against Loom 1.14 |
Check all of them against https://fabricmc.net/develop/ if Gradle cannot resolve something.

## Minecraft API calls NOT verified against the 1.21.11 Yarn javadoc
Written from memory of 1.21.x. The compiler is the check; paste errors back.
- `MinecraftClient.getWindow().getHandle()` (KeyInput)
- `Entity.setGlowing/isGlowing`, `ClientWorld.getEntities()`, `Entity.getId()`, `squaredDistanceTo(Entity)` (Esp)
- `ChunkManager.getWorldChunk(int,int)`, `WorldChunk.getBlockEntities()`, `Registries.BLOCK_ENTITY_TYPE.getId`,
  `GameOptions.getViewDistance()` (SusChunks)
- `ClientPlayerEntity.currentScreenHandler/playerScreenHandler.syncId`, `getInventory().getStack`,
  `ClientPlayerInteractionManager.clickSlot(int,int,int,SlotActionType,PlayerEntity)` (AutoTotem)
- `getAttackCooldownProgress(float)`, `attackEntity`, `swingHand(Hand)` (Aura)
- `StatusEffectInstance(RegistryEntry,int,int)`, `StatusEffects.NIGHT_VISION` as a RegistryEntry (Fullbright)
- `KeyBinding.setPressed`, `GameOptions.forwardKey/sprintKey` (Sprint)
- Fabric: `ClientCommandManager`, `ClientCommandRegistrationCallback`, `ClientTickEvents.END_CLIENT_TICK`,
  `CommandSource.suggestMatching`

## Mixins (both skip silently if the target is missing: `defaultRequire: 0`)
- `Camera.update` -> `setRotation(FF)V` or `(FFF)V` (Camera uses whichever exists)
- `Entity.changeLookDirection(DD)V`
If Freelook does nothing in game, one of these did not match; send me `logs/latest.log`.

## Uncalibrated
SusChunks weights and default threshold (`core/ChunkScorer.java`) are a heuristic; natural structures (villages,
dungeons, mineshafts, strongholds) also contain chests and spawners.

## Build without installing anything (GitHub Actions)
Upload this whole folder (keep the structure, including the hidden `.github` folder) to a new GitHub repo.
Open the Actions tab, wait for the `build` run, open it, and download the `rime-jar` artifact (use the
`rime-0.1.0.jar`, not the `-sources` jar). If the run fails, paste me the red error lines.
(The action versions in the workflow are from memory; if it complains about one, tell me which.)
