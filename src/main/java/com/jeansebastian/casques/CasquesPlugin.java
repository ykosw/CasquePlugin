package com.jeansebastian.casques;

import com.jeansebastian.casques.commands.CasquesCommand;
import com.jeansebastian.casques.listeners.CasquesListener;
import com.jeansebastian.casques.managers.CasqueManager;
import com.jeansebastian.casques.managers.EffectManager;
import org.bukkit.plugin.java.JavaPlugin;

public class CasquesPlugin extends JavaPlugin {
    
    private CasqueManager casqueManager;
    private EffectManager effectManager;
    
    @Override
    public void onEnable() {
        // Sauvegarder la config par défaut
        saveDefaultConfig();
        
        // Initialiser les managers
        casqueManager = new CasqueManager(this);
        effectManager = new EffectManager(this);
        
        // Enregistrer les commandes
        getCommand("casques").setExecutor(new CasquesCommand(this));
        
        // Enregistrer les listeners
        getServer().getPluginManager().registerEvents(new CasquesListener(this), this);
        
        getLogger().info("Casques plugin activé!");
    }
    
    @Override
    public void onDisable() {
        // Nettoyer les effets actifs
        getServer().getOnlinePlayers().forEach(player -> {
            effectManager.removeEffects(player);
            effectManager.cleanup(player);
        });
        
        getLogger().info("Casques plugin désactivé!");
    }
    
    public CasqueManager getCasqueManager() {
        return casqueManager;
    }
    
    public EffectManager getEffectManager() {
        return effectManager;
    }
}