package com.jeansebastian.casques.commands;

import com.jeansebastian.casques.CasquesPlugin;
import com.jeansebastian.casques.models.CasqueType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CasquesCommand implements CommandExecutor {
    
    private final CasquesPlugin plugin;
    private final CasquesGUI gui;
    
    public CasquesCommand(CasquesPlugin plugin) {
        this.plugin = plugin;
        this.gui = new CasquesGUI(plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "gui":
                return handleGUI(sender);
            case "give":
                return handleGive(sender, args);
            case "help":
                sendHelp(sender);
                return true;
            case "reload":
                return handleReload(sender);
            case "fuel":
                return handleFuelCheck(sender);
            default:
                sender.sendMessage(ChatColor.RED + "Sous-commande inconnue. Utilisez /casques help");
                return true;
        }
    }
    
    private boolean handleGUI(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande est réservée aux joueurs!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("casques.use")) {
            player.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande!");
            return true;
        }
        
        gui.openGUI(player);
        return true;
    }
    
    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("casques.admin")) {
            sender.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande!");
            return true;
        }
        
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /casques give <joueur> <casque>");
            sender.sendMessage(ChatColor.YELLOW + "Casques disponibles: mineur, bucheron, constructeur");
            return true;
        }
        
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Joueur introuvable: " + args[1]);
            return true;
        }
        
        CasqueType type = CasqueType.getByName(args[2]);
        if (type == null) {
            sender.sendMessage(ChatColor.RED + "Casque invalide: " + args[2]);
            sender.sendMessage(ChatColor.YELLOW + "Casques disponibles: mineur, bucheron, constructeur");
            return true;
        }
        
        ItemStack casque = plugin.getCasqueManager().createCasque(type);
        target.getInventory().addItem(casque);
        
        sender.sendMessage(ChatColor.GREEN + "Casque " + type.getDisplayName() + 
            ChatColor.GREEN + " donné à " + target.getName());
        target.sendMessage(ChatColor.GREEN + "Vous avez reçu: " + type.getDisplayName());
        
        return true;
    }
    
    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("casques.admin")) {
            sender.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande!");
            return true;
        }
        
        plugin.reloadConfig();
        sender.sendMessage(ChatColor.GREEN + "Configuration rechargée!");
        return true;
    }
    
    private boolean handleFuelCheck(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande est réservée aux joueurs!");
            return true;
        }
        
        Player player = (Player) sender;
        long remaining = plugin.getEffectManager().getRemainingFuelTime(player);
        
        if (remaining <= 0) {
            player.sendMessage(ChatColor.RED + "Aucun combustible actif.");
        } else {
            long minutes = remaining / 60;
            long seconds = remaining % 60;
            player.sendMessage(ChatColor.GREEN + "Temps restant: " + minutes + "m " + seconds + "s");
        }
        
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== Casques - Aide ===");
        sender.sendMessage(ChatColor.YELLOW + "/casques gui" + ChatColor.WHITE + " - Ouvrir le menu des casques");
        sender.sendMessage(ChatColor.YELLOW + "/casques fuel" + ChatColor.WHITE + " - Vérifier le combustible restant");
        
        if (sender.hasPermission("casques.admin")) {
            sender.sendMessage(ChatColor.YELLOW + "/casques give <joueur> <casque>" + 
                ChatColor.WHITE + " - Donner un casque");
            sender.sendMessage(ChatColor.YELLOW + "/casques reload" + ChatColor.WHITE + " - Recharger la config");
        }
        
        sender.sendMessage(ChatColor.YELLOW + "/casques help" + ChatColor.WHITE + " - Afficher cette aide");
    }
}