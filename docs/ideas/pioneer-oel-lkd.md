# Cahier des Charges : Intégration des animations OEL Pioneer (.lkd) dans le Dashboard de Blobora Automotive

**Projet :** Blobora Automotive (Dashboard / Car Launcher)
**Fonctionnalité :** Module d'affichage rétro-futuriste « Pioneer OEL » (inspiré du DEH-P7600MP)
**Référence technique :** Dépôt open-source [`youxufkhan/carozerra`](https://github.com/youxufkhan/carozerra) (Licence MIT)

---

## 1. Contexte et Objectifs du Projet

### 1.1. Contexte
Les autoradios Pioneer des années 2000 (notamment la gamme DEH-P7600MP) ont marqué toute une génération par leurs écrans **OEL (Organic Electroluminescent)** bleus cyan affichant des animations tramées emblématiques (dauphins, montagnes, cascades, égaliseurs, etc.). Ces animations étaient distribuées sous forme de fichiers propriétaires `.lkd`.

Le projet open-source **Carozerra** a permis de rétro-ingénierer ce format et de proposer un décodeur complet ainsi que des implémentations Web, Linux (PyQt6) et Android.

### 1.2. Objectifs
L'objectif est d'intégrer la lecture native des fichiers d'animation `.lkd` au sein de l'écosystème **Blobora Automotive** en deux phases distinctes :
* **Phase 1 (MVP) :** Intégration d'un **widget rectangulaire** autonome dans le Dashboard de Blobora Automotive affichant uniquement l'écran OEL (256×64 px mis à l'échelle) avec effets phosphore et contrôles tactiles simples.
* **Phase 2 (Évolution) :** Déploiement d'un mode ou widget étendu affichant la **façade complète d'un autoradio Pioneer** (type DEH-P7600MP), rendant les boutons et molettes interactifs et connectés aux fonctions multimédias et système du véhicule/launcher.

---

## 2. Analyse Technique du Format `.lkd` (Basée sur Carozerra)

L'étude du dépôt `carozerra` révèle que le format `.lkd` est un conteneur léger encapsulant des formats standards, ne nécessitant aucun codec propriétaire complexe :

### 2.1. Structure binaire d'un fichier `.lkd`
| Offset | Taille | Type | Description / Valeur attendue |
| :--- | :--- | :--- | :--- |
| `0x00` | 4 octets | ASCII / Magic | `"zLKD"` (`7A 4C 4B 44`) |
| `0x04` | 4 octets | `uint32` (LE) | Version du format (ex. `3`) |
| `0x08` | 4 octets | `uint32` (LE) | Champ réservé / inconnu (`1`) |
| `0x0C` | 4 octets | `uint32` (LE) | Champ réservé / inconnu (`7`) |
| `0x10` | 4 octets | `uint32` (LE) | Nombre total de frames (`N`, ex. `60`) |
| `0x14` | Variable | Flux Gzip | Archive compressée au format **Gzip** |

### 2.2. Pipeline de décodage
1. **Extraction du flux :** Ignorer les 20 premiers octets (`0x00` à `0x13`) pour isoler le flux Gzip à partir de l'offset `0x14`.
2. **Décompression Gzip :** Décompresser le flux (via `DecompressionStream` en environnement Web/JS, `GZIPInputStream` en Android/Kotlin, ou `gzip` en Python).
3. **Lecture TAR :** Extraire l'unique fichier contenu dans l'archive TAR résultante.
4. **Parsing BMP :** Le fichier extrait est une image **Windows BMP 24-bit** non compressée (stockée en *bottom-up*, ordre des canaux BGR) d'une résolution de **`256 × (64 × N)` pixels** (soit `256 × 3840` pour une animation standard de 60 frames).
5. **Découpage (Slicing) :** Découper verticalement l'image en $N$ frames individuelles de **`256 × 64` pixels**.

### 2.3. Rendu Visuel et Colorimétrie OEL
* **Palette native :** Monochrome tramé (dithering) en bleu-cyan `rgb(7, 158, 175)` et blanc sur fond noir pur (avec support des variations de niveaux de gris/luminosité et des rares clips "full-color" du catalogue).
* **Post-traitement visuel (Shaders / Filtres Canvas) :**
  * Effet **Phosphor Glow** (halo lumineux cyan autour des pixels allumés).
  * Effet **Scanlines** (grille matricielle simulant les pixels physiques de la dalle OEL).

---

## 3. Spécifications Fonctionnelles — Phase 1 : Widget Rectangulaire OEL

La Phase 1 consiste à créer un composant léger s'insérant dans la grille de widgets du Dashboard Blobora Automotive.

### 3.1. Dimensions et Intégration UI
* **Ratio d'aspect natif :** `4:1` (`256 × 64` px).
* **Intégration Dashboard :** Le widget doit s'adapter aux emplacements rectangulaires du Dashboard (ex. bande horizontale 2×1 ou 4×1 selon la grille) en conservant le ratio `4:1` (avec bandes noires ou habillage minimaliste type cadre métallique/graphite si le conteneur est légèrement plus haut).
* **Rendu net (Pixel-Perfect) :** Désactivation du lissage bilinéaire (`image-rendering: pixelated` / `FilterQuality.none`) lors de la mise à l'échelle pour préserver l'aspect matriciel d'époque, combiné aux filtres *Glow* et *Scanlines* configurables.

### 3.2. Fonctionnalités du Widget (Phase 1)
* **Bibliothèque embarquée :** Intégration d'une sélection ou de l'intégralité des **83 clips** issus de `carozerra/assets/clips/` (catégories : *Movies*, *Backgrounds*, *Stills*, *Level Meters*, *Full-Color*).
* **Import personnalisé :** Possibilité pour l'utilisateur de charger ses propres fichiers `.lkd` depuis le stockage local du système (ou via glisser-déposer / sélecteur de fichiers).
* **Modes d'affichage superposés (Overlay OEL) :**
  * *Mode Clean :* Animation pure.
  * *Mode Horloge :* Incrustation de l'heure système en police matricielle rétro.
  * *Mode Info Média / Véhicule :* Texte défilant (*scrolling ticker*) affichant le titre audio en cours de lecture (via MediaSession) ou des données télémétriques basiques de Blobora Auto (vitesse, tension batterie, etc.).
* **Interactions tactiles sur le widget :**
  * *Tap court :* Animation suivante.
  * *Double-tap :* Basculer le mode d'affichage (Clean / Horloge / Texte défilant).
  * *Appui long :* Ouvrir le menu de configuration rapide du widget (choix du clip, vitesse de lecture, intensité du *Glow*, activation des *Scanlines*, mode aléatoire/playlist).

---

## 4. Spécifications Fonctionnelles — Phase 2 : Façade Interactive Pioneer (DEH-P7600MP)

La Phase 2 transforme le widget en une réplique fonctionnelle de la façade du Pioneer DEH-P7600MP, soit en tant que **widget pleine largeur**, soit en **vue dédiée / mode plein écran**.

### 4.1. Ressources Graphiques et Géométrie
* **Visuel de façade :** Utilisation de la ressource haute définition `pioneer.webp` / `pioneer.png` issue de Carozerra (ou création d'une variante vectorielle/HD adaptée au thème sombre de Blobora Automotive).
* **Système de coordonnées relatives :** Reprendre l'approche de Carozerra (dictionnaire de géométrie `G` exprimé en pourcentages/fractions de la largeur et hauteur de la façade) afin de garantir un alignement parfait des zones de clic (hitboxes), des molettes et de la fenêtre d'écran OEL quelle que soit la résolution de l'écran du véhicule.

### 4.2. Cartographie des Commandes (Mapping Boutons & Molettes)
Inspiré du manuel d'origine du DEH-P7600MP et de l'implémentation Android/Linux de Carozerra, chaque bouton physique de la façade virtuelle sera relié à une action réelle dans Blobora Automotive :

| Contrôle Façade | Action sur l'Animation / Widget | Action Système / Blobora Automotive |
| :--- | :--- | :--- |
| **Molette Gauche (Rotation)** | Affichage temporaire de la barre de volume sur l'OEL | Contrôle du volume média du système (`AudioManager` / PipeWire) |
| **Molette Gauche (Pression)** | Extinction de l'écran OEL (*Blackout* — un toucher réveille) | Mute / Mise en veille de l'écran |
| **Pavé NAV (Gauche / Droite)** | Animation précédente / suivante (si mode manuel) | Piste audio précédente / suivante (commandes média système) |
| **Pavé NAV (Haut / Bas)** | Accélérer / Ralentir la vitesse de lecture (FPS) | — |
| **Pavé NAV (Pression)** | Pause / Reprise de l'animation | Play / Pause lecture audio en cours |
| **Bouton `DISPLAY`** | Cycle : *Clean* → *Horloge* → *Horloge + Infos média* | — |
| **Bouton `TEXT`** | Active/désactive le bandeau de texte défilant (titre/artiste) | — |
| **Bouton `FUNCTION`** | Active/désactive l'effet *Phosphor Glow* | — |
| **Bouton `EQ-EX`** | Active/désactive l'effet *Scanlines* | — |
| **Bouton `EQ`** | Ajuste l'intensité du *Glow* (Faible / Moyen / Fort) | Ouverture éventuelle de l'égaliseur audio |
| **Bouton `AUDIO`** | Bascule sur le mode **Vumètre (Level Meters)** réactif au son | Capture du flux audio de sortie (Visualizer / FFT) |
| **Bouton `ENTERTAINMENT`** | Ouvre la galerie visuelle des 83 clips avec miniatures | — |
| **Bouton `SOURCE`** | Change la catégorie de clips (Movies, Backgrounds, etc.) | Changement de source audio (Radio, Bluetooth, Spotify...) |
| **Touches `1` à `6`** | Sélection directe des 6 animations favorites (Presets) | — |
| **Bouton `TA`** | Affiche l'icône `TA` / Mute rapide | Mute / Unmute audio |
| **Bouton `OPEN`** | Affiche la carte d'aide des contrôles (overlay) | — |
| **Bouton `BAND`** | Réduit la façade vers le widget rectangulaire (Phase 1) | Retour au Dashboard principal |

### 4.3. Vumètres Audio (Level Meters) en Temps Réel
* Intégration d'un analyseur de spectre audio (FFT) pilotant les animations de type *Level Meters* du format `.lkd` en fonction de la musique jouée par le système.
* *Note technique (retour d'expérience Carozerra Android) :* L'API Android `Visualizer(0)` pouvant être bloquée par certaines ROMs constructeurs ou autoradios Android, prévoir un mode de repli (simulation rythmique ou lecture via le service de notification média) si aucun signal n'est détecté.

---

## 5. Architecture Technique d'Implémentation dans Blobora Automotive

Selon la stack technique cible du Dashboard de Blobora Automotive (Web/HTML5 Canvas ou Application Native Android/Linux), le module suivra une architecture modulaire en 3 couches :

### 5.1. Couche 1 : `LkdDecoder` (Parseur)
* **Entrée :** Flux binaire (`ArrayBuffer`, `ByteArray` ou `File`).
* **Traitement :** Validation du header `"zLKD"` $\rightarrow$ extraction offset `0x14` $\rightarrow$ décompression Gzip $\rightarrow$ extraction TAR $\rightarrow$ décodage BMP 24-bit $\rightarrow$ découpage en tableau de `N` textures/bitmaps (`256×64`).
* **Mise en cache :** Conservation en mémoire des frames décodées du clip actif (poids très faible : $60 \times 256 \times 64 \times 4\text{ octets} \approx 3,9\text{ Mo}$ en RGBA non compressé) pour garantir une lecture fluide à 30–60 FPS sans solliciter le CPU.

### 5.2. Couche 2 : `OelRenderer` (Moteur de rendu)
* **Rendu matériel (GPU) :** Utilisation d'un Canvas HTML5 (WebGL/2D) ou d'un `SurfaceView` / Shader AGSL (Android) / OpenGL (Qt).
* **Pipeline graphique :**
  1. Dessin de la frame $i$ (`256×64`).
  2. Application du shader/filtre de **Glow** (flou gaussien additif teinté cyan `#079EAF`).
  3. Superposition de la grille de **Scanlines**.
  4. Rendu de la couche **OSD (On-Screen Display)** : horloge matricielle, texte défilant des métadonnées audio, icônes d'état (`VOL`, `TA`, `EQ`).

### 5.3. Couche 3 : `PioneerFaceplateController` (Phase 2 — Interaction & Pont Système)
* **Gestion des événements tactiles :** Détection des clics sur les zones réactives et gestion des gestes de rotation (drag circulaire ou glissement vertical) sur la molette de volume.
* **Pont avec Blobora Automotive (`BloboraBridge`) :**
  * Abonnement aux métadonnées média en cours (`MediaController` / MPRIS) pour alimenter le texte défilant de l'écran OEL.
  * Envoi des commandes média (`Play/Pause`, `Next`, `Prev`, `Volume`) au système hôte.

---

## 6. Contraintes, Licence et Livrables

### 6.1. Propriété Intellectuelle et Licence
* Le code source de **Carozerra** étant publié sous **licence MIT**, sa réutilisation et son adaptation dans Blobora Automotive sont pleinement autorisées, sous réserve de conserver la notice de copyright d'origine (`youxufkhan`) dans les fichiers dérivés du décodeur.
* **Attention graphique (Phase 2) :** Les logos et marques déposées (« Pioneer », « DEH-P7600MP ») présents sur la photo de la façade peuvent être conservés pour un usage personnel/open-source communautaire, ou légèrement adaptés (ex. sérigraphie personnalisée *« BLOBORA »* ou *« OEL-7600 »* dans la police Pioneer d'époque) pour éviter tout conflit de marque et renforcer l'identité de Blobora Automotive.

### 6.2. Plan de Développement (Jalons)
* **Jalon 1 (Core Decoder) :** Portage du décodeur `.lkd` dans le langage du Dashboard et validation sur les 83 clips de test.
* **Jalon 2 (Phase 1 — Widget Dashboard) :** Création du widget rectangulaire `4:1`, intégration des shaders *Glow/Scanlines*, de l'horloge matricielle et du sélecteur de clips.
* **Jalon 3 (Intégration Média) :** Connexion aux métadonnées audio de Blobora Automotive (affichage du titre défilant) et gestion de l'import de fichiers `.lkd` utilisateurs.
* **Jalon 4 (Phase 2 — Façade Interactive) :** Intégration du visuel de façade, calibration des hitboxes relatives, programmation de la molette rotative et liaison complète des 17 commandes au système.

---

## Décision de cadrage ID-17 — Eric, 13/12/2026

- **Périmètre engagé :** widget rectangulaire dans le Launcher Android, qui ne montre que l’animation. La grille du Launcher reçoit une zone dédiée de ratio 4:1 ; les clips sont lus en boucle dans l’ordre alphabétique. Aucun habillage texte, horloge, interaction, commande média, télémétrie ou façade complète n’est compris dans cette première livraison.
- **Ressources :** intégration des 83 clips de Carozerra. La licence MIT amont couvre explicitement le code, mais aucune licence séparée des clips n’a été trouvée dans le dépôt au 13/12/2026 ; voir [l’inventaire et sa provenance](../../apps/launcher/oel-clips/README.md).
- **Format vérifié sur les ressources :** les 83 fichiers n’ont pas tous des images 256×64 : les dimensions de frame et le nombre d’images varient. Le lecteur doit lire ces valeurs du BMP contenu dans chaque fichier et préserver le ratio à l’affichage.
- **Frontières :** lecture locale hors ligne ; un seul clip en mémoire ; aucune permission réseau, stockage, véhicule ou média système ; décodage natif Kotlin sans code source Carozerra repris.
- **Évolution différée :** la façade interactive et ses fonctions média/système de la phase 2 restent hors de ce périmètre.
