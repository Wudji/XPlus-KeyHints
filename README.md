# XPlus KeyHints

XPlus KeyHints is a fully configurable client-side Minecraft keyboard tutorial mod. It adds a key hint page which opens when a player first enters a world. After they finish or skip it, the mod remembers that they have seen it. Players can reopen it from **Options → Controls → Key Hints**. 

The reason I made this mod is that players kept asking me about the key bindings in my modpack, and I just couldn't take it anymore, so I made this mod😂.

<div align="center">
<img height="556" width="1000" src="wiki/showcase.gif"/>
</div>

## Links

| Link Type    | Link                                                        |
| ------------ | ----------------------------------------------------------- |
| CurseForge   | https://www.curseforge.com/minecraft/mc-mods/xplus-keyhints |
| Modrinth     | https://modrinth.com/mod/xplus-keyhints                     |
| MCMOD(ZH_CN) | https://www.mcmod.cn/class/834114.html                      |

## Installation

Install the loader for your Minecraft version. Place the matching XPlus KeyHints JAR and any required mods in your instance's `mods/` folder.

| Minecraft | Required dependency | Optional dependency |
| --- | --- | --- |
| Fabric 26.3-1.20.1 | Fabric API | Mod Menu, MaLiLib* |
| Neoforge 26.3-1.20.1 | — | — |
| Forge 1.20.1 | — | — |

*XPlus KeyHints supports keys registered by MaLiLib.

## Configuration Options

- **Tutorial pages.** Choose how many pages to show, give them titles, and arrange their key hints.
- **Live key bindings.** Display the player's current keys for Minecraft and other mods. Fabric builds can also read shortcuts registered through MaLiLib. Customize each action's displayed name and description.
- **Custom shortcuts.** Show single keys or combinations such as `Ctrl + K`, including shortcuts that do not appear in Minecraft's Controls menu.
- **Translations.** Provide localized page titles, action names, and descriptions that follow the player's game language.
- **Image and GIF previews.** Attach a demonstration to a hint. It appears when the player hovers over the keycap or the hint card. The mod includes previews for Jump, Sprint, Open Inventory, and Open Chat.
- **Developer mode.** Use `developerId` to show the tutorial on every world entry for a specified player.
- **Button textures.** Customize each KeyHints button through a resource pack, with separate textures for its normal, focused or hovered, and disabled states.

Configuration files are stored in `config/xplus_keyhint/`. For file formats and step-by-step examples, see the [XPlus KeyHints Wiki](https://github.com/Wudji/XPlus-KeyHints/wiki).

## Debug Screen

Open the debug screen from Mod Menu on Fabric or from the built-in Mods menu on NeoForge and Forge. It opens the tutorial on demand and captures physical key IDs, key combinations, and matching registered action IDs for use in configuration.

## Development

Run `./gradlew build` to build the mod or `./gradlew runClient` to start the development client. On Windows, use `.\gradlew.bat`. The editable SVG artwork is in `art/`.
