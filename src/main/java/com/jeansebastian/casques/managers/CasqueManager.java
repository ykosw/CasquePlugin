package com.jeansebastian.casques.managers;

import com.jeansebastian.casques.CasquesPlugin;
import com.jeansebastian.casques.models.CasqueType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class CasqueManager {
    
    private final CasquesPlugin plugin;
    
    public CasqueManager(CasquesPlugin plugin) {
        this.plugin = plugin;
    }
    
    public ItemStack createCasque(CasqueType type) {
        ConfigurationSection config = plugin.getConfig().getConfigurationSection("casques." + type.getId());
        if (config == null) {
            plugin.getLogger().warning("Configuration manquante pour " + type.getId());
            return null;
        }
        
        Material material = Material.valueOf(config.getString("material", type.getHelmetMaterial().name()));
        ItemStack casque = new ItemStack(material);
        ItemMeta meta = casque.getItemMeta();
        
        if (meta != null) {
            // Nom
            String name = ChatColor.translateAlternateColorCodes('&', 
                config.getString("name", "&fCasque de " + type.getDisplayName()));
            meta.setDisplayName(name);
            
            // Lore
            List<String> lore = new ArrayList<>();
            List<String> configLore = config.getStringList("lore");
            for (String line : configLore) {
                lore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            lore.add("");
            lore.add(ChatColor.GRAY + "Type: " + type.getId());
            meta.setLore(lore);
            
            // Effet visuel
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            
            // Tag custom pour identifier le casque
            meta.setCustomModelData(1000 + type.ordinal());
            
            casque.setItemMeta(meta);
        }
        
        return casque;
    }
    
    public boolean isCasque(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        return meta.hasCustomModelData() && 
               meta.getCustomModelData() >= 1000 && 
               meta.getCustomModelData() < 1010;
    }
    
    public CasqueType getCasqueType(ItemStack item) {
        if (!isCasque(item)) {
            return null;
        }
        
        int modelData = item.getItemMeta().getCustomModelData();
        int index = modelData - 1000;
        
        if (index >= 0 && index < CasqueType.values().length) {
            return CasqueType.values()[index];
        }
        
        return null;
    }
}