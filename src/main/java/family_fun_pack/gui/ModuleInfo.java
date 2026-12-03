package family_fun_pack.gui;

import family_fun_pack.modules.BookFormatModule;
import family_fun_pack.modules.BowBombModule;
import family_fun_pack.modules.CommandsModule;
import family_fun_pack.modules.IgnoreModule;
import family_fun_pack.modules.Module;
import family_fun_pack.modules.NoCloseModule;
import family_fun_pack.modules.PacketInterceptionModule;
import family_fun_pack.modules.PigPOVModule;
import family_fun_pack.modules.PortalInvulnerabilityModule;
import family_fun_pack.modules.PumpkinAuraModule;
import family_fun_pack.modules.SearchModule;
import family_fun_pack.modules.StalkModule;
import family_fun_pack.modules.TraceModule;
import family_fun_pack.modules.TrueDurabilityModule;
import family_fun_pack.modules.UndeadModule;
import family_fun_pack.modules.WatermarkModule;

enum ModuleInfo {
  BOW(BowBombModule.class, Category.COMBAT, "Bow Bomb",
      "Changes how a released bow shot behaves.",
      "Changes arrow speed and damage for horizontal bow shots. The result depends on how the world handles the shot.",
      "Compare a shot at an empty practice target with the module on and off."),
  PUMPKIN(PumpkinAuraModule.class, Category.COMBAT, "Pumpkin Aura",
      "Automates placement for pumpkin PvP.",
      "Uses the module's placement, damage, item switching, and rendering rules for pumpkin PvP.",
      "Open Module options to review placement range and rendering. Change a slider there and reopen it to check the saved value."),
  DURABILITY(TrueDurabilityModule.class, Category.RENDER, "True Durability",
      "Shows real item durability in tooltips.",
      "Adds the actual durability to item tooltips and gives unbreakable items a red enchantment glint.",
      "Hover over a damaged tool in your inventory to read its remaining durability."),
  SEARCH(SearchModule.class, Category.RENDER, "Advanced Search",
      "Highlights blocks matching your filters.",
      "Highlights matching blocks in loaded chunks. Each filter can have its own color, tracer, block-state rules, and NBT predicates.",
      "Open Module options, choose a block type and a color, then look for the matching blocks in the world."),
  PIG(PigPOVModule.class, Category.RENDER, "Pig POV",
      "Lowers your camera to pig height.",
      "Lowers the client camera for a clearer view when riding a pig. This is a visual setting for the current session.",
      "Mount a pig and switch Pig POV on and off to compare the camera positions."),
  TRACE(TraceModule.class, Category.RENDER, "Track Teleports",
      "Reports when entities teleport far away.",
      "Reports the destination coordinates in chat when a tracked entity teleports outside the client's view distance.",
      "Enable it in a test world and check chat after a tamed entity teleports out of view."),
  PACKETS(PacketInterceptionModule.class, Category.PACKET, "Packets Canceling",
      "Applies separate filters to incoming and outgoing packets.",
      "The packet selection editor manages independent incoming and outgoing filters. Only selected packet types are affected while the module is enabled.",
      "Open Module options to inspect the two filter lists."),
  PORTAL(PortalInvulnerabilityModule.class, Category.PACKET, "Portal Invulnerability",
      "Retains the portal transition state until disabled.",
      "Keeps the client in the portal transition state. During that state, independent movement is restricted.",
      "In a test world, switch the module off to return to regular movement."),
  CLOSE(NoCloseModule.class, Category.PACKET, "Silent Close",
      "Keeps the last container available to reopen.",
      "Closing a container hides the screen while leaving the container session open. It can be reopened while the session is still available.",
      "Close your test chest, then enter %sreopen."),
  BOOK(BookFormatModule.class, Category.MISC, "Book Formatting",
      "Adds color and formatting controls to books.",
      "Adds formatting controls to the writable book screen for page text and titles.",
      "Open a Book and Quill and choose a color before typing in a page."),
  STALK(StalkModule.class, Category.MISC, "Stalker",
      "Reports activity for players on your watch list.",
      "Displays chat notices for relevant join, leave, game mode, and chat activity of players on the watch list.",
      "Use %sstalk <player> to add or remove a name; enable the module to see the notices."),
  IGNORE(IgnoreModule.class, Category.MISC, "Ignore Players",
      "Hides chat from players on your ignore list.",
      "Filters recognized chat messages locally using a persistent player list. Disabling the module pauses the filter without clearing the list.",
      "Use %signore <player> to add or remove a name."),
  UNDEAD(UndeadModule.class, Category.MISC, "Undead",
      "Hides the game-over screen until you respawn.",
      "Suppresses the death screen so you can still look around. The server still determines your actual state and allowed interactions.",
      "In a test world, enter %srespawn to return to normal after dying."),
  COMMANDS(CommandsModule.class, Category.CLIENT, "FFP Commands",
      "Recognizes Family Fun Pack commands in chat.",
      "Intercepts recognized commands that start with your configured prefix. Other messages are left to Minecraft's chat.",
      "Type %shelp to list available commands. Change the prefix in Client Settings."),
  WATERMARK(WatermarkModule.class, Category.CLIENT, "Watermark",
      "Shows Keplerqq on the in-game HUD.",
      "Draws Keplerqq in the configured screen corner. Position and color are saved with the module settings.",
      "Pick a position and color, then close ClickGUI to see the watermark.");

  enum Category {
    COMBAT("Combat"), RENDER("Render"), PACKET("Packet / Exploit"), MISC("Misc"), CLIENT("Client");

    final String label;

    Category(String label) {
      this.label = label;
    }
  }

  final Class<? extends Module> type;
  final Category category;
  final String label;
  final String tooltip;
  final String description;
  final String example;

  ModuleInfo(Class<? extends Module> type, Category category, String label, String tooltip,
      String description, String example) {
    this.type = type;
    this.category = category;
    this.label = label;
    this.tooltip = tooltip;
    this.description = description;
    this.example = example;
  }
}
