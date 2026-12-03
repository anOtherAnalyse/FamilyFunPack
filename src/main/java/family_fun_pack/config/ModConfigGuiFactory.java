package family_fun_pack.config;

import family_fun_pack.FamilyFunPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;

import java.util.Collections;
import java.util.Set;

public final class ModConfigGuiFactory implements IModGuiFactory {

  @Override
  public void initialize(Minecraft minecraft) {}

  @Override
  public boolean hasConfigGui() {
    return true;
  }

  @Override
  public GuiScreen createConfigGui(GuiScreen parent) {
    return new GuiConfig(parent, Collections.singletonList(
        new ConfigElement(FamilyFunPack.getClientConfig().getPrefixProperty())),
        FamilyFunPack.MODID, false, false, "Family Fun Pack - Client");
  }

  @Override
  public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
    return Collections.emptySet();
  }
}
