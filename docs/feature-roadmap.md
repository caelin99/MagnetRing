# Magnet Ring: next features for learning

Each feature repeats things you've already built (on your own first, then a review), and adds one new concept.

**How we work:** the same as the charging station: I write the code, Claude explains, reviews and runs the compile check. Each feature gets its own `docs/` plan file when we start it.

**Status (2026-12-21):** charging station finished. Working on feature 1, see `docs/lightning-rod-plan.md`.

## 1. Lightning rod charging (already in the charging station plan)
- Repeats: nearby-block search, `addCharge`, saving a second value in the block entity
- New: reacting to a game event (a strike) instead of a timer

## 2. Charge cell: a portable battery item
- Repeats: item registration, data components (stored charge), item model and recipe datagen, tooltip
- New: transferring between two items (the cell recharges the ring in your inventory)
- The station could charge cells too, which repeats the block entity work

## 3. Language file datagen
- Repeats: data providers and `runData`
- New: `LanguageProvider`, which replaces the hand-written `en_us.json`, so every new name is written in Java

## 4. Item tag: "magnet immune" items
- Repeats: tag datagen (like the pickaxe tag), but for items
- New: defining your own tag, and reading it in `inventoryTick` so the ring skips those items

## 5. Real config values
- Repeats: constants such as `PULL_RADIUS` and the charge rates
- New: `ModConfigSpec`, which replaces the template's example values with your own settings and an in-game config screen

## 6. Magnet inhibitor block
- Repeats: block registration, model and loot datagen, recipe, nearby-block search
- New: blockstate properties (on/off from redstone), and a ticker that pushes items away

## 7. Keybind to toggle the ring
- Repeats: client-only registration (like the renderer)
- New: key mappings, and network payloads (the client asks the server to toggle the ring)

## 8. Station screen (GUI)
- Repeats: block entity, client registration
- New: menus, screens, and keeping slot contents in sync between server and client

## 9. Item filter for the ring (a GUI of your own)
- Repeats: menu and screen from 8, data components, keybind from 7 (to open it), the immune-items check from 4
- New: a screen opened from a held item instead of a block, "ghost" slots that show an item without taking it
- New: storing a list of items on the ring, and an allow/deny button sent to the server
- Decide then: how many filter slots, and whether the filter also works in XP-only mode

## Order and rhythm
- I suggest doing them in this order: each feature uses only concepts from the earlier ones
- GUIs come twice on purpose: the station screen (8) teaches the basics with real slots, and the filter (9) repeats them and adds harder parts
- Each feature gets its own `docs/` plan file and is split into small steps, as in the charging station plan
- Commit after each feature; test in game at the end of each one
