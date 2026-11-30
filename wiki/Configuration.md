# Configuration

## Configuration files

Start Minecraft once to create these files in the current instance. Use UTF-8 JSON. Reopen the tutorial after editing a file to load the changes.

```text
config/xplus_keyhint/
├── tutorial.json
├── lang/
│   ├── en_us.json
│   └── zh_cn.json
└── media/
```

Put your own images and GIFs in `media/`. Existing configuration files are kept when the mod is updated.

## tutorial.json

| Field | Type | Purpose |
| --- | --- | --- |
| `developerId` | String | Minecraft player name matched without regard to case. That player sees the tutorial on every world entry. Leave it empty for the normal first-entry behavior. |
| `defaultLanguage` | String | Fallback language file name without `.json`. The default is `en_us`. |
| `pages` | Array of page objects | At least one page. The array order is the order shown in the tutorial. |

### Page fields

| Field | Type | Purpose |
| --- | --- | --- |
| `name` | String | Literal page title and fallback for `nameKey`. |
| `nameKey` | String | Optional key for the page title in a language file. |
| `hints` | Array of hint objects | Hints in display order. |

### Hint fields

| Field | Type | Purpose |
| --- | --- | --- |
| `binding` | String | An action ID registered by Minecraft or another Fabric mod, such as `key.jump`. The tutorial reads the player's current key for this action. |
| `keys` | Array of strings | Fixed keys for a manual hint. With `binding`, these are additional keys shown alongside the current binding. |
| `name` | String | Literal action name. For a registered action, it can replace the game's action name in the tutorial. |
| `nameKey` | String | Optional translation key for the action name. |
| `description` | String | Literal action description. |
| `descriptionKey` | String | Optional translation key for the action description. |
| `preview` | String | Optional image or GIF path. Use a file path relative to `media/` or a namespaced resource ID. |

For fixed key hints, `["K"]`, `["Ctrl", "K"]`, and `["Ctrl+K"]` are valid forms. You can also use Minecraft key IDs, such as `["key.keyboard.left.control", "key.keyboard.k"]`. A combination displays all its keys together.

## Configure a tutorial

### 1. Add a registered action

Add a hint with `binding` set to the action ID. For example, `key.sprint` follows any changes the player makes to the sprint key in Controls. Add `name` and `description` to give the action a different name and description in the tutorial.

If you do not know the action ID, open the mod's debug page in Mod Menu, select **Start Listening**, and press the key in the game. Return to the debug page to read the registered action ID.

### 2. Describe an unregistered shortcut

Use `keys` for shortcuts that do not appear in Minecraft's key bindings. For example, `["Ctrl", "K"]` can describe a shader shortcut. Add its action name and description. Change the keys in this file if the modpack uses a different shortcut.

The debug page also shows physical key IDs. Click an event row to copy its key ID or combination, then paste it as a string inside the `keys` array.

### 3. Add a demonstration

Add a `preview` field to the hint. For a local file at `config/xplus_keyhint/media/shaders.gif`, use `"preview": "shaders.gif"`. The demonstration appears when you hover over the key or its hint card.

The following resource IDs can be used directly.

| Action | Resource ID |
| --- | --- |
| Jump | `xplus_keyhints:media/jump.gif` |
| Sprint | `xplus_keyhints:media/sprint.gif` |
| Open Inventory | `xplus_keyhints:media/inventory.png` |
| Open Chat | `xplus_keyhints:media/chat.gif` |

To add sprint and chat previews to an existing configuration, add the corresponding `preview` field to the hints with `binding` set to `key.sprint` and `key.chat`.

### 4. Add pages and translations

Copy a page object inside `pages` to add a page. Set the page title with `name` or use `nameKey` to read the title from a language file. The following example contains two pages and uses both binding types.

```json
{
  "developerId": "",
  "defaultLanguage": "en_us",
  "pages": [
    {
      "nameKey": "page.movement",
      "name": "Movement",
      "hints": [
        {
          "binding": "key.sprint",
          "name": "Sprint",
          "description": "Sprint while moving forward.",
          "preview": "xplus_keyhints:media/sprint.gif"
        }
      ]
    },
    {
      "name": "Other controls",
      "hints": [
        {
          "binding": "key.chat",
          "name": "Open Chat",
          "description": "Open the chat input.",
          "preview": "xplus_keyhints:media/chat.gif"
        },
        {
          "keys": ["Ctrl", "K"],
          "nameKey": "shaders.name",
          "descriptionKey": "shaders.description",
          "preview": "shaders.gif"
        }
      ]
    }
  ]
}
```

Each language file is a flat JSON object whose keys map to strings. Add or update these entries in `config/xplus_keyhint/lang/en_us.json`.

```json
{
  "page.movement": "Movement",
  "shaders.name": "Toggle Shaders",
  "shaders.description": "Switch the shader effect on or off."
}
```

To support another language, create a file named after its Minecraft language code and use the same keys. For each value, the tutorial checks the current game language, then `defaultLanguage`, then the literal text in `tutorial.json`. A registered hint with no configured action name uses the game's action name.
