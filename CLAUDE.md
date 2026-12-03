# ProgressiveBosses — 26.1.2

NeoForge mod that allows to summon stronger versions of the Wither and Ender Dragon, plus makes the Elder Guardian fights slightly harder. Three modules: Ender Dragon, Wither, Elder Guardian.

**Status**: Ported from 1.21.1 (branch `1.21.1`, still maintained: fixes valid for both versions should be ported to the other branch too). All three modules (Ender Dragon, Wither, Elder Guardian) are implemented. Now in playtesting/bugfixing.

## Key facts

- **Loader**: NeoForge — check `neo_version` in `gradle.properties`
- **Java**: 25
- **Mappings**: official names, no Parchment (Minecraft isn't obfuscated anymore and has parameter names)
- **InsaneLib**: custom library by the same author; jar on Modrinth — check `gradle.properties` for version, code in the `InsaneLib` repo in this repo's parent folder
- **3D Area Effect Clouds**: required dependency by the same author — check `gradle.properties` for version, code in the `3DAreaEffectClouds` repo in this repo's parent folder
- **MixinExtras**: bundled with NeoForge
- **Mixin config**: `src/main/resources/progressivebosses.mixins.json` (NeoForge embeds Mixin — no Gradle plugin needed)

## Minecraft/NeoForge Sources

The decompiled Java sources for Minecraft/NeoForge are already extracted to `C:\Users\delvi\.gradle\mc-sources\26.1.2-neoforge\` (also `1.21.1-neoforge` and `1.20.1-forge`), with the normal package layout, e.g. `net/minecraft/world/entity/LivingEntity.java`.

## Project layout

```
src/main/java/insane96mcp/progressivebosses/
  ProgressiveBosses.java          — mod entry point, wires up all registries/events
  module/
    PBModules.java                — registers the three modules with InsaneLib
    dragon/                       — Ender Dragon module: component-based (DragonComponent/DragonDefinition/ComponentRegistry),
                                     JSON-driven per-level definitions, custom phases, corrupted end crystal
    wither/                       — Wither module: custom PBWither entity/renderer, minions, corrupted soul sand,
                                     fixed-field stat classes (WitherStats etc.)
    elderguardian/                — Elder Guardian module: fixed-field stat class (ElderGuardianStats)
  mixin/                          — ~20 core mixins + accessor/ + client/ subpackages (see mixins.json)
  loot/                           — custom loot conditions/functions (LvlCondition, RandomChanceWithLvlCondition, SetCountPerLvl)
  network/                        — CustomPacketPayload records (BeginBlastAttackPhase, SyncDragonAnger)
  setup/                          — DeferredRegister holders (PBBlocks, PBEntities, PBItems, PBLoot, ClientSetup)
  data/, event/, commands/, utils/
src/main/resources/
  progressivebosses.mixins.json   — mixin registry (fully populated)
  assets/progressivebosses/items/ — item model definitions (every item needs one)
  data/progressivebosses/         — dragon/wither/elder_guardian level-definition datapacks, loot tables, recipes, tags
  integrated_packs/               — compat packs for other mods (e.g. endergetic_integration)
```

Note: the Wither and Elder Guardian modules use fixed-field stat classes, NOT the component system. Only the dragon module uses the JSON component architecture (see `component_system_enhancements.md` in repo root for known limitations/ideas — not yet acted on).

## InsaneLib patterns

### Module/Feature system

InsaneLib does use `@LoadFeature`. Modules are created via `Module.Builder.create(...)` in `PBModules.java`. Features register their own event listeners by receiving the `IEventBus` at construction.

### ModNBTData

**Always use `ModNBTData` for per-entity persistent storage** — never call `entity.getPersistentData().getX(...)` directly. Keys are `Identifier` constants (usually created with `this.createDataKey("name")` on the Feature, or `ProgressiveBosses.id("name")`).

```java
private static Identifier MY_KEY; // set in Feature.init()
MY_KEY = this.createDataKey("my_key");

// Write
ModNBTData.put(entity, MY_KEY, value);
// Read
float v = ModNBTData.get(entity, MY_KEY, Float.class);
// Check
boolean has = ModNBTData.contains(entity, MY_KEY);
```

## Migration notes (vs 1.21.1)

Useful when porting a change between the two branches. Primers: https://docs.neoforged.net/primer/docs/

- **Names**: `ResourceLocation` → `Identifier`, `MobSpawnType` → `EntitySpawnReason` (now required by `EntityType.create`), `moveTo` → `snapTo`, `level.isClientSide` → `level.isClientSide()`, `level.random` → `level.getRandom()`
- **Damage**: `hurt(source, amount)` → `hurtServer(ServerLevel, source, amount)`; many server-only methods (`doServerTick`, `customServerAiStep`, `kill`, `dropFromLootTable`, ...) now take the `ServerLevel`
- **Save data**: `CompoundTag` → `ValueInput`/`ValueOutput` in entities and block entities
- **Dragon fight**: `EndDragonFight` → `EnderDragonFight` (`portalLocation` → `exitPortalLocation`, `previouslyKilled` → `hasPreviouslyKilledDragon`), `DragonRespawnAnimation` → `DragonRespawnStage`, `SpikeFeature` → `EndSpikeFeature`. The respawn sequence is now saved and resumed when the world is reloaded, in 1.21.1 it's started again
- **Explosions**: `Explosion` is now an interface, the logic is in `ServerExplosion`
- **Rendering**: renderers extract a render state from the entity and then `submit` it. Extra data for vanilla entities goes through `RegisterRenderStateModifiersEvent` + a `ContextKey` (see `ClientSetup`)
- **Synced data**: NeoForge throws if a mixin adds `SynchedEntityData` to a vanilla entity. Send a packet instead (e.g. `ProgressiveBosses#syncAccelerationPower`)
- **`@OnlyIn`**: no longer strips anything, don't use it
- **Loot tables**: `BuiltInLootTables.EMPTY` is gone, minions use the empty loot tables in `loot_table/entities/`
- **Data formats**: recipe ingredients are plain strings (`"minecraft:stone"`, `"#minecraft:logs"`), advancement icons use `id`, the enchantments component has no `levels` wrapper, attribute ids have no `generic.` prefix

## Running the mod

```
gradlew runClient   # launch game client
gradlew runServer   # launch dedicated server (headless)
```

`run/` is shared between branches: worlds created in 1.21.1 are upgraded when opened from this branch, and can't be opened in 1.21.1 anymore.

## Mixins

Use MixinExtras injectors (`@ModifyExpressionValue`, `@WrapOperation`, `@WrapWithCondition`, `@ModifyReturnValue`, `@Local`, ...) wherever possible instead of plain Mixin ones (`@Redirect`, `@ModifyVariable`, `@Inject` with `cancellable`, `@Overwrite`), as they're compatible with other mods' mixins on the same target.

## Website & Wiki

The website source (if any) is in `D:\Programming\Web Creations\Website\insane96.eu` (git repository, remote `Insane96/Website`). This mod's page is in `projects\mods\<modid>\`, with one folder per Minecraft version.  
The wiki source (if any) is in this repo's parent folder under `<mod_name>.wiki`.

## Changelog

Don't mention config option names in `changelog.md`: describe the change in gameplay terms only (e.g. "now get 2 sockets by default", not "`defaultSockets` config option").
