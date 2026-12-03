package family_fun_pack.gui;

import family_fun_pack.FamilyFunPack;
import family_fun_pack.commands.Command;
import family_fun_pack.gui.components.ActionButton;
import family_fun_pack.gui.interfaces.InfoItemGui;
import family_fun_pack.gui.interfaces.RightPanel;
import family_fun_pack.key.KeyListener;
import family_fun_pack.modules.CommandsModule;
import family_fun_pack.modules.Module;
import family_fun_pack.modules.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class MainGui extends GuiScreen {

  public static final int BACKGROUND_COLOR = 0xd8000000;
  public static final int LABEL_COLOR = 0xffeeeeee;
  public static final int BORDER_COLOR = 0xffbbbbbb;
  public static final int guiWidth = 150; // Coordinate system of the existing module editors
  public static final int guiHeight = 238;
  public static final int EDITOR_X = guiWidth + 16;
  public static final int EDITOR_WIDTH = 268;

  static final int ACCENT = 0xff70deba;
  static final int WARNING = 0xffffce72;
  static final int SURFACE = 0xff181d22;
  static final int MUTED = 0xffa4adb6;

  private static final int GAP = 6;
  private static final int HEADER = 22;
  private static final int ROW_HEIGHT = 18;
  private static final int TOP = 35;
  private static final int EDITOR_TOP = 12;
  private static final int EDITOR_HEIGHT = 240;

  private final Modules modules;
  private final KeyListener keys;
  private final Map<ModuleInfo.Category, Panel> panels = new EnumMap<>(ModuleInfo.Category.class);
  private int contentHeight;
  private int scroll;
  private long lastFrame;
  private RightPanel rightPanel;
  private GuiScreen editorReturn;
  private float editorScale;
  private float editorOffsetX;
  private float editorOffsetY;

  public MainGui(Modules modules, KeyListener keys) {
    this.modules = modules;
    this.keys = keys;
    for (ModuleInfo.Category category : ModuleInfo.Category.values()) {
      this.panels.put(category, new Panel(category.label));
    }
    for (ModuleInfo info : ModuleInfo.values()) {
      Module module = modules.getByClass(info.type);
      this.panels.get(info.category).rows.add(new Row(info.label, info.tooltip, module,
          () -> keys.toggle(module), () -> this.openSettings(this, module, info)));
    }
    this.addTool(ModuleInfo.Category.MISC, "Item Inspector", "Inspect inventory items and their data.",
        () -> this.openEditor(this, InfoItemGui.getMainGuiComponent().getAction()));
    this.addTool(ModuleInfo.Category.CLIENT, "Client Settings", "Edit the GUI bind and chat prefix.",
        () -> this.openSettings(this, null, null));
    this.addTool(ModuleInfo.Category.CLIENT, "Commands", "View the syntax of every registered command.",
        this::openCommands);
    this.addTool(ModuleInfo.Category.CLIENT, "About", "View the version and credits.", this::openAbout);
  }

  private void addTool(ModuleInfo.Category category, String label, String tooltip, Runnable action) {
    this.panels.get(category).rows.add(new Row(label, tooltip, null, action, action));
  }

  private void openSettings(GuiScreen parent, Module module, ModuleInfo info) {
    this.mc.displayGuiScreen(new SettingsGui(this, parent, this.keys, module, info));
  }

  private void openCommands() {
    CommandsModule module = (CommandsModule) this.modules.getByClass(CommandsModule.class);
    String prefix = FamilyFunPack.getClientConfig().getPrefix();
    List<String> entries = module.getCommands().getCommands().stream()
        .sorted(Comparator.comparing(Command::getName))
        .map(command -> prefix + command.usage().replace("\n", "\n" + prefix))
        .collect(Collectors.toList());
    this.mc.displayGuiScreen(new TextGui(this, "Commands", entries));
  }

  private void openAbout() {
    this.mc.displayGuiScreen(new TextGui(this, "About Family Fun Pack", Arrays.asList(
        "Family Fun Pack " + FamilyFunPack.VERSION + " | Minecraft 1.12.2",
        "Original mod by Bobeezz.",
        FamilyFunPack.UI_CREDIT + ".")));
  }

  @Override
  public void initGui() {
    int columns = MathHelper.clamp((this.width - GAP) / 132, 1, this.panels.size());
    int panelWidth = Math.min(166, (this.width - GAP * (columns + 1)) / columns);
    int left = (this.width - (panelWidth * columns + GAP * (columns - 1))) / 2;
    int x = left;
    int y = TOP;
    int rowHeight = 0;
    int index = 0;

    for (Panel panel : this.panels.values()) {
      panel.x = x;
      panel.y = y;
      panel.width = panelWidth;
      rowHeight = Math.max(rowHeight, panel.height());
      index++;
      if (index % columns == 0) {
        y += rowHeight + GAP;
        x = left;
        rowHeight = 0;
      } else {
        x += panelWidth + GAP;
      }
    }
    this.contentHeight = y + rowHeight + GAP;
    this.scroll = Math.min(this.scroll, this.maxScroll());
    this.lastFrame = Minecraft.getSystemTime();

    this.editorScale = Math.min(1f, Math.min((this.width - 16f) / EDITOR_WIDTH,
        (this.height - TOP - 6f) / EDITOR_HEIGHT));
    this.editorOffsetX = (this.width - EDITOR_WIDTH * this.editorScale) / 2f - EDITOR_X * this.editorScale;
    this.editorOffsetY = TOP - EDITOR_TOP * this.editorScale;
  }

  private int maxScroll() {
    return Math.max(0, this.contentHeight - this.height + 5);
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    this.drawDefaultBackground();
    if (this.rightPanel != null) {
      this.drawEditor(mouseX, mouseY, partialTicks);
      return;
    }

    drawRect(0, 0, this.width, TOP - 4, SURFACE);
    this.drawCenteredString(this.fontRenderer, FamilyFunPack.NAME, this.width / 2, 5, ACCENT);
    this.drawCenteredString(this.fontRenderer, "Left click: toggle  |  Right click: settings",
        this.width / 2, 18, MUTED);

    long now = Minecraft.getSystemTime();
    float step = MathHelper.clamp((now - this.lastFrame) / 130f, 0f, 1f);
    this.lastFrame = now;
    Row hovered = mouseY >= TOP ? this.findRow(mouseX, mouseY) : null;
    this.beginClip();
    try {
      for (Panel panel : this.panels.values()) {
        this.drawPanel(panel, hovered, step);
      }
    } finally {
      GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
    if (hovered != null) {
      String tooltip = hovered.tooltip;
      if (hovered.module != null && !hovered.module.canToggle()) tooltip += " Enter a world to use it.";
      this.drawHoveringText(this.fontRenderer.listFormattedStringToWidth(tooltip, Math.min(205, this.width - 24)),
          mouseX, mouseY);
    }
  }

  private void beginClip() {
    int scale = new ScaledResolution(this.mc).getScaleFactor();
    GL11.glEnable(GL11.GL_SCISSOR_TEST);
    GL11.glScissor(0, 0, this.mc.displayWidth, Math.max(0, this.mc.displayHeight - TOP * scale));
  }

  private void drawPanel(Panel panel, Row hovered, float step) {
    int y = panel.y - this.scroll;
    int right = panel.x + panel.width;
    drawRect(panel.x, y, right, y + HEADER, 0xff242e36);
    drawRect(panel.x, y, right, y + 1, ACCENT);
    this.drawString(this.fontRenderer, panel.title, panel.x + 7, y + 7, LABEL_COLOR);
    y += HEADER;

    for (Row row : panel.rows) {
      boolean enabled = row.module != null && row.module.isEnabled();
      float target = enabled ? 1f : 0f;
      row.highlight += MathHelper.clamp(target - row.highlight, -step, step);
      drawRect(panel.x, y, right, y + ROW_HEIGHT - 1, row == hovered ? 0xff303c46 : SURFACE);
      if (row.highlight > 0) {
        drawRect(panel.x, y, panel.x + 1 + Math.round(3 * row.highlight), y + ROW_HEIGHT - 1, ACCENT);
      }

      String status = row.module == null ? ">" : enabled ? "ON" : "OFF";
      int statusWidth = this.fontRenderer.getStringWidth(status);
      String label = this.fontRenderer.trimStringToWidth(row.label, panel.width - statusWidth - 18);
      this.drawString(this.fontRenderer, label, panel.x + 7, y + 5, LABEL_COLOR);
      this.drawString(this.fontRenderer, status, right - statusWidth - 6, y + 5, enabled ? ACCENT : MUTED);
      y += ROW_HEIGHT;
    }
  }

  private Row findRow(int x, int y) {
    if (y < TOP) return null;

    for (Panel panel : this.panels.values()) {
      int relativeY = y + this.scroll - panel.y - HEADER;
      if (x >= panel.x && x < panel.x + panel.width &&
          relativeY >= 0 && relativeY < panel.rows.size() * ROW_HEIGHT) {
        return panel.rows.get(relativeY / ROW_HEIGHT);
      }
    }
    return null;
  }

  void openEditor(GuiScreen parent, ActionButton action) {
    this.editorReturn = parent;
    action.onClick(this);
    if (this.mc.currentScreen != this) this.mc.displayGuiScreen(this);
  }

  public void setRightPanel(RightPanel panel) {
    this.rightPanel = panel;
  }

  private void drawEditor(int mouseX, int mouseY, float partialTicks) {
    drawRect(8, 6, 62, 24, SURFACE);
    this.drawString(this.fontRenderer, "< Back", 15, 11, LABEL_COLOR);
    this.drawCenteredString(this.fontRenderer, "Module options", this.width / 2, 11, ACCENT);
    GlStateManager.pushMatrix();
    try {
      GlStateManager.translate(this.editorOffsetX, this.editorOffsetY, 0f);
      GlStateManager.scale(this.editorScale, this.editorScale, 1f);
      this.rightPanel.drawScreen(this.editorX(mouseX), this.editorY(mouseY), partialTicks);
    } finally {
      GlStateManager.popMatrix();
    }
  }

  private int editorX(int x) {
    return MathHelper.floor((x - this.editorOffsetX) / this.editorScale);
  }

  private int editorY(int y) {
    return MathHelper.floor((y - this.editorOffsetY) / this.editorScale);
  }

  private void closeEditor() {
    GuiScreen parent = this.editorReturn;
    this.modules.save();
    this.reset();
    if (parent != null && parent != this) this.mc.displayGuiScreen(parent);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) {
      if (this.rightPanel != null) {
        this.rightPanel.mouseWheel(-Integer.signum(wheel));
      } else {
        this.scroll = MathHelper.clamp(this.scroll - Integer.signum(wheel) * ROW_HEIGHT, 0, this.maxScroll());
      }
    }
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
    if (this.rightPanel != null) {
      if (button == 0 && mouseX >= 8 && mouseX < 62 && mouseY >= 6 && mouseY < 24) {
        this.closeEditor();
      } else {
        this.rightPanel.mouseClicked(this.editorX(mouseX), this.editorY(mouseY), button);
      }
      return;
    }

    Row row = this.findRow(mouseX, mouseY);
    if (row == null) {
      if (this.keys.matchesOpener(button - 100)) this.mc.displayGuiScreen(null);
    } else if (button == 0) {
      row.primary.run();
    } else if (button == 1) {
      row.secondary.run();
    }
  }

  @Override
  protected void mouseReleased(int mouseX, int mouseY, int button) {
    if (this.rightPanel != null) {
      this.rightPanel.mouseReleased(this.editorX(mouseX), this.editorY(mouseY), button);
    }
  }

  @Override
  protected void keyTyped(char character, int code) throws IOException {
    if (code == Keyboard.KEY_ESCAPE || this.keys.matchesOpener(code)) {
      if (this.rightPanel != null) {
        this.closeEditor();
      } else {
        this.mc.displayGuiScreen(null);
      }
    } else if (this.rightPanel != null) {
      this.rightPanel.keyTyped(character, code);
    }
  }

  @Override
  public void updateScreen() {
    if (this.rightPanel != null) this.rightPanel.updateScreen();
  }

  @Override
  public void onGuiClosed() {
    if (this.rightPanel != null) {
      this.modules.save();
      this.reset();
    }
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }

  public void reset() {
    this.rightPanel = null;
    this.editorReturn = null;
  }

  private static final class Panel {
    private final String title;
    private final List<Row> rows = new ArrayList<>();
    private int x;
    private int y;
    private int width;

    private Panel(String title) {
      this.title = title;
    }

    private int height() {
      return HEADER + this.rows.size() * ROW_HEIGHT;
    }
  }

  private static final class Row {
    private final String label;
    private final String tooltip;
    private final Module module;
    private final Runnable primary;
    private final Runnable secondary;
    private float highlight;

    private Row(String label, String tooltip, Module module, Runnable primary, Runnable secondary) {
      this.label = label;
      this.tooltip = tooltip;
      this.module = module;
      this.primary = primary;
      this.secondary = secondary;
    }
  }
}
