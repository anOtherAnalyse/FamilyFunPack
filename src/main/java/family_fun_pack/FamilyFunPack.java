package family_fun_pack;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import java.io.File;

import family_fun_pack.config.ClientConfig;
import family_fun_pack.gui.MainGui;
import family_fun_pack.gui.overlay.OverlayGui;
import family_fun_pack.key.KeyListener;
import family_fun_pack.modules.Modules;
import family_fun_pack.modules.WatermarkModule;
import family_fun_pack.network.NetworkHandler;

@Mod(modid = FamilyFunPack.MODID, name = FamilyFunPack.NAME, version = FamilyFunPack.VERSION,
    guiFactory = "family_fun_pack.config.ModConfigGuiFactory")
@SideOnly(Side.CLIENT)
public class FamilyFunPack
{
    public static final String MODID = "family_fun_pack";
    public static final String NAME = "Family Fun Pack";
    public static final String VERSION = "1.1.5";
    public static final String UI_CREDIT = "ClickGUI and modifications by Keplerqq";

    private static NetworkHandler networkHandler;
    private static Modules modules;
    private static OverlayGui overlay;
    private static KeyListener keyListener;
    private static MainGui mainGui;
    private static ClientConfig clientConfig;

    private File confFile;

    /* Get NetworkHandler, for registering packets listeners */
    public static NetworkHandler getNetworkHandler() {
      return FamilyFunPack.networkHandler;
    }

    /* Get all Modules */
    public static Modules getModules() {
      return FamilyFunPack.modules;
    }

    /* Overlay GUI */
    public static OverlayGui getOverlay() {
      return FamilyFunPack.overlay;
    }

    /* Main GUI */
    public static MainGui getMainGui() {
      return FamilyFunPack.mainGui;
    }

    public static ClientConfig getClientConfig() {
      return clientConfig;
    }

    /* Print message in chat */
    public static void printMessage(String msg, Object... args) {
      Minecraft.getMinecraft().ingameGUI.addChatMessage(ChatType.SYSTEM, new TextComponentString(TextFormatting.BLUE + "[FFP] " + TextFormatting.RESET + String.format(msg, args)));
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
      this.confFile = event.getSuggestedConfigurationFile();
    }

    @EventHandler
    public void init(FMLInitializationEvent event)
    {
      if(event.getSide() == Side.CLIENT) {

        // Init overlay
        FamilyFunPack.overlay = new OverlayGui();

        // Init network handler
        FamilyFunPack.networkHandler = new NetworkHandler();

        // load modules configuration
        FamilyFunPack.modules = new Modules(this.confFile);
        FamilyFunPack.clientConfig = new ClientConfig(modules.getConfiguration());
        FamilyFunPack.keyListener = new KeyListener(modules);
        MinecraftForge.EVENT_BUS.register(clientConfig);

        // register overlay
        overlay.setWatermark((WatermarkModule) modules.getByClass(WatermarkModule.class));
        MinecraftForge.EVENT_BUS.register(FamilyFunPack.overlay);

        // register network
        MinecraftForge.EVENT_BUS.register(FamilyFunPack.networkHandler);

        // Init Main GUI
        FamilyFunPack.mainGui = new MainGui(FamilyFunPack.modules, keyListener);
        FamilyFunPack.keyListener.setGui(FamilyFunPack.mainGui);

        // Register key listener
        MinecraftForge.EVENT_BUS.register(FamilyFunPack.keyListener);
      }
    }
}
