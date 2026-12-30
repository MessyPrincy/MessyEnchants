# Meßy's Enchants

Vanilla-style custom enchantments for Paper, built on its data-driven registries. Adds 11 new enchantments and reworks several vanilla enchantments and items.

## Requirements
- Paper 26.4
- Java 25

## Installation
1. Build the plugin (see below).
2. Put the jar in your server's `plugins` folder.
3. Restart the server.

## Building from source
```
git clone https://github.com/MessyPrincy/MessyEnchants.git
cd MessyEnchants
./gradlew build
```
On Windows, use `gradlew.bat build`. The jar is created in `build/libs`.

To try it on a local test server, run `./gradlew runServer`.

## Current included enchants
**Bore (I)**

Pickaxes, mines in a 3x3x(enchantLevel) radius

**Lifesteal (III)**

Swords, Spears & Trident, heals for (5 * enchantLevel)% of the final damage dealt

**Pull (III)**

Shield, when blocking damage pulls entities in a (5 * enchantLevel) block radius and gives them the freezing effect for (3 * enchantLevel) seconds

**Cleaving (III)**

Axes, adds 1 + (1 * enchantLevel) damage and (1 * enchantLevel) seconds of shield stunning. 
Exclusive with exclusive_set_damage and put in the exclusive_set_damage

**Mitigate (V)**

Chestplates, (8 * enchantLevel)% of final damage (If higher than 1) taken is redistributed over 3 seconds (with True Damage)

**Execute (V)**

Hoes, grants up to (40 * enchantLevel)% damage boost based on the target's missing health. 
Exclusive with exclusive_set_damage and put in the exclusive_set_damage

**Giant Slayer (V)**

Hoes, grant up to (15 * enchantLevel)% damage boost if the target has more health. 
Exclusive with exclusive_set_damage and put in the exclusive_set_damage

**Dual Wield (I)**

Hoes, if you are wielding the same two weapons that are Dual Wield enchanted, you strike the target once more with 50% of your damage (with Direct Damage)

**Perfection (I)**

Critical Weapons, grants a flat (25 * enchantLevel)% critical damage increase

**Insight (III)**

All Weapons, grants a flat multiplier of +(25 * enchantLevels)% of the dropped experience. 
Exclusive with Looting

**Cave Fisher (V)**

Fishing rod, has a (12 * enchantLevel)% chance of catching an ore instead of a fish when fishing in a cave, or below y40. Rarer ores chances and amount with levels

## Changed Vanilla Enchants

**Looting (III)**

Now applies to All Weapons

**Sharpness (V)**

Now applies to Trident

**Smite (V)**

Now applies to Trident

**Bane of Arthropods (V)**

Now applies to Trident

**Knockback (II)**

Now applies to Trident. 
Exclusive with Punch

**Punch (II)**

Now applies to Trident. 
Exclusive with Knockback

**Riptide (III)**

Added dry-dashing by crouching. Half of the normal riptide speed, consumes hunger

**Impaling (V)**

Removed bonus damage to aquatic mobs. The throw of the trident now deals a bonus (0.5 * enchantLevel) damage and deals a bonus of (8 * enchantLevel) damage, linearly scaling over 64 blocks

**Channeling (I)**

Now has a 25% chance of triggering in clear weather and 50% chance of triggering in rainy weather

## Changed Vanilla Items

**Trident**

Now deals a bonus 2.5 damage to targets in water or in rain. Has the default attack of a spear. Max range: 4.5, Min range: 2. Attack damage: 8. Attack speed: 0.95

**Hoes**

Now have a range of 2. Base speed and attack damage changed depending on the material. Attacks from the hoe cause the target bleed for the hoe's damage stat (10% for players) True Damage over 6 seconds

### Added Damage Types, and Item Tags

**True Damage**

#always_hurts_ender_dragon, #avoid_guardian_thorns, #bypasses_armor, #bypasses_cooldown, #bypasses_effects, #no_knockback, #no_impact

**Direct Damage**

#bypasses_cooldown

**Critical Weapons**

#swords, #axes, #hoes, #mace

**All Weapons**

#enchantable_sharp_weapons, #hoes, #mace, #trident

## License
Meßy's Enchants © 2026 by MessyPrincy is licensed under CC BY-NC-SA 4.0. To view a copy of this license, visit https://creativecommons.org/licenses/by-nc-sa/4.0/ 
You may use and modify this mod as you wish as long as you are not monitizing any aspect of it.
