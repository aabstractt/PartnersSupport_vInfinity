package it.bitrule.chorpi.support.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.support.ChorpiPlugin;

public final class SupportCommand extends Command {

    public SupportCommand(String name, String description) {
        super(name, description);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "This command can only be used in-game.");

            return true;
        }

        ChorpiPlugin.getInstance().getMainSupportMenu().open((Player) sender, 1);

        return true;
    }
}