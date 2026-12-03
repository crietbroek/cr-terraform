# Functions of cr-terraform

Generated 2026-12-03 by `:Export fns`: 29 functions in 8 files (29 method).

## src/main/java/nl/cainerietbroek/terraform/Helpers/GenerationWorlds.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `GenerationWorlds` | `public GenerationWorlds(JavaPlugin plugin)` | – | `plugin: JavaPlugin` | 29 | 0 in 0 files | – |
| `baseline` | `public World baseline(World original) throws IOException` | `World` | `original: World` | 33 | 0 in 0 files | – |
| `target` | `public World target(World original, Biome biome) throws IOException` | `World` | `original: World, biome: Biome` | 37 | 0 in 0 files | – |
| `signature` | `public static String signature(World original)` | `String` | `original: World` | 55 | 0 in 0 files | Iddentifies reference data saved on destination chunks |
| `get` | `private World get(World original, Biome biome) throws IOException` | `World` | `original: World, biome: Biome` | 72 | 0 in 0 files | – |
| `close` | `@Override public void close()` | `void` | – | 150 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/Helpers/SingleBiomeProvider.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `SingleBiomeProvider` | `public SingleBiomeProvider(Biome biome)` | – | `biome: Biome` | 16 | 0 in 0 files | – |
| `getBiome` | `@Override public Biome getBiome(WorldInfo worldInfo, int x, int y, int z)` | `Biome` | `worldInfo: WorldInfo, x: int, y: int, z: int` | 21 | 0 in 0 files | – |
| `getBiomes` | `@Override public List<Biome> getBiomes(WorldInfo worldInfo)` | `List<Biome>` | `worldInfo: WorldInfo` | 26 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerraPainter.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `paint` | `public int paint(Location centre, Biome target)` | `int` | `centre: Location, target: Biome` | 22 | 0 in 0 files | – |
| `columnsAround` | `private List<Column> columnsAround(double centreX, double centreZ)` | `List<Column>` | `centreX: double, centreZ: double` | 68 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerraWandItem.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `TerraWandItem` | `public TerraWandItem(JavaPlugin plugin)` | – | `plugin: JavaPlugin` | 22 | 0 in 0 files | – |
| `create` | `public ItemStack create(NamespacedKey target)` | `ItemStack` | `target: NamespacedKey` | 27 | 0 in 0 files | – |
| `targetOf` | `public NamespacedKey targetOf(ItemStack item)` | `NamespacedKey` | `item: ItemStack` | 51 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerraWandListener.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `TerraWandListener` | `public TerraWandListener(TerraWandItem wands, TerraPainter painter, Registry<Biome> biomes)` | – | `wands: TerraWandItem, painter: TerraPainter, biomes: Registry<Biome>` | 35 | 0 in 0 files | – |
| `onInteract` | `@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true) public void onInteract(PlayerInteractEvent event)` | `void` | `event: PlayerInteractEvent` | 42 | 0 in 0 files | – |
| `onQuit` | `@EventHandler public void onQuit(PlayerQuitEvent event)` | `void` | `event: PlayerQuitEvent` | 101 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerraformPlugin.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `onEnable` | `@Override public void onEnable()` | `void` | – | 29 | 0 in 0 files | – |
| `onCommand` | `@Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args)` | `boolean` | `sender: CommandSender, command: Command, label: String, args: String[]` | 45 | 0 in 0 files | – |
| `onTabComplete` | `@Override public List<String> onTabComplete( CommandSender sender, Command command, String alias, String[] args)` | `List<String>` | `sender: CommandSender, command: Command, alias: String, args: String[]` | 82 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerrainMerge.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `TerrainMerge` | `private TerrainMerge()` | – | – | 10 | 0 in 0 files | – |
| `decide` | `public static Decision decide( String original, String previousExpected, String current, String target, boolean protectedColumn)` | `Decision` | `original: String, previousExpected: String, current: String, target: String, protectedColumn: boolean` | 12 | 0 in 0 files | – |

## src/main/java/nl/cainerietbroek/terraform/TerrainSelection.java

| Name | Signature | Output | Input | Line | Used | Comment |
|---|---|---|---|---|---|---|
| `TerrainSelection` | `public TerrainSelection(double centreX, double centreZ)` | – | `centreX: double, centreZ: double` | 22 | 0 in 0 files | – |
| `containsColumn` | `public boolean containsColumn(int x, int z)` | `boolean` | `x: int, z: int` | 40 | 0 in 0 files | – |
| `near` | `public boolean near(double x, double z)` | `boolean` | `x: double, z: double` | 47 | 0 in 0 files | – |
| `columns` | `public List<Column> columns()` | `List<Column>` | – | 53 | 0 in 0 files | – |
| `chunks` | `public Set<ChunkPosition> chunks()` | `Set<ChunkPosition>` | – | 57 | 0 in 0 files | – |
| `chunksWithHalo` | `public List<ChunkPosition> chunksWithHalo()` | `List<ChunkPosition>` | – | 61 | 0 in 0 files | – |
| `chunkOf` | `public static ChunkPosition chunkOf(int x, int z)` | `ChunkPosition` | `x: int, z: int` | 75 | 0 in 0 files | – |

