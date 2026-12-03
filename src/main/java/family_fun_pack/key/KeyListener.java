package family_fun_pack.key;

import family_fun_pack.FamilyFunPack;
import family_fun_pack.gui.MainGui;
import family_fun_pack.modules.Module;
import family_fun_pack.modules.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

public final class KeyListener {

  private static final String CATEGORY = "clickgui";
  private static final int DEFAULT_OPENER = Keyboard.KEY_RSHIFT;

  private final Minecraft mc = Minecraft.getMinecraft();
  private final KeyBinding opener = new KeyBinding("Open GUI", DEFAULT_OPENER, FamilyFunPack.NAME);
  private final Configuration configuration;
  private final Property openerCode;
  private final Property openerModifier;
  private final Map<Module, ModuleBind> moduleKeys = new LinkedHashMap<>();
  private MainGui gui;

  public KeyListener(Modules modules) {
    this.configuration = modules.getConfiguration();
    this.openerCode = this.configuration.get(CATEGORY, "openKey", DEFAULT_OPENER);
    this.openerModifier = this.configuration.get(CATEGORY, "openModifier", KeyModifier.NONE.name());
    this.opener.setKeyModifierAndCode(KeyModifier.valueFromString(this.openerModifier.getString()),
        this.openerCode.getInt(DEFAULT_OPENER));
    // Forge reloads options.txt after mod initialization. Its native value takes precedence.
    ClientRegistry.registerKeyBinding(this.opener);

    Map<String, String[]> legacyKeys = this.readLegacyModuleKeys();
    for (Module module : modules.getModules()) {
      String[] oldBind = legacyKeys.get(module.getLabel());
      int code = Keyboard.KEY_NONE;
      KeyModifier modifier = KeyModifier.NONE;
      if (oldBind != null && !this.configuration.hasKey(module.getLabel(), "key")) {
        try {
          code = Integer.parseInt(oldBind[1]);
          if (oldBind.length == 3) modifier = KeyModifier.valueFromString(oldBind[2]);
        } catch (NumberFormatException ignored) {
          // Leave an invalid entry unassigned.
        }
      }
      Property key = this.configuration.get(module.getLabel(), "key", code);
      Property keyModifier = this.configuration.get(module.getLabel(), "keyModifier", modifier.name());
      this.moduleKeys.put(module, new ModuleBind(key, keyModifier));
    }
    this.configuration.save();
  }

  private Map<String, String[]> readLegacyModuleKeys() {
    Map<String, String[]> keys = new LinkedHashMap<>();
    File options = new File(this.mc.mcDataDir, "options.txt");
    if (!options.isFile()) return keys;

    try (BufferedReader reader = Files.newBufferedReader(options.toPath(), StandardCharsets.UTF_8)) {
      String line;
      while ((line = reader.readLine()) != null) {
        String[] parts = line.split(":", 3);
        if (parts.length < 2) continue;

        switch (parts[0]) {
          case "key_Search":
          case "key_Intercept Packets":
          case "key_Pumpkin Aura":
            keys.put(parts[0].substring(4), parts);
            break;
          default:
            break;
        }
      }
    } catch (IOException ignored) {
      // The mod configuration is usable even if an old options file cannot be read.
    }
    return keys;
  }

  public void setGui(MainGui gui) {
    this.gui = gui;
  }

  public boolean matchesOpener(int code) {
    return this.opener.isActiveAndMatches(code);
  }

  public String getOpenerName() {
    return this.opener.getKeyCode() == Keyboard.KEY_NONE ? "Unbound" : this.opener.getDisplayName();
  }

  public void setOpener(int code) {
    this.opener.setKeyModifierAndCode(KeyModifier.NONE, code);
    KeyBinding.resetKeyBindingArrayAndHash();
    this.mc.gameSettings.saveOptions();
    this.syncOpener();
  }

  public String getModuleKeyName(Module module) {
    ModuleBind bind = this.moduleKeys.get(module);
    return bind.code() == Keyboard.KEY_NONE ? "Unbound" : bind.modifier().getLocalizedComboName(bind.code());
  }

  public void setModuleKey(Module module, int code) {
    ModuleBind bind = this.moduleKeys.get(module);
    bind.key.set(code);
    bind.keyModifier.set(KeyModifier.NONE.name());
    this.configuration.save();
  }

  public boolean hasConflict(Module module) {
    boolean checkingOpener = module == null;
    int code = checkingOpener ? this.opener.getKeyCode() : this.moduleKeys.get(module).code();
    if (code == Keyboard.KEY_NONE) return false;

    for (Map.Entry<Module, ModuleBind> entry : this.moduleKeys.entrySet()) {
      if (entry.getKey() != module && entry.getValue().code() == code) return true;
    }
    for (KeyBinding binding : this.mc.gameSettings.keyBindings) {
      if (checkingOpener ? binding != this.opener && this.opener.conflicts(binding)
          : binding.getKeyCode() == code) return true;
    }
    return false;
  }

  public void toggle(Module module) {
    if (!module.canToggle()) return;

    module.toggle();
    module.save_state(this.configuration);
    this.configuration.save();
  }

  @SubscribeEvent
  public void onTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.END) this.syncOpener();
  }

  private void syncOpener() {
    int code = this.opener.getKeyCode();
    String modifier = this.opener.getKeyModifier().name();
    if (code != this.openerCode.getInt(DEFAULT_OPENER) || !modifier.equals(this.openerModifier.getString())) {
      this.openerCode.set(code);
      this.openerModifier.set(modifier);
      this.configuration.save();
    }
  }

  @SubscribeEvent
  public void onKey(InputEvent.KeyInputEvent event) {
    if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
      this.onPress(Keyboard.getEventKey());
    }
  }

  @SubscribeEvent
  public void onMouse(InputEvent.MouseInputEvent event) {
    if (Mouse.getEventButtonState() && Mouse.getEventButton() >= 0) {
      this.onPress(Mouse.getEventButton() - 100);
    }
  }

  private void onPress(int code) {
    if (code == Keyboard.KEY_NONE || this.mc.currentScreen != null || this.mc.player == null) return;

    if (this.matchesOpener(code)) {
      this.mc.displayGuiScreen(this.gui);
      return;
    }

    Module unmodifiedMatch = null;
    for (Map.Entry<Module, ModuleBind> entry : this.moduleKeys.entrySet()) {
      ModuleBind bind = entry.getValue();
      if (bind.code() != code) continue;

      KeyModifier modifier = bind.modifier();
      if (modifier == KeyModifier.NONE) {
        if (unmodifiedMatch == null) unmodifiedMatch = entry.getKey();
      } else if (modifier.isActive(KeyConflictContext.IN_GAME)) {
        this.toggle(entry.getKey());
        return;
      }
    }
    if (unmodifiedMatch != null) this.toggle(unmodifiedMatch);
  }

  private static final class ModuleBind {
    private final Property key;
    private final Property keyModifier;

    private ModuleBind(Property key, Property keyModifier) {
      this.key = key;
      this.keyModifier = keyModifier;
    }

    private int code() {
      return this.key.getInt(Keyboard.KEY_NONE);
    }

    private KeyModifier modifier() {
      return KeyModifier.valueFromString(this.keyModifier.getString());
    }
  }
}
