# Changelog

All notable changes to StarDredger. Versions follow `mod_version` in `gradle.properties`.

## [Unreleased]

- Raise the id cap of Starcatcher's fish registry from 512 to 4096 so worlds load with every aberrant fish registered.
- 112 aberrant fish for the remaining Starcatcher fish, so every Starcatcher fish has one.
- 205 aberrant fish based on other fishing mods' fish, one for every fish of Aquaculture, Tide, Hybrid Aquatic, Unusual Fish Mod and Nether Depths Upgrade. Each is caught where its base fish lives (per Starcatcher's own compatibility data), gets likelier with madness and only exists when its mod is installed; none of those mods is required. They have Selling Bin values and can be Deep Angler requests.
- Every aberrant fish has an animated 3D model shaped after its kind (fish of several body types, eels, jellyfish, squids, crabs, shrimps, rays and snails) with geometry for its mutation and colours taken from its sprite, shown in Starcatcher's aquariums, displays and plaques. Aberrant fish can be caught in a Starcaught bucket (using an empty bucket as bait) to put them in an aquarium, and placed on displays and plaques as trophies.
- `/stardredger madness disable|enable|status` turns the madness mechanic off (and back on) for the whole world. While off, everyone's madness stays at 0, so hallucinations, madness-driven monsters and tentacles stop. The setting is saved with the world.

## [0.1.1]

- Build against Starcatcher 4.4 and require Starcatcher 4.4 or newer.

## [0.1.0]

First playable version.

- Glowing fishing spots and a metal fishing winch that fishes from Sable ships.
- Madness mechanic with hallucinations (phantom rocks, eyes, monsters), night fog and sounds, plus calming tea.
- Aberrant fish, including ten aberrations of Starcatcher's ocean fish.
- Sea monsters that ram ships at night, ghost ship sightings, the lure ship with its abyssal angler, the leviathan and tentacle ambushes.
- Deep Angler villager with trades and requests, reinforced ship blocks.
- Surge engine and warding lantern.
- `/stardredger` commands to trigger sea events and set madness.
