package com.jeansebastian.casques.models;

import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

public enum CasqueType {
    
    MINEUR("mineur", "Mineur", Material.IRON_HELMET, 
           PotionEffectType.NIGHT_VISION, Material.COAL),
    
    BUCHERON("bucheron", "Bûcheron", Material.LEATHER_HELMET,
             PotionEffectType.HASTE, Material.LEATHER),
    
    CONSTRUCTEUR("constructeur", "Constructeur", Material.GOLDEN_HELMET,
                 PotionEffectType.JUMP_BOOST, Material.CLAY_BALL);
    
    private final String id;
    private final String displayName;
    private final Material helmetMaterial;
    private final PotionEffectType effectType;
    private final Material fuelMaterial;
    
    CasqueType(String id, String displayName, Material helmetMaterial, 
               PotionEffectType effectType, Material fuelMaterial) {
        this.id = id;
        this.displayName = displayName;
        this.helmetMaterial = helmetMaterial;
        this.effectType = effectType;
        this.fuelMaterial = fuelMaterial;
    }
    
    public String getId() {
        return id;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public Material getHelmetMaterial() {
        return helmetMaterial;
    }
    
    public PotionEffectType getEffectType() {
        return effectType;
    }
    
    public Material getFuelMaterial() {
        return fuelMaterial;
    }
    
    public static CasqueType getByName(String name) {
        for (CasqueType type : values()) {
            if (type.id.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}