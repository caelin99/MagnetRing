# Lightning rod charging (feature 1)

A copper lightning rod near the charging station gives it stored energy when lightning strikes the rod. The station then charges a ring quickly from that energy. The creeper head boost stays as well.

**How we work:** I write the code, Claude explains, reviews and runs the compile check.

## Decisions
- **Store energy:** a strike adds to a saved `storedCharge` in the station, even when no ring is in it. The ticker spends it into the ring.
- **Keep the creeper head:** a steady small boost; lightning gives rare big bursts.
- **Distance:** the struck rod must be within 4 blocks of the station on every axis (`distChessboard`), so a rod on top of the station counts too.

## How it works
- `LightningBolt.tick` sends `GameEvent.LIGHTNING_STRIKE` from the bolt's position, which is on top of the rod.
- `ChargingStationBlockEntity` implements `GameEventListener.Provider` and makes its own inner (non-static) `LightningListener` in its constructor. `EntityBlock.getListener` registers it, so the block class doesn't change.
- The listener hears events within 8 blocks, finds the hit block with `BlockPos.containing(x, y - 1.0E-6, z)`, checks `getBlock() instanceof LightningRodBlock` (covers all 8 copper variants), then checks the 4-block distance.
- Vanilla to compare with: `LightningBolt`, `SculkCatalystBlockEntity`, `GameEventListener`, `LightningRodBlock`.

## Lessons
- [x] 1. Read the vanilla code: tickers vs NeoForge events vs game events.
- [x] 2. Make the station a listener (inner class, `BlockPositionSource`, radius, `handleGameEvent`, logging). Tested in game with `/summon minecraft:lightning_bolt` on a rod (2026-12-21).
- [ ] 3. Stored energy: `STRIKE_CHARGE`, `MAX_STORED_CHARGE`, a `storedCharge` field, `putInt`/`getIntOr`, `setChanged()` in `handleGameEvent`. ← **we are here**
- [ ] 4. Spend stored energy in `serverTick` into the ring, plus a burst of sparks and a sound on a strike.
- [ ] 5. Test in game, update the docs, commit.

## Testing
- Summon a bolt on top of a rod: `/summon minecraft:lightning_bolt <x> <rod y + 1> <z>` (using the rod's own y puts the bolt inside it).
- A rod 5 blocks away should not count.
- Saving: strike, save and quit, reload, strike again; the stored value should keep adding up.
- Natural lightning is rare even in a thunderstorm; the rod sparkling only means a storm is on.

## Lessons learned
- `Holder.is(Holder)` is deprecated: compare by key with `GameEvent.LIGHTNING_STRIKE.key()`.
- A constructor the game calls through `::new` must keep the shape the factory expects, `(BlockPos, BlockState)`.
- An inner class needs its outer object, so it can only be created after `super(...)`.
- SLF4J placeholders are empty `{}`, filled in order from the extra arguments.
