# Charging Station: plan and progress

A block you right-click to place a Magnet Ring on. It charges the ring, needs no fuel and has no screen. A creeper head nearby speeds it up. A screen can be added later.

**How we work:** I write all the code. Claude explains each lesson, reviews my code and runs `./gradlew compileJava`. See `CLAUDE.md`.

## Progress
- [x] **Lesson 1:** block registration (`ModBlocks`, a bare `ChargingStationBlock`, block item, creative tab, name)
- [x] **Lesson 2:** datagen for the station's model, pickaxe tag and loot table. The ring's models are generated too, and its hand-written JSON is gone.
- [x] **Lesson 3:** block entity (storage, right-click to place and take, saving, drop on break)
- [x] **Lesson 4:** renderer (the ring floats above the station, bobs and faces the player)
- [x] **Lesson 5:** charging tick, `addCharge`, creeper head boost, sparks and full sound
- [x] **Lesson 6:** recipe datagen for the station and the ring; the hand-written ring recipe is deleted. The ring unlocks only with an ender pearl **and** a gold ingot (one `inventoryTrigger` holding both items).

**All lessons done and tested in game (2026-12-21).** Next: the lightning rod project under "Later".

Done along the way: `@NullMarked` on the datagen classes, to silence IntelliJ's override warnings. New packages need it too (a class annotation or a `package-info.java`; it doesn't cover sub-packages).

## How it works
- **Right-click with a ring:** the ring is switched off and floats above the station, bobbing and facing the player. The station holds one ring.
- **Right-click an occupied station:** you get the ring back, whatever you are holding. Sneak-right-click with a ring still changes its mode.
- **Charging:** once per second, with a few spark particles. A sound plays when the ring is full.
- **Boost:** a creeper head (floor or wall) within 2 blocks horizontally and 1 vertically.
- **Breaking the station** drops both the station and the ring, with its charge kept.
- **Rates:** 5 charge/s, or 25/s with a head. That fills an empty ring (1500) in 5 minutes or 1 minute, against 25 or 2.5 minutes in the ender chest. The ender chest keeps charging as before.
- **Look:** a half-height block with vanilla lodestone textures.
- **Recipe:** ender pearl on top, iron / redstone block / iron in the middle, three smooth stone slabs at the bottom (category `DECORATIONS`, like the lodestone).

## Files
Java paths are under `src/main/java/com/kjelm/magnet_ring/`.

| File | Lesson | Purpose |
|---|---|---|
| `block/ModBlocks.java` | 1 ✓ | Block register |
| `block/ChargingStationBlock.java` | 1 ✓, 3 | Becomes a `BaseEntityBlock` in lesson 3: `useItemOn`, `useWithoutItem`, `newBlockEntity`, server-only `getTicker` |
| `block/entity/ModBlockEntities.java` | 3 | `new BlockEntityType<>(ChargingStationBlockEntity::new, block)` |
| `block/entity/ChargingStationBlockEntity.java` | 3, 5 | Holds the ring; save/load, client sync, charging tick, drop on removal |
| `item/MagnetRingItem.java` | 5 | `addCharge(stack, amount)`, capped at `MAX_CHARGE`; also use it in `MagnetRing.onPlayerTick` |
| `client/ChargingStationRenderer.java` and `ChargingStationRenderState.java` | 4 | Copy the pattern of vanilla `CampfireRenderer` |
| `MagnetRingClient.java` | 4 | Take `IEventBus`; listen for `EntityRenderersEvent.RegisterRenderers` |
| `datagen/*` | 2 ✓, 6 | `ModDataGenerators` listens for `GatherDataEvent.Client` (models, tags) and `GatherDataRegistryEntriesEvent` (loot, recipes). Add `ModRecipeProvider` in lesson 6. |

## Pitfalls already found (don't repeat them)
- **In 26.3, loot tables and recipes are registry entries.** They go through `GatherDataRegistryEntriesEvent`: `.lootTable(...)` and `.recipe(...)`.
- **`BlockLootSubProvider.getKnownBlocks()`** defaults to every block in the game, so override it to return `ModBlocks.BLOCKS` entries. `ModelProvider` already defaults to this mod's items and blocks.
- **The ring's item model** needs `new HasComponent(ACTIVE, true)`, meaning ignore the default. The ring always has `ACTIVE`, defaulting to `false`.
- **Never keep a hand-written JSON next to a generated one with the same path,** or `processResources` fails on the duplicate.
- **Commit `src/generated`** with the Java change (`.cache` is gitignored).
- **IntelliJ's Rename** can also change text in `CLAUDE.md`. Untick "search in comments and strings" and "text occurrences".

## Notes for lessons 3 to 5
- **Follow vanilla `CampfireBlockEntity`:** `getUpdatePacket`, `getUpdateTag`, `preRemoveSideEffects`.
- **Saving:** use `ValueOutput.store("Ring", ItemStack.CODEC, ...)`, and skip it when the slot is empty. Load with `ValueInput.read(...)`, using `.orElse(ItemStack.EMPTY)`.
- **Without `saveAdditional`/`loadAdditional`,** the ring is lost on rejoin or chunk unload. Test it: place a ring, quit to the title screen, rejoin, then take it back.
- **Insert with `split(1)`, not `consumeAndReturn`.** The latter leaves the ring in your hand in creative, which duplicates it.
- **Return the ring** to an empty main hand, otherwise `player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY)`.
- **Call `setChanged()` on every charge step,** but send a block update to clients only when the ring is placed, taken or full.

## Testing in game (`./gradlew runClient`)
- Place a ring and take it back: has its charge gone up?
- Does a creeper head nearby make it charge faster?
- Break the station with a ring on it: do both drop, with the charge kept?
- Leave and rejoin: is the ring still there and visible?
- In creative, placing a ring does not duplicate it.
- Can you craft the station in survival?
- Does ender chest charging still work?

## Later: lightning rod charging (advanced project) ← **next**
The original idea for the boost: a copper lightning rod near the station gives extra charge when lightning strikes it. The creeper head stays for now; decide then whether to keep both.

- **New concept:** reacting to an event (a strike) instead of a timer. Start by reading vanilla `LightningRodBlock` to see how it handles being hit.
- **Reuse from lesson 5:** the nearby-block search, `addCharge`, sparks and sound.
- **To decide:** does a strike fill the ring at once, or store energy in the station that charges rings over time? Stored energy needs a second saved value in the block entity.
- **To decide:** how close the rod must be, and what happens if lightning strikes while the station is empty.
- **Testing:** `/summon lightning_bolt` on the rod, and a Channeling trident in a thunderstorm.
