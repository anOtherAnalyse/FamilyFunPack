package family_fun_pack.modules;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.common.config.Configuration;

public final class WatermarkModule extends Module {

  private static final String TEXT = "FFP 1.1.5 Keplerqq";
  private static final int MARGIN = 4;
  private static final Corner DEFAULT_CORNER = Corner.TOP_LEFT;
  private static final Tint DEFAULT_TINT = Tint.MINT;

  private Corner corner = DEFAULT_CORNER;
  private Tint tint = DEFAULT_TINT;

  public WatermarkModule() {
    super("Watermark", "Shows Keplerqq on the in-game HUD.");
  }

  @Override
  protected void enable() {}

  @Override
  protected void disable() {}

  @Override
  public boolean defaultState() {
    return true;
  }

  @Override
  public void load(Configuration configuration) {
    super.load(configuration);
    this.corner = Corner.values()[configuration.getInt("corner", this.name, DEFAULT_CORNER.ordinal(), 0,
        Corner.values().length - 1, "Watermark corner")];
    this.tint = Tint.values()[configuration.getInt("color", this.name, DEFAULT_TINT.ordinal(), 0,
        Tint.values().length - 1, "Watermark color")];
  }

  @Override
  public void save(Configuration configuration) {
    super.save(configuration);
    configuration.get(this.name, "corner", DEFAULT_CORNER.ordinal()).set(this.corner.ordinal());
    configuration.get(this.name, "color", DEFAULT_TINT.ordinal()).set(this.tint.ordinal());
  }

  public void changeCorner() {
    this.corner = Corner.values()[(this.corner.ordinal() + 1) % Corner.values().length];
  }

  public void changeColor() {
    this.tint = Tint.values()[(this.tint.ordinal() + 1) % Tint.values().length];
  }

  public String getCornerLabel() {
    return this.corner.label;
  }

  public String getColorLabel() {
    return this.tint.label;
  }

  public void render(FontRenderer font, ScaledResolution resolution, int labelsBottom) {
    if (!this.isEnabled()) return;

    int x = this.corner.right ? resolution.getScaledWidth() - MARGIN - font.getStringWidth(TEXT) : MARGIN;
    int y = this.corner.bottom ? resolution.getScaledHeight() - MARGIN - font.FONT_HEIGHT : MARGIN;
    if (this.corner == Corner.TOP_LEFT) y = Math.max(y, labelsBottom);
    font.drawStringWithShadow(TEXT, x, y, this.tint.rgb);
  }

  private enum Corner {
    TOP_LEFT("Top left", false, false),
    TOP_RIGHT("Top right", true, false),
    BOTTOM_RIGHT("Bottom right", true, true),
    BOTTOM_LEFT("Bottom left", false, true);

    private final String label;
    private final boolean right;
    private final boolean bottom;

    Corner(String label, boolean right, boolean bottom) {
      this.label = label;
      this.right = right;
      this.bottom = bottom;
    }
  }

  private enum Tint {
    MINT("Mint", 0xff70deba),
    WHITE("White", 0xffffffff),
    BLUE("Blue", 0xff77c5ff),
    GOLD("Gold", 0xffffce72),
    PINK("Pink", 0xffffa9d2);

    private final String label;
    private final int rgb;

    Tint(String label, int rgb) {
      this.label = label;
      this.rgb = rgb;
    }
  }
}
