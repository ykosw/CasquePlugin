package com.jeansebastian.casques.managers;

import com.jeansebastian.casques.CasquesPlugin;
import com.jeansebastian.casques.models.CasqueType;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Gère les effets des casques et la consommation de combustible.
 * Règle: 1 ressource = 1 minute d'effet, consommée uniquement quand le casque est porté.
 */
public class EffectManager {
    
    private final CasquesPlugin plugin;
    // Temps de fin du fuel actuel pour chaque joueur (en millisecondes)
    private final Map<UUID, Long> fuelEndTimes = new HashMap<>();
    // Type de casque actuellement actif pour chaque joueur
    private final Map<UUID, CasqueType> activeCasques = new HashMap<>();
    // Dernière notification de fuel pour éviter le spam
    private final Map<UUID, Long> lastFuelNotification = new HashMap<>();
    
    public EffectManager(CasquesPlugin plugin) {
        this.plugin = plugin;
        startFuelChecker();
    }
    
    /**
     * Démarre le vérificateur de fuel qui s'exécute toutes les secondes.
     * Consomme 1 ressource toutes les 60 secondes pour chaque joueur portant un casque.
     */
    private void startFuelChecker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    updatePlayerEffects(player);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // Toutes les secondes (20 ticks)
    }
    
    /**
     * Met à jour les effets pour un joueur.
     * Appelé chaque seconde par le vérificateur de fuel.
     */
    public void updatePlayerEffects(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        CasqueType type = plugin.getCasqueManager().getCasqueType(helmet);
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        
        // Cas 1: Aucun casque porté
        if (type == null) {
            removeEffects(player);
            return;
        }
        
        // Cas 2: Casque porté mais restrictions non respectées
        if (!checkRestrictions(player, type)) {
            removeEffects(player);
            return;
        }
        
        // Cas 3: Vérifier le fuel
        Long fuelEndTime = fuelEndTimes.get(playerId);
        CasqueType activeCasque = activeCasques.get(playerId);
        
        // Si le fuel est expiré ou si c'est un nouveau casque
        if (fuelEndTime == null || currentTime >= fuelEndTime || !type.equals(activeCasque)) {
            // Tenter de consommer du combustible
            if (consumeFuel(player, type)) {
                // Fuel consommé: ajouter 60 secondes
                fuelEndTimes.put(playerId, currentTime + 60000L);
                activeCasques.put(playerId, type);
                applyEffect(player, type);
                notifyFuelConsumed(player, type);
            } else {
                // Plus de combustible disponible
                removeEffects(player);
                notifyFuelDepleted(player);
            }
        } else {
            // Le fuel est toujours valide, maintenir l'effet
            applyEffect(player, type);
        }
        
        // Afficher la barre d'action avec le temps restant
        updateActionBar(player);
    }
    
    /**
     * Consomme 1 unité de combustible depuis l'inventaire du joueur.
     * Parcourt tous les slots pour trouver le combustible requis.
     * 
     * @return true si le combustible a été consommé, false sinon
     */
    private boolean consumeFuel(Player player, CasqueType type) {
        Material fuelMaterial = type.getFuelMaterial();
        PlayerInventory inv = player.getInventory();
        
        // Parcourir l'inventaire pour trouver le combustible
        for (ItemStack item : inv.getContents()) {
            if (item != null && item.getType() == fuelMaterial && item.getAmount() > 0) {
                item.setAmount(item.getAmount() - 1);
                player.updateInventory();
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Applique l'effet du casque au joueur.
     * L'effet est appliqué avec une durée infinie (Integer.MAX_VALUE) tant que le casque est porté.
     */
    private void applyEffect(Player player, CasqueType type) {
        ConfigurationSection config = plugin.getConfig()
            .getConfigurationSection("casques." + type.getId() + ".effect");
        if (config == null) return;
        
        PotionEffectType effectType = type.getEffectType();
        int level = config.getInt("level", 1);
        
        // Appliquer l'effet avec durée infinie (sera retiré quand le casque est enlevé)
        PotionEffect effect = new PotionEffect(
            effectType, 
            Integer.MAX_VALUE, 
            level - 1, 
            false, // ambient
            false  // particles
        );
        player.addPotionEffect(effect);
    }
    
    public void removeEffects(Player player) {
        UUID playerId = player.getUniqueId();
        CasqueType activeType = activeCasques.get(playerId);
        
        if (activeType != null) {
            player.removePotionEffect(activeType.getEffectType());
            activeCasques.remove(playerId);
        }
        
        // Effacer la barre d'action
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
    }
    
    /**
     * Vérifie les restrictions spécifiques à chaque casque.
     * Par exemple: luminosité pour le mineur, biome pour le bûcheron, etc.
     */
    private boolean checkRestrictions(Player player, CasqueType type) {
        ConfigurationSection restrictions = plugin.getConfig()
            .getConfigurationSection("casques." + type.getId() + ".restrictions");
        
        if (restrictions == null || !restrictions.getBoolean("enabled", false)) {
            return true;
        }
        
        // Restriction pour le casque de mineur: luminosité et profondeur
        if (type == CasqueType.MINEUR) {
            int maxLight = restrictions.getInt("max-light-level", 7);
            int maxY = restrictions.getInt("max-y-level", 60);
            
            byte lightLevel = player.getLocation().getBlock().getLightLevel();
            int yLevel = player.getLocation().getBlockY();
            
            return lightLevel <= maxLight && yLevel <= maxY;
        }
        
        return true;
    }
    
    /**
     * Notifie le joueur qu'une unité de combustible a été consommée.
     * Évite le spam en limitant les notifications.
     */
    private void notifyFuelConsumed(Player player, CasqueType type) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        Long lastNotif = lastFuelNotification.get(playerId);
        
        // Éviter le spam: notification max toutes les 5 secondes
        if (lastNotif != null && currentTime - lastNotif < 5000) {
            return;
        }
        
        ConfigurationSection fuelConfig = plugin.getConfig()
            .getConfigurationSection("casques." + type.getId() + ".fuel");
        String fuelName = fuelConfig != null ? fuelConfig.getString("name", "combustible") : "combustible";
        
        String message = plugin.getConfig().getString("messages.fuel-consumed", 
            "&e1 {fuel} consommé - {time} restant");
        message = ChatColor.translateAlternateColorCodes('&', message)
            .replace("{fuel}", fuelName)
            .replace("{time}", "1 minute");
        
        player.sendMessage(message);
        lastFuelNotification.put(playerId, currentTime);
    }
    
    /**
     * Notifie le joueur que son combustible est épuisé.
     * Évite le spam en limitant les notifications.
     */
    private void notifyFuelDepleted(Player player) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        Long lastNotif = lastFuelNotification.get(playerId);
        
        // Éviter le spam: notification max toutes les 10 secondes
        if (lastNotif != null && currentTime - lastNotif < 10000) {
            return;
        }
        
        String message = plugin.getConfig().getString("messages.fuel-depleted",
            "&cVotre casque n'a plus de combustible!");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        lastFuelNotification.put(playerId, currentTime);
    }
    
    /**
     * Nettoie toutes les données du joueur (appelé à la déconnexion).
     */
    public void cleanup(Player player) {
        UUID playerId = player.getUniqueId();
        fuelEndTimes.remove(playerId);
        activeCasques.remove(playerId);
        lastFuelNotification.remove(playerId);
    }
    
    /**
     * Retourne le temps de fuel restant en secondes.
     * @return temps restant en secondes, 0 si aucun fuel actif
     */
    public long getRemainingFuelTime(Player player) {
        Long endTime = fuelEndTimes.get(player.getUniqueId());
        if (endTime == null) return 0;
        
        long remaining = endTime - System.currentTimeMillis();
        return Math.max(0, remaining / 1000); // Conversion en secondes
    }
    
    /**
     * Vérifie si le joueur a un casque actif avec du fuel.
     */
    public boolean hasActiveFuel(Player player) {
        Long endTime = fuelEndTimes.get(player.getUniqueId());
        return endTime != null && System.currentTimeMillis() < endTime;
    }
    
    /**
     * Met à jour la barre d'action (au-dessus de la barre de vie) avec le temps restant.
     */
    private void updateActionBar(Player player) {
        long remainingSeconds = getRemainingFuelTime(player);
        CasqueType activeType = activeCasques.get(player.getUniqueId());
        
        if (remainingSeconds <= 0 || activeType == null) {
            // Effacer la barre d'action si pas de fuel
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
            return;
        }
        
        // Créer la barre de progression
        String bar = createProgressBar(remainingSeconds, 60);
        
        // Formater le temps
        String timeDisplay = formatTime(remainingSeconds);
        
        // Couleur selon le type de casque
        ChatColor casqueColor = getCasqueColor(activeType);
        
        // Message complet
        String message = casqueColor + "⛽ " + activeType.getDisplayName() + 
                        ChatColor.GRAY + " • " + 
                        ChatColor.WHITE + timeDisplay + 
                        ChatColor.GRAY + " " + bar;
        
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
    }
    
    /**
     * Crée une barre de progression visuelle.
     * @param current Temps actuel en secondes
     * @param max Temps maximum (60 secondes)
     * @return Barre de progression colorée
     */
    private String createProgressBar(long current, int max) {
        int barLength = 20;
        int filled = (int) ((double) current / max * barLength);
        
        StringBuilder bar = new StringBuilder(ChatColor.GRAY + "[");
        
        for (int i = 0; i < barLength; i++) {
            if (i < filled) {
                // Couleur selon le pourcentage
                if (current > 40) {
                    bar.append(ChatColor.GREEN + "█");
                } else if (current > 20) {
                    bar.append(ChatColor.YELLOW + "█");
                } else {
                    bar.append(ChatColor.RED + "█");
                }
            } else {
                bar.append(ChatColor.DARK_GRAY + "█");
            }
        }
        
        bar.append(ChatColor.GRAY + "]");
        return bar.toString();
    }
    
    /**
     * Formate le temps en format lisible.
     */
    private String formatTime(long seconds) {
        if (seconds >= 60) {
            long minutes = seconds / 60;
            long secs = seconds % 60;
            return String.format("%dm %02ds", minutes, secs);
        } else {
            return seconds + "s";
        }
    }
    
    /**
     * Retourne la couleur associée au type de casque.
     */
    private ChatColor getCasqueColor(CasqueType type) {
        switch (type) {
            case MINEUR:
                return ChatColor.GRAY;
            case BUCHERON:
                return ChatColor.GREEN;
            case CONSTRUCTEUR:
                return ChatColor.GOLD;
            default:
                return ChatColor.WHITE;
        }
    }
}