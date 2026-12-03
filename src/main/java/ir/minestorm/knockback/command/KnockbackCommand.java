package ir.minestorm.knockback.command;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.gui.KnockbackGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KnockbackCommand implements CommandExecutor {

    private final KnockbackSandbox plugin;
    private final KnockbackGUI gui;

    public KnockbackCommand(KnockbackSandbox plugin, KnockbackGUI gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("kbsandbox.admin")) {
            sender.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
            if (!(sender instanceof Player)) { sender.sendMessage("Players only."); return true; }
            gui.open((Player) sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.getProfileManager().load();
            sender.sendMessage(ChatColor.GREEN + "[KB] Reloaded.");
            return true;
        }
        if (args[0].equalsIgnoreCase("profile") && args.length >= 2) {
            if (plugin.getProfileManager().setActive(args[1])) {
                sender.sendMessage(ChatColor.GREEN + "[KB] Active profile → " + args[1]);
            } else {
                sender.sendMessage(ChatColor.RED + "Unknown profile. Available: " + plugin.getProfileManager().names());
            }
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Usage: /kb [gui | profile <name> | reload]");
        return true;
    }
}
