# 🪖 Plugin Casques Métiers

Plugin Minecraft (Paper/Spigot 1.21.3) pour serveur survie custom ajoutant un système de casques métiers avec consommation de combustible.

## 📋 Description

Ce plugin ajoute des casques spéciaux qui confèrent des effets tant qu'ils sont portés et alimentés par un combustible. Les métiers (mineur, bûcheron, constructeur) existent déjà sur le serveur et ne sont pas recréés par ce plugin.

### ⚠️ Règle Importante : Consommation de Combustible

**1 ressource = 1 minute d'effet**

- ✅ Le combustible est consommé **UNIQUEMENT** quand le casque est porté dans le slot casque
- ❌ Si le casque n'est pas porté : aucun effet, aucune consommation
- 🔄 Si le casque est porté mais sans combustible : le casque reste équipable mais l'effet est retiré
- ⏱️ La consommation se fait automatiquement toutes les 60 secondes

## 🎯 Les Casques

### ⛏️ Casque du Mineur
- **Effet** : Night Vision (niveau 1)
- **Combustible** : Charbon (Coal)
- **Consommation** : 1 charbon = 1 minute de vision nocturne
- **Restrictions** : 
  - Luminosité maximale : 7
  - Niveau Y maximal : 60
- **Permission** : `casques.mineur`

### 🪓 Casque du Bûcheron
- **Effet** : Haste (niveau 2)
- **Combustible** : Cuir (Leather)
- **Consommation** : 1 cuir = 1 minute de célérité
- **Restrictions** : Aucune (configurable)
- **Permission** : `casques.bucheron`

### 🏗️ Casque du Constructeur
- **Effet** : Jump Boost (niveau 2)
- **Combustible** : Argile (Clay Ball)
- **Consommation** : 1 argile = 1 minute de saut amélioré
- **Restrictions** : Aucune (configurable)
- **Permission** : `casques.constructeur`

## 🎮 Commandes

| Commande | Description | Permission |
|----------|-------------|------------|
| `/casques gui` | Ouvre le menu des casques | `casques.use` |
| `/casques give <joueur> <casque>` | Donne un casque à un joueur | `casques.admin` |
| `/casques fuel` | Vérifie le temps de combustible restant | `casques.use` |
| `/casques reload` | Recharge la configuration | `casques.admin` |
| `/casques help` | Affiche l'aide | `casques.use` |

### Types de casques disponibles :
- `mineur` - Casque du Mineur
- `bucheron` - Casque du Bûcheron
- `constructeur` - Casque du Constructeur

## 🔑 Permissions

| Permission | Description | Par défaut |
|------------|-------------|------------|
| `casques.use` | Utilisation basique du plugin | Tous les joueurs |
| `casques.admin` | Commandes d'administration | OPs uniquement |
| `casques.mineur` | Accès au casque de mineur | Métier mineur |
| `casques.bucheron` | Accès au casque de bûcheron | Métier bûcheron |
| `casques.constructeur` | Accès au casque de constructeur | Métier constructeur |

## 📦 Installation

1. Téléchargez `Casques-1.0.0.jar` depuis le dossier `target/`
2. Placez le fichier dans le dossier `plugins/` de votre serveur
3. Redémarrez le serveur
4. Configurez les permissions selon vos métiers existants
5. (Optionnel) Modifiez `config.yml` pour ajuster les effets et restrictions

## ⚙️ Configuration

Le fichier `config.yml` permet de personnaliser :
- Les noms et lores des casques
- Les niveaux d'effets
- Les combustibles requis
- Les restrictions d'activation (luminosité, Y level)
- Les messages du plugin

### Exemple de configuration :

```yaml
casques:
  mineur:
    effect:
      type: NIGHT_VISION
      level: 1
      duration: 60
    fuel:
      material: COAL
      name: "Charbon"
    restrictions:
      enabled: true
      max-light-level: 7
      max-y-level: 60
```

## 🔧 Fonctionnement Technique

### Système de Fuel
- Un timer automatique vérifie toutes les secondes les joueurs portant un casque
- Toutes les 60 secondes, 1 unité de combustible est consommée depuis l'inventaire
- Si le combustible est épuisé, l'effet est immédiatement retiré
- Le casque reste équipable même sans combustible

### Optimisations
- Notifications anti-spam (max 1 notification toutes les 5-10 secondes)
- Vérification centralisée des effets (1 task pour tous les joueurs)
- Nettoyage automatique à la déconnexion
- Effets appliqués avec durée infinie (retirés dynamiquement)

### Identification des Casques
Les casques utilisent `CustomModelData` pour identification :
- Mineur : 1000
- Bûcheron : 1001
- Constructeur : 1002

## 📝 Exemples d'Utilisation

### Pour les joueurs :
```
/casques gui          → Ouvrir le menu et sélectionner un casque
/casques fuel         → Voir combien de temps il reste avant la prochaine consommation
```

### Pour les admins :
```
/casques give Steve mineur       → Donner le casque de mineur à Steve
/casques give Alex bucheron      → Donner le casque de bûcheron à Alex
/casques reload                  → Recharger la config après modification
```

## 🐛 Dépannage

### Les effets ne s'appliquent pas
- Vérifiez que le casque est bien dans le slot casque (pas dans l'inventaire)
- Assurez-vous d'avoir le combustible requis
- Vérifiez les restrictions (luminosité, Y level pour le mineur)

### Le combustible n'est pas consommé
- Le combustible est consommé toutes les 60 secondes
- Vérifiez que le casque est porté pendant toute la durée

### Message "Plus de combustible"
- Ajoutez le combustible requis dans votre inventaire :
  - Mineur : Charbon
  - Bûcheron : Cuir
  - Constructeur : Argile

## 🔄 Versions

- **1.0.0** (17/01/2026)
  - Release initiale
  - 3 casques métiers avec système de fuel
  - Système de restrictions configurables
  - Interface GUI pour sélection
  - Commandes complètes d'administration

## 📄 License

Plugin développé pour serveur survie custom.

## 🤝 Support

- **Développeur** : SEBmyG
- **Site web** : 
- **Contact (discord)** : sebmyg

1. Vérifiez la console pour les erreurs
2. Consultez le fichier `config.yml`
3. Testez avec `/casques help`
4. Vérifiez les permissions des joueurs
