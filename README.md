![ClickGUI](clickgui.jpg)
# Family Fun Pack — ClickGUI

Family Fun Pack is a client-side mod for **Minecraft 1.12.2** and **Forge 14.23.5.2847**. This update adds graphical access to modules and their configurations, along with keyboard and mouse keybinds. Commands can still be entered in chat.

## Installation

1. Launch Minecraft 1.12.2 with Forge 14.23.5.2847.
2. Copy `family_fun_pack-1.1.6.jar` from [`build/libs/`](build/libs/) to the `mods` folder of your Forge instance.
3. Join a world and press **Right Shift (`RSHIFT`)**. This is the default keybind for fresh configurations. You can check the current keybind under **Options → Controls → Family Fun Pack → Open ClickGUI**.

## Using ClickGUI

- **Left-clicking** a module toggles its state. **Right-clicking** opens settings, keybind options, and **Information** with a description and usage example. Hovering over a module displays a short description.
- To set a keybind, click the bind button and wait for `Listening...`. Press the desired key or mouse button. Pressing **Esc** or **Delete** while listening clears the assignment.
- In **Client → Client Settings**, you can change the GUI keybind, edit the command prefix, and toggle the watermark. The GUI keybind is synchronized with the **Controls** menu.
- The default command prefix is `.`. You can also change it under **Mods → Family Fun Pack → Config**. Both screens save the same value. After changing the prefix to `==`, type `==help` instead of `.help`, for example.
- **Client → Commands** displays the syntax for all 37 registered commands using the current prefix. **Client → About** displays the version and authors.
- **Client → Watermark** displays `Keplerqq` on the HUD. Right-clicking opens corner and color selection.

See the [module list](modules.md) and [command list](commands.md).

## Building

Use **JDK 8**. In the `FamilyFunPack` directory, set `JAVA_HOME` to your JDK 8 directory and run the Gradle wrapper:

```powershell
.\gradlew.bat clean build
```

Output: `build/libs/family_fun_pack-1.1.6.jar`. This file was tested on Forge 14.23.5.2847 in a single-player world. Keybinds, settings synchronization, prefix changes, and configuration persistence after restart have been verified.

## Credits

- **Bobeezz** — original Family Fun Pack.
- **Keplerqq** — ClickGUI and the modifications described in this README.
