package family_fun_pack.config;

import family_fun_pack.FamilyFunPack;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.regex.Pattern;

public final class ClientConfig {

  public static final String DEFAULT_PREFIX = ".";
  public static final int PREFIX_LENGTH = 8;
  private static final Pattern PREFIX_PATTERN = Pattern.compile("[^\\s\\p{Z}\\p{Cc}§]{1,8}");

  private final Configuration configuration;
  private final Property prefix;
  private final Property commandCoordinates;

  public ClientConfig(Configuration configuration) {
    this.configuration = configuration;
    this.prefix = configuration.get("FFP Commands", "escape", DEFAULT_PREFIX,
        "Prefix for local chat commands: one to eight characters without spaces.");
    this.prefix.setValidationPattern(PREFIX_PATTERN);
    this.prefix.setLanguageKey("family_fun_pack.config.prefix");
    this.commandCoordinates = configuration.get("commands", "showDebugInfo", true);
    this.savePrefix(this.getPrefix());
  }

  public static boolean isValidPrefix(String value) {
    return PREFIX_PATTERN.matcher(value).matches();
  }

  public String getPrefix() {
    String value = this.prefix.getString();
    return isValidPrefix(value) ? value : DEFAULT_PREFIX;
  }

  public Property getPrefixProperty() {
    return this.prefix;
  }

  public void savePrefix(String value) {
    if (isValidPrefix(value)) {
      this.prefix.set(value);
      this.configuration.save();
    }
  }

  public boolean showCommandCoordinates() {
    return this.commandCoordinates.getBoolean();
  }

  public void toggleCommandCoordinates() {
    this.commandCoordinates.set(!this.showCommandCoordinates());
    this.configuration.save();
  }

  @SubscribeEvent
  public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
    if (FamilyFunPack.MODID.equals(event.getModID())) {
      this.savePrefix(this.getPrefix());
    }
  }
}
