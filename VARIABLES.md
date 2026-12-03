# Variables of cr-terraform

Generated 2026-12-03 by `:Export vars`: 138 variables in 8 files (4 const, 15 field, 61 local, 58 param).

## src/main/java/nl/cainerietbroek/terraform/Helpers/GenerationWorlds.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `MAX_LOADED_TEMPLATES` | const | `int` | 25 | 0 in 0 files | – |
| `plugin` | field | `JavaPlugin` | 26 | 0 in 0 files | – |
| `loaded` | field | `Map<String, World>` | 27 | 0 in 0 files | – |
| `plugin` | param | `JavaPlugin` | 29 | 1 in 1 file | – |
| `original` | param | `World` | 33 | 1 in 1 file | – |
| `original` | param | `World` | 37 | 1 in 1 file | – |
| `biome` | param | `Biome` | 37 | 2 in 1 file | – |
| `original` | param | `World` | 55 | 5 in 1 file | – |
| `original` | param | `World` | 72 | 12 in 1 file | – |
| `biome` | param | `Biome` | 72 | 4 in 1 file | – |
| `identity` | local | `String` | 83 | 3 in 1 file | – |
| `name` | local | `String` | 88 | 9 in 1 file | – |
| `cached` | local | `World` | 93 | 2 in 1 file | – |
| `metadata` | local | `Path` | 105 | 2 in 1 file | – |
| `marker` | local | `Path` | 107 | 3 in 1 file | – |
| `folder` | local | `Path` | 108 | 1 in 1 file | – |
| `creator` | local | `WorldCreator` | 117 | 2 in 1 file | – |
| `template` | local | `World` | 128 | 12 in 1 file | – |
| `world` | local | `World` | 154 | 2 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/Helpers/SingleBiomeProvider.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `biome` | field | `Biome` | 14 | 0 in 0 files | – |
| `biome` | param | `Biome` | 16 | 1 in 1 file | – |
| `y` | param | `int` | 21 | 0 in 0 files | – |
| `x` | param | `int` | 21 | 0 in 0 files | – |
| `z` | param | `int` | 21 | 0 in 0 files | – |
| `worldInfo` | param | `WorldInfo` | 21 | 0 in 0 files | – |
| `worldInfo` | param | `WorldInfo` | 26 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerraPainter.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `RADIUS` | const | `int` | 16 | 0 in 0 files | – |
| `z` | param | `int` | 18 | 0 in 0 files | – |
| `x` | param | `int` | 18 | 0 in 0 files | – |
| `x` | param | `int` | 20 | 0 in 0 files | – |
| `z` | param | `int` | 20 | 0 in 0 files | – |
| `centre` | param | `Location` | 22 | 3 in 1 file | – |
| `target` | param | `Biome` | 22 | 2 in 1 file | – |
| `world` | local | `World` | 27 | 7 in 1 file | – |
| `columns` | local | `List<Column>` | 28 | 2 in 1 file | – |
| `affectedChunks` | local | `Set<ChunkPosition>` | 29 | 2 in 1 file | – |
| `column` | local | `Column` | 32 | 2 in 1 file | Check if full chunk is loaded |
| `chunkX` | local | `int` | 33 | 1 in 1 file | – |
| `chunkZ` | local | `int` | 34 | 1 in 1 file | – |
| `changedCells` | local | `int` | 41 | 2 in 1 file | – |
| `firstCellY` | local | `int` | 42 | 1 in 1 file | – |
| `lastCellY` | local | `int` | 43 | 1 in 1 file | – |
| `column` | local | `Column` | 45 | 6 in 1 file | – |
| `cellY` | local | `int` | 46 | 3 in 1 file | – |
| `y` | local | `int` | 47 | 2 in 1 file | – |
| `chunk` | local | `ChunkPosition` | 61 | 2 in 1 file | – |
| `centreX` | param | `double` | 68 | 3 in 1 file | – |
| `centreZ` | param | `double` | 68 | 3 in 1 file | – |
| `columns` | local | `List<Column>` | 69 | 2 in 1 file | – |
| `minCellX` | local | `int` | 70 | 1 in 1 file | – |
| `maxCellX` | local | `int` | 71 | 1 in 1 file | – |
| `minCellZ` | local | `int` | 72 | 1 in 1 file | – |
| `maxCellZ` | local | `int` | 73 | 1 in 1 file | – |
| `cellX` | local | `int` | 75 | 3 in 1 file | – |
| `cellZ` | local | `int` | 76 | 3 in 1 file | – |
| `x` | local | `int` | 77 | 2 in 1 file | – |
| `z` | local | `int` | 78 | 2 in 1 file | – |
| `dx` | local | `double` | 79 | 2 in 1 file | – |
| `dz` | local | `double` | 80 | 2 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/TerraWandItem.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `wandKey` | field | `NamespacedKey` | 19 | 0 in 0 files | – |
| `biomeKey` | field | `NamespacedKey` | 20 | 0 in 0 files | – |
| `plugin` | param | `JavaPlugin` | 22 | 2 in 1 file | – |
| `target` | param | `NamespacedKey` | 27 | 2 in 1 file | – |
| `item` | local | `ItemStack` | 28 | 3 in 1 file | – |
| `meta` | local | `ItemMeta` | 29 | 5 in 1 file | – |
| `item` | param | `ItemStack` | 51 | 4 in 1 file | – |
| `meta` | local | `ItemMeta` | 56 | 2 in 1 file | – |
| `marker` | local | `Byte` | 57 | 2 in 1 file | – |
| `target` | local | `String` | 62 | 2 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/TerraWandListener.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `COOLDOWN_NANOS` | const | `long` | 28 | 0 in 0 files | – |
| `wands` | field | `TerraWandItem` | 30 | 0 in 0 files | – |
| `painter` | field | `TerraPainter` | 31 | 0 in 0 files | – |
| `biomes` | field | `Registry<Biome>` | 32 | 0 in 0 files | – |
| `lastUses` | field | `Map<UUID, Long>` | 33 | 0 in 0 files | – |
| `painter` | param | `TerraPainter` | 35 | 1 in 1 file | – |
| `biomes` | param | `Registry<Biome>` | 35 | 1 in 1 file | – |
| `wands` | param | `TerraWandItem` | 35 | 1 in 1 file | – |
| `event` | param | `PlayerInteractEvent` | 42 | 8 in 1 file | – |
| `targetKey` | local | `NamespacedKey` | 48 | 3 in 1 file | – |
| `clicked` | local | `Block` | 53 | 2 in 1 file | – |
| `player` | local | `Player` | 64 | 8 in 1 file | – |
| `now` | local | `long` | 72 | 2 in 1 file | – |
| `previous` | local | `Long` | 73 | 2 in 1 file | – |
| `target` | local | `Biome` | 78 | 2 in 1 file | – |
| `changed` | local | `int` | 86 | 1 in 1 file | – |
| `message` | local | `String` | 89 | 1 in 1 file | – |
| `exception` | param | `IllegalStateException` | 95 | 1 in 1 file | – |
| `event` | param | `PlayerQuitEvent` | 101 | 1 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/TerraformPlugin.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `wands` | field | `TerraWandItem` | 25 | 0 in 0 files | – |
| `biomes` | field | `Registry<Biome>` | 26 | 0 in 0 files | – |
| `command` | local | `PluginCommand` | 37 | 2 in 1 file | – |
| `label` | param | `String` | 45 | 0 in 0 files | – |
| `command` | param | `Command` | 45 | 0 in 0 files | – |
| `args` | param | `String[]` | 45 | 3 in 1 file | – |
| `sender` | param | `CommandSender` | 45 | 4 in 1 file | – |
| `name` | local | `String` | 58 | 1 in 1 file | – |
| `target` | local | `NamespacedKey` | 59 | 4 in 1 file | – |
| `command` | param | `Command` | 83 | 0 in 0 files | – |
| `sender` | param | `CommandSender` | 83 | 1 in 1 file | – |
| `alias` | param | `String` | 83 | 0 in 0 files | – |
| `args` | param | `String[]` | 83 | 2 in 1 file | – |
| `prefix` | local | `String` | 88 | 2 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/TerrainMerge.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `preserved` | param | `boolean` | 8 | 0 in 0 files | – |
| `expected` | param | `String` | 8 | 0 in 0 files | – |
| `block` | param | `String` | 8 | 0 in 0 files | – |
| `original` | param | `String` | 13 | 2 in 1 file | – |
| `previousExpected` | param | `String` | 14 | 2 in 1 file | – |
| `current` | param | `String` | 15 | 3 in 1 file | – |
| `target` | param | `String` | 16 | 3 in 1 file | – |
| `protectedColumn` | param | `boolean` | 17 | 1 in 1 file | – |
| `expected` | local | `String` | 22 | 2 in 1 file | – |

## src/main/java/nl/cainerietbroek/terraform/TerrainSelection.java

| Name | Kind | Type | Line | Used | Comment |
|---|---|---|---|---|---|
| `RADIUS` | const | `int` | 11 | 0 in 0 files | !TODO Make this a global constant |
| `z` | param | `int` | 13 | 0 in 0 files | – |
| `x` | param | `int` | 13 | 0 in 0 files | – |
| `x` | param | `int` | 15 | 0 in 0 files | – |
| `z` | param | `int` | 15 | 0 in 0 files | – |
| `centreX` | field | `double` | 17 | 0 in 0 files | – |
| `centreZ` | field | `double` | 18 | 0 in 0 files | – |
| `columns` | field | `List<Column>` | 19 | 0 in 0 files | – |
| `chunks` | field | `Set<ChunkPosition>` | 20 | 0 in 0 files | – |
| `centreZ` | param | `double` | 22 | 3 in 1 file | – |
| `centreX` | param | `double` | 22 | 3 in 1 file | – |
| `x` | local | `int` | 26 | 5 in 1 file | – |
| `z` | local | `int` | 29 | 5 in 1 file | – |
| `x` | param | `int` | 40 | 1 in 1 file | – |
| `z` | param | `int` | 40 | 1 in 1 file | – |
| `dx` | local | `double` | 41 | 2 in 1 file | – |
| `dz` | local | `double` | 42 | 2 in 1 file | – |
| `x` | param | `double` | 47 | 1 in 1 file | – |
| `z` | param | `double` | 47 | 1 in 1 file | – |
| `dx` | local | `double` | 48 | 2 in 1 file | – |
| `dz` | local | `double` | 49 | 2 in 1 file | – |
| `result` | local | `Set<ChunkPosition>` | 62 | 2 in 1 file | – |
| `chunk` | local | `ChunkPosition` | 64 | 2 in 1 file | – |
| `dx` | local | `int` | 65 | 3 in 1 file | – |
| `dz` | local | `int` | 66 | 3 in 1 file | – |
| `x` | param | `int` | 75 | 1 in 1 file | – |
| `z` | param | `int` | 75 | 1 in 1 file | – |

