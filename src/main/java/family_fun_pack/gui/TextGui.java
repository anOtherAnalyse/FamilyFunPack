package family_fun_pack.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class TextGui extends GuiScreen {
  private final GuiScreen parent;
  private final String title;
  private final List<String> paragraphs;
  private final List<String> lines = new ArrayList<>();
  private int scroll;
  private int left;
  private int boxWidth;
  private int lineHeight;
  private int visibleLines;

  TextGui(GuiScreen parent, String title, List<String> paragraphs) {
    this.parent = parent;
    this.title = title;
    this.paragraphs = paragraphs;
  }

  @Override
  public void initGui() {
    this.boxWidth = Math.min(360, this.width - 16);
    this.left = (this.width - this.boxWidth) / 2;
    this.lineHeight = this.fontRenderer.FONT_HEIGHT + 3;
    this.visibleLines = Math.max(1, (this.height - 58) / this.lineHeight);
    this.lines.clear();
    for (String paragraph : this.paragraphs) {
      this.lines.addAll(this.fontRenderer.listFormattedStringToWidth(paragraph, this.boxWidth - 22));
      this.lines.add("");
    }
    if (!this.lines.isEmpty()) this.lines.remove(this.lines.size() - 1);
    this.scrollBy(0);
    this.buttonList.clear();
    this.buttonList.add(new PanelButton(this.left + 8, this.height - 26, 60, "< Back",
        () -> this.mc.displayGuiScreen(this.parent)));
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    this.drawDefaultBackground();
    drawRect(this.left, 6, this.left + this.boxWidth, this.height - 4, MainGui.SURFACE);
    drawRect(this.left, 6, this.left + this.boxWidth, 7, MainGui.ACCENT);
    this.drawCenteredString(this.fontRenderer, this.title, this.width / 2, 15, MainGui.ACCENT);
    for (int i = 0; i < this.visibleLines && i + this.scroll < this.lines.size(); i++) {
      this.drawString(this.fontRenderer, this.lines.get(i + this.scroll), this.left + 8,
          31 + i * this.lineHeight, MainGui.LABEL_COLOR);
    }
    if (this.lines.size() > this.visibleLines) {
      this.drawString(this.fontRenderer, "Scroll for more", this.left + this.boxWidth - 86,
          this.height - 21, MainGui.MUTED);
    }
    super.drawScreen(mouseX, mouseY, partialTicks);
  }

  private void scrollBy(int amount) {
    this.scroll = MathHelper.clamp(this.scroll + amount, 0, Math.max(0, this.lines.size() - this.visibleLines));
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    this.scrollBy(-Integer.signum(Mouse.getEventDWheel()) * 3);
  }

  @Override
  protected void keyTyped(char character, int code) {
    switch (code) {
      case Keyboard.KEY_ESCAPE:
        this.mc.displayGuiScreen(this.parent);
        break;
      case Keyboard.KEY_UP:
        this.scrollBy(-1);
        break;
      case Keyboard.KEY_DOWN:
        this.scrollBy(1);
        break;
      case Keyboard.KEY_PRIOR:
        this.scrollBy(-this.visibleLines);
        break;
      case Keyboard.KEY_NEXT:
        this.scrollBy(this.visibleLines);
        break;
      default:
        break;
    }
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    ((PanelButton) button).activate();
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }
}
