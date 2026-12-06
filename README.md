# CR Terraform
This is a collaboration between Caine Rietbroek (repo owner), Quinten Keuvelaar, Jaymian Keuvelaar and Maartje Nootboom. 

## Idea
The idea of the plugin is to make the player be able to create an area around themselves where the biome changes to a custom-made one or to a standard one (in ealy versions). Eventually there will be a storyline added, music, custom assets and other things to make the new biome (dimension) feel alive.

## Milestones
- [x] 10x10 radius around player is turned into biome
- [ ] Biome dynamically changes depending on current biome
- [ ] Biome contains custom elements
- [ ] Biome activation animations
- [ ] Story is finished

## License
* **Code:** All source code in this repository is licensed under the [MIT License](LICENSE).
* **Artwork & Assets:** All textures, models, icons, logos, sounds, storylines, characters, languages, and other media files (located in `/assets` and `/resources`) are **All Rights Reserved**. You may not copy, modify, redistribute, or use these assets in other projects without explicit written permission.

## Version log
A log of versions and their changes, etc.

### 0.0.2
<!-- !TODO Support more biomes --> 
<!-- !TODO Player can stay INSIDE chaning area -->
<!-- !TODO Make faster regeneration -->
**Server admin** can get an item that changes a 10x10 radius around them to the selected biome.
Get an item by typing:
```bash
/terrawand <biome> # This resolves to the default -> plains
```
For example:
```bash
terrawand desert
```
gives an item that changes current biome to desert. Player is teleported *outside* biome-change area Currently supported biomes:
    - `plains` (Default for /terrawand with no argument)
    - `desert`
    - `forest`
    - `badlands`
    - `savanna`
    - `taiga`
    - `snowy_plains`

### 0.0.1
**Server admin** can get an item that changes the biome data of an area of 10 blocks around them. This is only *biome data* and does not replace blocks. 
