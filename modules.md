# Family Fun Pack Modules

Names and categories correspond to ClickGUI. Left-clicking toggles a module, while right-clicking opens settings, keybind options, and **Information**. Command syntax can be found in [commands.md](commands.md); the examples below use the default `.` prefix.

## Combat

| Module | Function |
| --- | --- |
| **Bow Bomb** | Modifies the velocity and damage of horizontal bow shots. The effect depends on world or server behavior. |
| **Pumpkin Aura** | Automates placement in pumpkin PvP mode. **Module options** provides settings such as range, damage thresholds, and rendering options. |

## Render

| Module | Function |
| --- | --- |
| **True Durability** | Displays true durability in the item tooltip and highlights unbreakable items with a red glow. |
| **Advanced Search** | Highlights matching blocks in loaded chunks. **Module options** provides color, tracer lines, block properties, and NBT filters. For example, you can select player heads while excluding mob heads. |
| **Pig POV** | Lowers the camera to pig eye level. This setting remains active for the current session and resets upon disconnecting. |
| **Track Teleports** | Prints the destination coordinates of entities teleporting outside the client's render distance in chat. |

## Packet / Exploit

| Module | Function |
| --- | --- |
| **Packets Canceling** | Allows configuring separate filters for incoming and outgoing packets in **Module options**. |
| **Portal Invulnerability** | Keeps the client in a portal-transition state. Independent movement is restricted while in this state. |
| **Silent Close** | Hides the container screen while preserving the ability to reopen it. Use `.reopen` while the container session is still available. |

## Misc

| Module | Function |
| --- | --- |
| **Book Formatting** | Adds colors and formatting options for pages and the title on the book editing screen. |
| **Stalker** | Displays notifications about the activity of players on your watchlist. `.stalk <player>` adds or removes an entry from the list. |
| **Ignore Players** | Locally hides recognized messages from players on your ignore list. `.ignore <player>` adds or removes an entry from the list. Disabling the module preserves the list. |
| **Undead** | Hides the death screen. To respawn your character, use `.respawn`. |

**Item Inspector** in this category opens a view of inventory item data.

## Client

| Module | Function |
| --- | --- |
| **FFP Commands** | Recognizes commands entered with the configured prefix. In the module options, you can toggle the display of coordinates returned by commands that support this feature. |
| **Watermark** | Displays `Keplerqq` on the HUD. Module settings allow choosing the color and screen corner. |

**Client Settings** contains the GUI keybind, prefix field, and watermark toggle. **Commands** displays command syntax, and **About** shows the version and authors.