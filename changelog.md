# Upcoming

## Wither
* Killing or summoning the Progressive Bosses' Wither now counts as a Wither for vanilla advancements ("Monsters Hunted", "Monster Hunter", "Withering Heights")
* Piglins and Piglin Brutes now attack the Wither, like the vanilla one
* Parrots now imitate the Wither
* Bees now get out of beehives destroyed by the Wither or its skulls instead of being lost

# 5.0.1.1-alpha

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
* Fixed Wither Skulls missing their name

## Elder Guardian
* Fixed Elder Guardians' minions also attacking squids and axolotls instead of players only

## Commands
* Fixed `/pb summon wither` crashing the game
* Fixed `/pb summon wither_minion` summoning minions without weapons and always of level 0
* Fixed untranslated messages of `/pb summon`
* Fixed swords given by the `progressivebosses:get_equipment` function missing Sweeping Edge

# 5.0.1.0-alpha
* Added EMI Infos for some blocks and items
* Corrupted End Crystals are now crafted with a Dragon Egg surrounded by 4 End Crystals, giving 4 Corrupted End Crystals (previously 1 End Crystal and 1 Dragon Egg gave 1)
* Respawning the Ender Dragon with a number of Corrupted End Crystals that doesn't match any Dragon level now fails and the crystals drop, instead of summoning a vanilla Dragon
* Elder Guardians from trial spawners are no longer made stronger when another Elder Guardian dies nearby, and no longer make others stronger when they die
* Fixed Elder Guardians made stronger by another one's death not dropping more experience

# 5.0.0.4-alpha
* The config is now a server config. **`config/progressivebosses-common.toml` is no longer used, options must be set again in `config/progressivebosses/server.toml`**
  * Values are decided by the server and synced to clients, and can be overridden per world in `saves/<world>/serverconfig/`
* The Dragon Egg tooltip now uses InsaneLib's `insanelib:has_tooltip` item tag, the "Egg tooltip" config option has been removed
* Requires InsaneLib 2.5.3.0

# 5.0.0.3-alpha
* Fixed crash with Ice and Fire

# 5.0.0.2-alpha
* Crash fix again

# 5.0.0.1-alpha
* Crash fix and bumped Neo and InsaneLib versions

# 5.0.0.0-alpha
* Port to 1.21.1
* Disabled adventure mode for Elder Guardians