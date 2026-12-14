# Commandes au volant de la Peugeot 307 VAN avec un autoradio Android

> **Statut :** document d'étude, sans validation matérielle. Aucun boîtier n'a été acheté ni monté, aucune capture n'a été faite sur le véhicule. Les références commerciales et les liens viennent du guide d'achat d'Eric du 15/12/2026 ; prix, stock et compatibilité sont à revérifier chez le revendeur au moment de la commande.
>
> **Rédaction :** 15/12/2026. Sigles : voir le [glossaire](../GLOSSAIRE.md) (SWC, ACC, APC, VAN).

Ce document répond à quatre questions pratiques :
1. quel boîtier du commerce permet de récupérer les commandes au volant d'origine ;
2. si ce boîtier permet aussi de lire le bus VAN pour Blobora ;
3. si son faisceau facilite le raccordement d'une carte VAN (PSAVanCanBridge ou récepteur passif) ;
4. si une carte ESP32 peut remplacer complètement le boîtier.

Il complète le [guide du bus VAN](peugeot-307-bus-van-guide.md) (§1.5 commandes au volant, §1.6 alimentation) et le [plan d'installation J7.1](j7-1-peugeot-307-installation.md).

---

## 1. Le problème

| Élément | Situation |
|---|---|
| **Véhicule** | Peugeot 307 phase 1 (2004), architecture AEE2001, VAN Confort, connecteurs ISO, autoradio d'origine RD3. Les appuis de la commande radio sous volant circulent en **trames VAN** ([guide §1.5](peugeot-307-bus-van-guide.md)). |
| **Autoradio Android** | Plateforme Alps / MediaTek `ac8257` (`UJC201_64`). Les commandes au volant y sont **analogiques résistives**, sur trois fils du faisceau : `KEY1`, `KEY2` et `GND`. |
| **Alimentation** | La prise ISO PSA ne fournit pas de +12 V après contact classique (ACC) ; voir [guide §1.6](peugeot-307-bus-van-guide.md). |

Il faut donc un traducteur **VAN → résistif**, et une solution pour l'**après-contact**.

Les boîtiers « CANBUS » livrés avec les autoradios Android (Raise, Hiworld…) sont prévus pour les 307 phase 2 en CAN (prise Fakra) : ils sont **incompatibles** avec le VAN.

---

## 2. Option A — Boîtier du commerce

### 2.1 Références

| Solution | Boîtier véhicule | Câble vers l'autoradio | Atout | Réserve |
|---|---|---|---|---|
| **Connects2** (recommandée) | `CTSPG006.2` (ou `CTSPG006`) | `CTMULTILEAD.2` (ou `CTMULTILEAD.5`) | La plus répandue et la mieux documentée ; génère le +12 V après contact. | La plus chère (environ 80 à 110 € avec le câble, à revérifier). |
| **KARAA** (alternative) | `SW1PSAV` (PSA VAN 2001–2005) | Adaptateur KARAA « autoradio chinois » (3 fils nus) | Moins chère, distribuée en France, câble prévu pour les postes Android génériques. | Moins de retours d'utilisateurs ; compatibilité avec le poste `ac8257` à vérifier. |

Le `CTSPG006` couvre de nombreux PSA en VAN (206, 307, 406, 607, 807, Partner) : un exemplaire **d'occasion** est une option économique.

Nous ne connaissons pas d'autre marque grand public (PAC, ACV…) qui gère le VAN de la 307 phase 1 avec un autoradio Android. Cette absence n'a pas été vérifiée par une recherche systématique.

### 2.2 Où les acheter

| Revendeur | Produit | Lien |
|---|---|---|
| Elec-Auto | Pack Connects2 complet (choisir l'option *Autoradio Chinois / Universel Multilead*) | [Interface commandes au volant Peugeot](https://www.elec-auto.com/peugeot/273-interface-commandes-au-volant-peugeot-206-206-307-406-607-807-partner.html) |
| Sebasto Autoradio | Boîtier `CTSPG006` seul (ajouter le câble `CTMULTILEAD.2` au panier) | [Connects2 CTSPG006](https://www.sebastoautoradio.net/connects2-ctspg006-interface-commande-au-volant-specifique-peugeot-multi-modeles-2002-09.html) |
| Autoradio Center | KARAA `SW1PSAV` + option câble *Autoradio Chinois* | [Interface PSA système VAN](https://www.autoradiocenter.fr/interface-commande-au-volant/580-interface-psa-systeme-van.html) |

### 2.3 Raccordement sur l'autoradio `ac8257`

| Fil sortant de l'interface | Fil du faisceau autoradio | Fonction |
|---|---|---|
| **KEY 1** | `KEY1` (souvent marron ou orange/noir) | Signal résistif 1 |
| **KEY 2** | `KEY2` (souvent gris ou vert/noir) | Signal résistif 2 |
| **GND** | `GND` (noir) | Masse de référence, obligatoire |

Les couleurs sont indicatives : vérifier les étiquettes du faisceau de l'autoradio.

### 2.4 Installation et apprentissage

1. **Matériel**
   - débrancher l'autoradio ;
   - intercaler le faisceau ISO de l'interface entre les prises de la 307 et le faisceau de l'autoradio ;
   - brancher le boîtier électronique **en dernier**, pour qu'il s'initialise correctement sur le réseau du véhicule.
2. **Réglages Android**
   - laisser le réglage **CANBUS** de l'autoradio sur **Aucun / None** : le signal arrive en analogique ;
   - mettre le contact ;
   - ouvrir l'application d'**apprentissage du volant** (*SWC* / *Steering Wheel*, dans *Paramètres > Voiture*) ;
   - appuyer sur **Démarrer**, choisir une fonction à l'écran (par exemple `Volume +`), puis maintenir la touche correspondante du comodo 1 à 2 secondes ;
   - répéter pour `Volume -`, `Suivant`, `Précédent`, `Mute`, `Source`, puis **Terminer / Sauvegarder**.
3. **Afficheur multifonction**
   - l'écran d'origine garde l'heure, la date et la température extérieure ; les informations radio/CD n'y apparaissent plus ;
   - l'heure se règle avec les deux boutons de son contour.

### 2.5 Ce que le boîtier ne fait pas : lire le VAN pour Blobora

Le boîtier **écoute** le VAN, mais il ne garde que les trames des touches du comodo et ne restitue qu'une **résistance** sur `KEY1`/`KEY2`. Il ne transmet **aucune donnée** à l'autoradio : ni vitesse, ni portes, ni températures, ni ordinateur de bord. Le port USB présent sur certains Connects2 sert à la mise à jour de leur micrologiciel depuis un PC, pas à un flux de données.

Il ne remplace donc ni [PSAVanCanBridge](../adapters/psa-vancanbridge.md) ni le [récepteur VAN passif](../adapters/psa-van-recepteur-passif.md) : pour Blobora, il ne fournit que des appuis de touches, comme un comodo résistif.

---

## 3. Le faisceau du boîtier comme point de raccordement d'une carte VAN

Le boîtier lit le VAN par la prise ISO : son faisceau en T fait donc passer, entre la voiture et l'autoradio, les signaux que cherche la carte VAN ([J7.1 §3](j7-1-peugeot-307-installation.md) : VAN DATA, VAN DATAB, +VAN, GND).

**Ce qu'il apporte**
- un **point de piquage** pour VAN DATA / VAN DATAB sans toucher au faisceau d'origine de la 307 ;
- une **alimentation après contact**, que le boîtier génère et que la prise ISO PSA ne fournit pas : abaissée par un petit convertisseur 12 V → 5 V, elle peut alimenter la carte, qui s'éteint alors avec la voiture ;
- un montage **réversible**, tout en connecteurs ISO.

**Ses limites**
- le faisceau Connects2 ou KARAA est **propriétaire** : piquer dessus suppose de l'ouvrir ou de souder sur ses fils, ce qui fait perdre la garantie ;
- une **rallonge ISO mâle/femelle générique** offre le même point de piquage pour le VAN, sans le boîtier ; il ne manque alors que l'après-contact ([guide §1.6](peugeot-307-bus-van-guide.md)) ;
- le brochage de la prise ISO de **ce** véhicule reste à mesurer avant tout raccordement ([J7.1 §3 et §5](j7-1-peugeot-307-installation.md)).

**En résumé :** si le boîtier est acheté de toute façon, son faisceau est un bon point de raccordement, surtout pour son après-contact. Si la carte VAN est le but, une simple rallonge ISO en T suffit.

---

## 4. Option B — Une carte ESP32 à la place du boîtier

### 4.1 Principe

Une carte qui écoute le VAN Confort voit les mêmes trames que le boîtier, y compris celles du comodo. Elle peut donc **récupérer les commandes au volant sans boîtier dédié**. Le format et l'identifiant des trames du comodo sur la 307 restent **à identifier par capture** ; ne pas reprendre un identifiant d'un autre véhicule sans mesure.

D'après sa documentation, PSAVanCanBridge gère déjà la commande radio sous volant ([récepteur passif §3](../adapters/psa-van-recepteur-passif.md)) ; la forme sous laquelle il la restitue à un autoradio Android reste à vérifier dans le dépôt amont.

### 4.2 Deux façons de transmettre les touches à l'autoradio

| Voie | Fonctionnement | Avantages | Limites |
|---|---|---|---|
| **USB (ou Bluetooth) → Launcher** | La carte envoie un événement ; le fournisseur `PSA_VAN` le traduit en action ([guide §2.6](peugeot-307-bus-van-guide.md)). | Chaque touche, appui long ou combinaison peut déclencher l'action voulue ; les données du véhicule passent par le même lien. | Ne fonctionne qu'une fois Android démarré et l'application lancée ; autorisation USB à gérer au démarrage ; sans root, limité au volume et aux sessions média ; contrat Vehicle API à étendre ([ID-05](../../IDEES.md)). |
| **Sortie résistive émulée sur `KEY1`/`KEY2`** | La carte commande un potentiomètre numérique ou une échelle de résistances commutée par optocoupleurs ; l'autoradio croit recevoir un comodo résistif. | L'apprentissage du volant de l'autoradio fonctionne tel quel, sans application ; solution la plus robuste. | Électronique un peu plus complexe ; fonctions limitées à celles de l'apprentissage du poste. |

Les deux voies se combinent : le résistif pour les touches de base, l'USB pour les données du véhicule et les fonctions avancées du Launcher.

La sortie résistive agit sur l'**autoradio**, pas sur le bus : elle respecte la règle de lecture seule du VAN ([guide §2.5](peugeot-307-bus-van-guide.md)).

### 4.3 L'après-contact, à ne pas oublier

Le boîtier du commerce ne sert pas qu'aux touches : il **fournit l'après-contact à l'autoradio**. Sans lui, il faut une autre solution, sinon l'autoradio reste alimenté et vide la batterie :
- **la carte commande un relais** qui fournit l'ACC quand elle lit « contact mis » sur le VAN ; cohérent avec le reste du montage, mais un défaut peut empêcher l'autoradio de s'allumer ou de s'éteindre ;
- **un APC pris dans la boîte à fusibles**, avec fusible et relais ;
- **le +VAN** de la prise ISO, activé au déverrouillage et coupé après temporisation ([guide §1.6](peugeot-307-bus-van-guide.md)).

---

## 5. Quelle option choisir

| Besoin | Conseil |
|---|---|
| Commandes au volant fiables tout de suite | Connects2 `CTSPG006.2` + `CTMULTILEAD.2`, d'occasion si possible. |
| Carte VAN envisagée à moyen terme | KARAA `SW1PSAV` en solution d'attente bon marché, puis la carte ESP32 qui le remplacera. |
| Carte VAN déjà prévue | Pas de boîtier : rallonge ISO en T, sortie résistive émulée et/ou USB, après-contact par relais ou APC. |

---

## 6. À vérifier avant achat ou montage

1. Autoradio d'origine (RD3 attendu) et date de fabrication : un RD4 signifie un confort en CAN, et un autre boîtier ([guide §1.3](peugeot-307-bus-van-guide.md)).
2. Compatibilité annoncée par le revendeur pour la 307 de 2004 et pour un autoradio Android générique.
3. Présence et libellé de `KEY1`, `KEY2` et `GND` sur le faisceau de l'autoradio `ac8257`.
4. Brochage réel de la prise ISO avant tout piquage ([J7.1 §3](j7-1-peugeot-307-installation.md)).
5. Pour l'option ESP32 : identifiant et format des trames du comodo, par capture en lecture seule ; forme de restitution des touches par PSAVanCanBridge.
6. Consommation en veille de l'ensemble.

## 7. Références

- [Guide du bus VAN de la 307](peugeot-307-bus-van-guide.md)
- [Plan d'installation J7.1](j7-1-peugeot-307-installation.md)
- [Adaptateur PSAVanCanBridge](../adapters/psa-vancanbridge.md) · [Récepteur VAN passif](../adapters/psa-van-recepteur-passif.md)
- [Profil véhicule Peugeot 307](../vehicles/peugeot-307-2004-aee2001.md)
- Liens revendeurs : voir §2.2. Ils identifient des produits, ils ne valent ni test ni validation de compatibilité.
