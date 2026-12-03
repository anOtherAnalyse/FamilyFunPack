package family_fun_pack.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

final class PanelButton extends GuiButton {
  private final Runnable action;

  PanelButton(int x, int y, int width, String label, Runnable action) {
    super(0, x, y, width, 18, label);
    this.action = action;
  }

  void activate() {
    this.action.run();
  }

  @Override
  public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
    if (!this.visible) return;

    this.hovered = mouseX >= this.x && mouseX < this.x + this.width &&
        mouseY >= this.y && mouseY < this.y + this.height;
    int color = this.enabled && this.hovered ? 0xff384952 : 0xff29343c;
    drawRect(this.x, this.y, this.x + this.width, this.y + this.height, color);
    if (this.hovered && this.enabled) {
      drawRect(this.x, this.y, this.x + 2, this.y + this.height, MainGui.ACCENT);
    }
    this.drawCenteredString(mc.fontRenderer, mc.fontRenderer.trimStringToWidth(this.displayString, this.width - 8),
        this.x + this.width / 2, this.y + 5, this.enabled ? MainGui.LABEL_COLOR : MainGui.MUTED);
  }
}
