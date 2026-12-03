# 6.0.0.0-alpha
* Port to 26.1.2
* Requires InsaneLib 3.1.0.1-beta and 3D Area Effect Clouds 3.0.0.0
* Data packs with custom Wither levels must use the new attribute ids (e.g. `minecraft:armor` instead of `minecraft:generic.armor`)

## Ender Dragon
* Fixed the first Dragon never being summoned if the world was closed after entering the End but before approaching the exit portal. Worlds where this already happened are fixed too
* Fixed the Dragon not dropping the loot of its level when killed while perched, or when the world was closed while she was dying
* Fixed phantoms summoned with a Corrupted End Crystal (when the Dragon respawns the crystals) dying after 30 seconds even if the crystal was still there
* Fixed the Dragon never respawning the crystals if no cooldown is set in the data pack
* Fixed angered Dragon particles and growls missing in multiplayer
* Corrupted End Crystals are now immune to fire, like End Crystals

## Wither
* Fixed dispensers not being able to place Wither Skeleton Skulls to summon the normal Wither
* Fixed the Wither being able to go through portals
* Fixed the Wither not charging at nearby players when it has no target
* Fixed the Wither's boss bar showing "Wither" instead of the name of its level until the world was reloaded
* Fixed a possible crash on multiplayer clients when a vanilla Wither spawned
* Fixed fast Wither Skulls not being shown in the right position
* Fixed Wither Skulls missing their name

## Elder Guardian
* Fixed Elder Guardians' minions also attacking squids and axolotls instead of players only

## Commands
* Fixed `/pb summon wither` crashing the game
* Fixed `/pb summon wither_minion` summoning minions without weapons and always of level 0
* Fixed untranslated messages of `/pb summon`
* Fixed swords given by the `progressivebosses:get_equipment` function missing Sweeping Edge
