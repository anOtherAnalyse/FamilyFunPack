package family_fun_pack.gui;

import family_fun_pack.FamilyFunPack;
import family_fun_pack.config.ClientConfig;
import family_fun_pack.key.KeyListener;
import family_fun_pack.modules.CommandsModule;
import family_fun_pack.modules.Module;
import family_fun_pack.modules.WatermarkModule;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.Arrays;

final class SettingsGui extends GuiScreen {
  private final MainGui main;
  private final GuiScreen parent;
  private final KeyListener keys;
  private final Module module;
  private final ModuleInfo info;

  private PanelButton bindButton;
  private PanelButton toggleButton;
  private PanelButton cornerButton;
  private PanelButton colorButton;
  private PanelButton coordinatesButton;
  private GuiTextField prefixField;
  private boolean listening;
  private String prefixMessage;
  private int left;
  private int top;
  private int boxWidth;

  SettingsGui(MainGui main, GuiScreen parent, KeyListener keys, Module module, ModuleInfo info) {
    this.main = main;
    this.parent = parent;
    this.keys = keys;
    this.module = module;
    this.info = info;
  }

  @Override
  public void initGui() {
    this.boxWidth = Math.min(256, this.width - 16);
    this.left = (this.width - this.boxWidth) / 2;
    this.top = Math.max(4, (this.height - 152) / 2);
    this.buttonList.clear();

    this.bindButton = this.addButton(this.top + 24, "", () -> {
      this.listening = true;
      if (this.prefixField != null) this.prefixField.setFocused(false);
    });

    if (this.module == null) {
      this.initClient();
    } else {
      this.initModule();
    }
    this.addButton(this.top + 128, "< Back", () -> this.mc.displayGuiScreen(this.parent));
  }

  private void initClient() {
    Keyboard.enableRepeatEvents(true);
    String draft = this.prefixField == null ? FamilyFunPack.getClientConfig().getPrefix() : this.prefixField.getText();
    this.prefixField = new GuiTextField(0, this.fontRenderer, this.left + 8, this.top + 66, this.boxWidth - 68, 18);
    this.prefixField.setMaxStringLength(ClientConfig.PREFIX_LENGTH);
    this.prefixField.setText(draft);
    this.buttonList.add(new PanelButton(this.left + this.boxWidth - 56, this.top + 66, 48, "Apply", this::applyPrefix));
    this.toggleButton = this.addButton(this.top + 106, "", () -> this.keys.toggle(this.getWatermark()));
  }

  private void initModule() {
    if (this.module instanceof WatermarkModule) {
      WatermarkModule watermark = (WatermarkModule) this.module;
      int half = (this.boxWidth - 20) / 2;
      this.cornerButton = new PanelButton(this.left + 8, this.top + 66, half, "", () -> {
        watermark.changeCorner();
        this.saveWatermark(watermark);
      });
      this.colorButton = new PanelButton(this.left + this.boxWidth - half - 8, this.top + 66, half, "", () -> {
        watermark.changeColor();
        this.saveWatermark(watermark);
      });
      this.buttonList.add(this.cornerButton);
      this.buttonList.add(this.colorButton);
    } else if (this.module instanceof CommandsModule) {
      this.coordinatesButton = this.addButton(this.top + 66, "",
          FamilyFunPack.getClientConfig()::toggleCommandCoordinates);
    } else {
      MainGuiComponent child = this.module.getChild();
      if (child != null) {
        this.addButton(this.top + 66, "Module options >", () -> this.main.openEditor(this, child.getAction()));
      }
    }
    this.addButton(this.top + 87, "Information >", this::openInfo);
    this.toggleButton = this.addButton(this.top + 106, "", () -> this.keys.toggle(this.module));
  }

  private WatermarkModule getWatermark() {
    return (WatermarkModule) FamilyFunPack.getModules().getByClass(WatermarkModule.class);
  }

  private void saveWatermark(WatermarkModule module) {
    module.save(FamilyFunPack.getModules().getConfiguration());
    FamilyFunPack.getModules().getConfiguration().save();
  }

  private PanelButton addButton(int y, String label, Runnable action) {
    PanelButton button = new PanelButton(this.left + 8, y, this.boxWidth - 16, label, action);
    this.buttonList.add(button);
    return button;
  }

  private void openInfo() {
    String prefix = FamilyFunPack.getClientConfig().getPrefix();
    this.mc.displayGuiScreen(new TextGui(this, this.info.label, Arrays.asList(
        this.info.description, "Example: " + this.info.example.replace("%s", prefix))));
  }

  private void applyPrefix() {
    String value = this.prefixField.getText();
    if (!ClientConfig.isValidPrefix(value)) {
      this.prefixMessage = "Use 1-8 characters without spaces.";
      return;
    }
    FamilyFunPack.getClientConfig().savePrefix(value);
    this.prefixMessage = "Prefix saved.";
  }

  private void acceptBind(int code) {
    this.listening = false;
    if (this.module == null) {
      this.keys.setOpener(code);
    } else {
      this.keys.setModuleKey(this.module, code);
    }
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    this.drawDefaultBackground();
    drawRect(this.left, this.top, this.left + this.boxWidth, this.top + 152, MainGui.SURFACE);
    drawRect(this.left, this.top, this.left + this.boxWidth, this.top + 1, MainGui.ACCENT);
    this.drawCenteredString(this.fontRenderer, this.info == null ? "Client Settings" : this.info.label,
        this.width / 2, this.top + 8, MainGui.ACCENT);

    String bind = this.module == null ? this.keys.getOpenerName() : this.keys.getModuleKeyName(this.module);
    String bindLabel = this.module == null ? "Open ClickGUI: " : "Keybind: ";
    this.bindButton.displayString = this.listening ? "Listening..." : bindLabel + bind;
    if (this.listening || this.keys.hasConflict(this.module)) {
      String hint = this.listening ? "Press a key or button. Esc / Delete clears." : "This bind conflicts with another control.";
      this.drawCenteredString(this.fontRenderer, hint, this.width / 2, this.top + 45, MainGui.WARNING);
    }

    Module toggle = this.module == null ? this.getWatermark() : this.module;
    this.toggleButton.displayString = (this.module == null ? "Watermark: " : "Module: ") + (toggle.isEnabled() ? "ON" : "OFF");
    this.toggleButton.enabled = toggle.canToggle();
    if (this.prefixField != null) {
      this.drawString(this.fontRenderer, "Chat command prefix", this.left + 8, this.top + 55, MainGui.MUTED);
      this.prefixField.drawTextBox();
      if (this.prefixMessage != null) {
        this.drawString(this.fontRenderer, this.prefixMessage, this.left + 8, this.top + 89, MainGui.MUTED);
      }
    }
    if (this.module instanceof WatermarkModule) {
      WatermarkModule watermark = (WatermarkModule) this.module;
      this.cornerButton.displayString = "Position: " + watermark.getCornerLabel();
      this.colorButton.displayString = "Color: " + watermark.getColorLabel();
    }
    if (this.coordinatesButton != null) {
      this.coordinatesButton.displayString = "Show command coordinates: "
          + (FamilyFunPack.getClientConfig().showCommandCoordinates() ? "ON" : "OFF");
    }
    super.drawScreen(mouseX, mouseY, partialTicks);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    ((PanelButton) button).activate();
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
    if (this.listening) {
      this.acceptBind(button - 100);
      return;
    }
    if (this.prefixField != null) this.prefixField.mouseClicked(mouseX, mouseY, button);
    super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public void handleKeyboardInput() throws IOException {
    if (this.listening) {
      if (Keyboard.getEventKeyState()) this.keyTyped(Keyboard.getEventCharacter(), Keyboard.getEventKey());
      return;
    }
    super.handleKeyboardInput();
  }

  @Override
  protected void keyTyped(char character, int code) throws IOException {
    if (this.listening) {
      if (!Keyboard.isRepeatEvent() && code != Keyboard.KEY_NONE) {
        this.acceptBind(code == Keyboard.KEY_ESCAPE || code == Keyboard.KEY_DELETE ? Keyboard.KEY_NONE : code);
      }
      return;
    }
    if (code == Keyboard.KEY_ESCAPE) {
      this.mc.displayGuiScreen(this.parent);
    } else if (this.prefixField != null && this.prefixField.isFocused()) {
      if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER) {
        this.applyPrefix();
      } else if (this.prefixField.textboxKeyTyped(character, code)) {
        this.prefixMessage = null;
      }
    } else if (this.keys.matchesOpener(code)) {
      this.mc.displayGuiScreen(null);
    }
  }

  @Override
  public void updateScreen() {
    if (this.prefixField != null) this.prefixField.updateCursorCounter();
  }

  @Override
  public void onGuiClosed() {
    this.listening = false;
    if (this.prefixField != null) Keyboard.enableRepeatEvents(false);
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }
}
