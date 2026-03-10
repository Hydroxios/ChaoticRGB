# PROMPT.md

Objectif :  
Créer un addon NeoForge 1.21.1 pour le mod Draconic Evolution qui permet de **personnaliser la couleur du shader de la Chaotic Chestpiece** via un GUI intégré dans le menu des modules (l’interface où l’on gère déjà les modules/upgrade de l’armure).

Contexte technique :  
- Version Minecraft : 1.21.1.  
- Modloader : NeoForge.  
- Mod ciblé : Draconic Evolution 1.21.1 (3.1.x).  
- Source disponible sur GitHub Draconic-Evolution (rendu client + shaders GLSL).  
- La Chaotic Chestpiece utilise un rendu/shader custom côté client.

Fonctionnalités souhaitées :
1. Ajouter un système de couleur personnalisable pour la Chaotic Chestpiece :
   - Stockage de la couleur en NBT (ex : RGB ou RGBA) sur l’ItemStack de la chestplate ou via un module dédié.
   - Valeur lue côté client au rendu pour alimenter un uniform de shader.

2. Intégration dans le menu des modules :
   - Le GUI doit être accessible directement depuis l’interface de gestion des modules de Draconic Evolution (même logique que les modules d’upgrade).
   - Ajouter un bouton ou une entrée dans le menu des modules de la Chaotic Chestpiece ouvrant un écran de configuration de couleur.
   - Le GUI doit proposer au minimum :
     - Soit 3 sliders (R, G, B) + preview.
     - Soit un color picker plus avancé si possible.
   - Sauvegarde immédiate de la couleur en NBT sur la chestplate (ou le module) quand l’utilisateur valide.

3. Hook rendu / shader :
   - Côté client, hooker le renderer de la Chaotic Chestpiece (ou le pipeline de rendu correspondant) via NeoForge (event, mixin ou extension) pour :
     - Lire la couleur depuis le NBT de l’ItemStack.
     - Passer cette couleur en tant qu’uniform au shader de l’armure (ex : `uniform vec4 customColor;`).
   - Adapter/dupliquer le shader GLSL utilisé par la Chaotic Chestpiece pour appliquer `customColor` (ex : multiplier la couleur de sortie par cette valeur ou l’utiliser comme teinte principale).

Contraintes / objectifs de qualité :
- Ne pas casser le comportement par défaut si aucune couleur n’est définie (fallback : couleur vanilla du shader).
- Rester compatible avec le comportement standard des modules Draconic Evolution.
- Code structuré, clair et facilement extensible (ex : pouvoir réutiliser la logique pour les autres pièces d’armure plus tard).
- Minimiser les conflits avec d’autres mods de rendu/shaders (Iris/Sodium côté NeoForge).

Livrables attendus :
- Code NeoForge 1.21.1 prêt à intégrer dans un projet Gradle :
  - Dépendance Draconic Evolution configurée.
  - Classes de registre (items, screens, menus si besoin).
  - GUI de configuration de couleur intégré au menu des modules de la Chaotic Chestpiece.
  - Hook de rendu/shader utilisant la couleur NBT.
- Documentation minimale :
  - Comment ouvrir le GUI de couleur.
  - Format NBT utilisé pour stocker la couleur.
  - Indications sur la compatibilité shaders.

But final :  
Avoir un addon Draconic Evolution sur NeoForge 1.21.1 qui permet au joueur de choisir la couleur visuelle de l’effet shader de la Chaotic Chestpiece via un GUI propre, intégré au système de modules existant, sans modifier directement le core du mod original.
