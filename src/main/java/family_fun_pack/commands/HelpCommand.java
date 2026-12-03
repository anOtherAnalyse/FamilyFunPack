package family_fun_pack.commands;

import family_fun_pack.FamilyFunPack;
import family_fun_pack.modules.CommandsModule;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/* Dump all commands usage */

@SideOnly(Side.CLIENT)
public class HelpCommand extends Command {

  public HelpCommand() {
    super("help");
  }

  public String usage() {
    return this.getName();
  }

  public String execute(String[] args) {
    final StringBuilder sb = new StringBuilder();
    CommandsModule module = (CommandsModule) FamilyFunPack.getModules().getByClass(CommandsModule.class);
    final List<Command> list = new ArrayList<>(module.getCommands().getCommands());

    list.sort(Comparator.comparing(Command::getName));

    for (Command command : list) {
        sb.append("\n").append(FamilyFunPack.getClientConfig().getPrefix()).append(command.usage());
    }

    return sb.toString().replaceFirst("\n", "");
  }
}
