package family_fun_pack.gui.overlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import family_fun_pack.gui.MainGui;
import family_fun_pack.modules.WatermarkModule;

/* In game overlay, just labels of current states */

@SideOnly(Side.CLIENT)
public class OverlayGui extends Gui {

  private static final int BORDER = 0xff000000;
  private static final float OVERLAY_SCALE = 0.7f;
  private static int counter = 0;

  private final FontRenderer fontRenderer;

  private final Map<Integer, String> labels;
  private final ReadWriteLock labels_lock;

  private final int height;
  private WatermarkModule watermark;

  public OverlayGui() {
    this.zLevel = 1;
    this.fontRenderer = Minecraft.getMinecraft().fontRenderer;
    this.labels = new HashMap<Integer, String>();
    this.labels_lock = new ReentrantReadWriteLock();
    this.height = this.fontRenderer.FONT_HEIGHT + 4;
  }

  public void setWatermark(WatermarkModule watermark) {
    this.watermark = watermark;
  }

  private int drawOverlay() {
    int y = 4;
    this.labels_lock.readLock().lock();
    for(String l : this.labels.values()) {
      int width = this.fontRenderer.getStringWidth(l) + 4;
      int x1 = (int)(4f / OverlayGui.OVERLAY_SCALE);
      int y1 = (int)((float)y / OverlayGui.OVERLAY_SCALE);
      int x_end = (int)(4f / OverlayGui.OVERLAY_SCALE) + width;
      int y_end = (int)((float)y / OverlayGui.OVERLAY_SCALE) + this.height;

      GlStateManager.pushMatrix();
      GlStateManager.scale(OverlayGui.OVERLAY_SCALE, OverlayGui.OVERLAY_SCALE, OverlayGui.OVERLAY_SCALE);

      drawRect(x1, y1, x_end, y_end, MainGui.BACKGROUND_COLOR);
      drawRect(x1, y1, x_end, y1 + 1, OverlayGui.BORDER);
      drawRect(x1, y1, x1 + 1, y_end, OverlayGui.BORDER);
      drawRect(x1, y_end - 1, x_end, y_end, OverlayGui.BORDER);
      drawRect(x_end - 1, y1, x_end, y_end, OverlayGui.BORDER);
      this.drawString(this.fontRenderer, l, x1 + 2, y1 + 2, 0xffffffff);

      GlStateManager.popMatrix();

      y = y_end + 2;
    }
    this.labels_lock.readLock().unlock();
    return y;
  }

  @SubscribeEvent
  public void drawOverlay(RenderGameOverlayEvent.Text event) {
    int labelsBottom = this.drawOverlay();
    if (this.watermark != null && !Minecraft.getMinecraft().gameSettings.hideGUI) {
      this.watermark.render(this.fontRenderer, event.getResolution(), labelsBottom);
    }
  }

  public int addLabel(String label) {
    OverlayGui.counter++;
    if(OverlayGui.counter < 0) OverlayGui.counter = 0;
    int id = OverlayGui.counter;
    this.labels_lock.writeLock().lock();
    this.labels.put(id, label);
    this.labels_lock.writeLock().unlock();
    return id;
  }

  public void removeLabel(int id) {
    this.labels_lock.writeLock().lock();
    this.labels.remove(id);
    this.labels_lock.writeLock().unlock();
  }

  public void modifyLabel(int id, String label) {
    this.labels_lock.writeLock().lock();
    this.labels.put(id, label);
    this.labels_lock.writeLock().unlock();
  }

}
