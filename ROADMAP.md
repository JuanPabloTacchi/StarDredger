# Roadmap

Status of each milestone as of 0.1.1. ✅ done · 🟡 partial · ⬜ not started.

## 0. Ships can be attacked and broken ✅

Create Aeronautics / Sable ships are detected (`ShipTargets`, including players on seats and helms) and monsters break hull blocks at the impact point (`ShipDamage`, `RamShipGoal`). Reinforced planks and abyssal hull plating absorb several hits.

- 🟡 The generic `SeaMonsterEntity` does not spawn naturally; it is kept as a base and spawn egg. In practice the lure ship's angler, tentacles and the leviathan's charge are what hit ships.

## 1. Ghost ship ✅

Rare night sighting of a translucent block-built ship drifting on the horizon; fades when approached. Never attacks. `/stardredger ghostship` triggers one.

## 1.5. Lure ship (monster disguised as a boat) ✅

Glowing trawler that is really the lure of an abyssal angler. Spawns around maddened players, idles far away, and attacks the ship when it comes close.

## 2. Tentacles ✅

Tentacle ambushes around badly maddened players' ships: they grip the ship (slowing it), sway, slam onto the deck breaking blocks and sink. Single strikes near full madness. `/stardredger ambush|strike`.

## 3. Giant enemy (leviathan) 🟡

About forty blocks long; crosses the horizon in front of ships in the deep ocean, then dives. Rarely charges the ship.

- ⬜ No real fight yet: it is mostly a sighting with an occasional charge.

## 4. Ship abilities (Dredge-like) 🟡

- ✅ Surge engine: bursts the ship forward, costs madness (key from anywhere on the ship).
- ✅ Warding lantern: banishes sea threats for a while, then recharges.
- ⬜ More abilities (for example foghorn, spotlight, or a way to unlock/upgrade abilities).

## 5. Aberrant fish ✅

14 aberrant fish as Starcatcher fish with the `stardredger:madness` restriction: the original four plus ten aberrations of Starcatcher's ocean fish. They need madness and get likelier as it rises.

## 6. Fisherman NPC ✅

Deep Angler villager profession: buys fish and aberrant fish, sells calming tea, reinforced planks and abyssal hull plating, and gives a daily aberrant fish request with a large reward.

## 7. Balance and progression loop 🟡

- ✅ Aberrant fish have Selling Bin values (150 to 420) and Deep Angler prices in emeralds.
- 🟡 Selling Bin money is not spent on anything from StarDredger; the Deep Angler only takes emeralds.
- ⬜ Clear progression: what money unlocks (better hulls, abilities, rods) and in what order.
- ⬜ Playtest pass on spawn rates, madness gain and payouts in a real modpack world.

## 8. Aberrant fish for every fishing mod ⬜

One aberrant variant per fish-adding mod in the modpack. Done for Starcatcher; pending:

- Aquaculture
- Tide
- Unusual Fish Mod
- Hybrid Aquatic
- Nether Depths Upgrade

## Before a 1.0 release

- Replace every `_ai` stand-in asset (60 files) with hand-made art (see CLAUDE.md).
