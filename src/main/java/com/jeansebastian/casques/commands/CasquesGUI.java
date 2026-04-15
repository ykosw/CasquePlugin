package com.jeansebastian.casques.commands;

import com.jeansebastian.casques.CasquesPlugin;
import com.jeansebastian.casques.models.CasqueType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class CasquesGUI implements Listener {
    
    private final CasquesPlugin plugin;
    private static final String GUI_TITLE = ChatColor.DARK_PURPLE + "☰ Casques Spéciaux";
    
    public CasquesGUI(CasquesPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    
    public void openGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_TITLE);
        
        // Casque Mineur (slot 11)
        inv.setItem(11, createDisplayItem(CasqueType.MINEUR, player));
        
        // Casque Bûcheron (slot 13)
        inv.setItem(13, createDisplayItem(CasqueType.BUCHERON, player));
        
        // Casque Constructeur (slot 15)
        inv.setItem(15, createDisplayItem(CasqueType.CONSTRUCTEUR, player));
        
        // Item décoratif
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }
        
        player.openInventory(inv);
    }
    
    private ItemStack createDisplayItem(CasqueType type, Player player) {
        ItemStack display = new ItemStack(type.getHelmetMaterial());
        ItemMeta meta = display.getItemMeta();
        
        meta.setDisplayName(type.getDisplayName());
        
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.GRAY + "Effet: " + ChatColor.YELLOW + 
            formatEffectName(type.getEffectType().getName()));
        lore.add(ChatColor.GRAY + "Combustible: " + ChatColor.GOLD + 
            formatFuelName(type.getFuelMaterial()));
        lore.add(ChatColor.DARK_GRAY + "1 ressource = 1 minute");
        lore.add("");
        
        // Permission
        String permission = "casques." + type.getId();
        if (player.hasPermission(permission)) {
            lore.add(ChatColor.GREEN + "✔ Débloqué");
            lore.add(ChatColor.YELLOW + "» Cliquez pour obtenir");
        } else {
            lore.add(ChatColor.RED + "✘ Verrouillé");
            lore.add(ChatColor.GRAY + "Permission: " + permission);
        }
        
        meta.setLore(lore);
        display.setItemMeta(meta);
        
        return display;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        String title = event.getView().getTitle();
        if (!title.equals(GUI_TITLE)) return;
        
        event.setCancelled(true);
        
        Player player = (Player) event.getWhoClicked();
        ItemStack clicked = event.getCurrentItem();
        
        if (clicked == null || clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }
        
        // Déterminer quel casque a été cliqué
        CasqueType type = getCasqueTypeFromSlot(event.getSlot());
        if (type == null) return;
        
        // Vérifier la permission
        String permission = "casques." + type.getId();
        if (!player.hasPermission(permission)) {
            player.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'obtenir ce casque!");
            player.closeInventory();
            return;
        }
        
        // Donner le casque
        ItemStack casque = plugin.getCasqueManager().createCasque(type);
        player.getInventory().addItem(casque);
        player.sendMessage(ChatColor.GREEN + "Vous avez reçu: " + type.getDisplayName());
        player.closeInventory();
    }
    
    private CasqueType getCasqueTypeFromSlot(int slot) {
        switch (slot) {
            case 11:
                return CasqueType.MINEUR;
            case 13:
                return CasqueType.BUCHERON;
            case 15:
                return CasqueType.CONSTRUCTEUR;
            default:
                return null;
        }
    }
    
    private String formatEffectName(String effectName) {
        switch (effectName.toUpperCase()) {
            case "NIGHT_VISION":
                return "Vision Nocturne";
            case "HASTE":
                return "Célérité";
            case "JUMP_BOOST":
                return "Saut Amélioré";
            default:
                return effectName;
        }
    }
    
    private String formatFuelName(Material material) {
        switch (material) {
            case COAL:
                return "Charbon";
            case LEATHER:
                return "Cuir";
            case CLAY_BALL:
                return "Argile";
            default:
                return material.name();
        }
    }
}