package com.jeansebastian.casques.listeners;

import com.jeansebastian.casques.CasquesPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Gère les événements liés aux casques.
 * La vérification des effets est gérée automatiquement par EffectManager toutes les secondes.
 */
public class CasquesListener implements Listener {
    
    private final CasquesPlugin plugin;
    
    public CasquesListener(CasquesPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getEffectManager().removeEffects(player);
        plugin.getEffectManager().cleanup(player);
    }
}