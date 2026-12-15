# Audit open source initial

Ce document est un point de départ. Les dépôts officiels, licences et versions doivent être revérifiés avant toute réutilisation.

## Projets à examiner

### Open Car Project
https://github.com/maldos23/open-car-project  
Intérêt : launcher, dashboard, widgets, architecture Android.

### LiteDash
https://github.com/IrvingGuerra/litedash  
Intérêt : launcher, 3D, OBD, statistiques, tests émulateur. Licence précédemment indiquée : GPL-3.0 ; à revérifier.

### Impulse Launcher
https://github.com/netseek/impulse-home  
Intérêt : React, three.js, WebView, visualisation véhicule, simulateur. Licence de code précédemment indiquée : AGPL-3.0 ; vérifier séparément les assets 3D.

### Helm
https://github.com/Joshumpa/helm  
Intérêt : plateforme Android, SDK, thèmes, OTA. Licence précédemment indiquée : GPL-3.0 ; à revérifier.

### AndrOBD
https://github.com/fr3ts0n/AndrOBD  
Intérêt : OBD, ELM327, diagnostics, plugins. Licence précédemment indiquée : GPL-3.0 ; à revérifier.

### OpenXC Android
https://github.com/openxc/openxc-android  
Intérêt : abstraction générique des données véhicule. Licence précédemment indiquée : BSD-3-Clause ; à revérifier.

### OpenLauncher
https://github.com/dw2lam/openlauncher  
Intérêt : launcher aftermarket et simplicité. Vérification le 15/12/2026 : métadonnées GitHub sans licence et aucun LICENSE à la racine ; décision INSPIRE (Horizon), aucun code, asset ni reproduction d’écran. [Inventaire et contrat des thèmes](components/launcher/THEME_ENGINE.md).

### Kesh Car Launcher
https://github.com/Kesh-2k/kesh-car-launcher  
Intérêt : légèreté et Android ancien. Licence précédemment indiquée : MIT ; à revérifier.

### PSAVanCanBridge
https://github.com/morcibacsi/PSAVanCanBridge  
Intérêt : passerelle PSA VAN/CAN, génération AEE2001, données BSI/carrosserie et exposition HTTP/JSON. La documentation v3 cite notamment la Peugeot 307 SW 2004.

Points d'audit obligatoires :
- confirmer licence du firmware dans le dépôt principal ;
- identifier le dépôt matériel/PCB et sa licence distincte ;
- examiner licences des bibliothèques et composants embarqués ;
- identifier les émissions de messages sur VAN/CAN ;
- déterminer si un mode télémétrie seule existe ;
- vérifier schémas, connecteurs, alimentation, protections et consignes d'installation ;
- séparer réutilisation de code, intégration par API et simple inspiration.

Tant que les licences du code et du matériel ne sont pas confirmées, l'intégration Blobora reste un client indépendant de l'API documentée. Ne pas copier, modifier ou redistribuer le firmware, le PCB ou les fichiers de conception.

Relevé du 13/12/2026 : le README du firmware n'affiche toujours pas de licence ; le dépôt matériel [PSAVanCanBridgeHW](https://github.com/morcibacsi/PSAVanCanBridgeHW) est sous GPL-3.0. Décision proposée : **INSPIRE** (documentation des messages AEE2001 de la 307), sans copie de code.

### VanBus
https://github.com/0xCAFEDECAF/VanBus

Intérêt : bibliothèque Arduino de lecture et d'écriture de trames VAN (ESP8266, ESP32), contrôle et réparation du CRC, mode réception seule `VanBusRx`. Licence relevée le 13/12/2026 : **MIT**. 125 kbit/s uniquement (VAN Confort). Décision proposée : **ADAPT** pour le récepteur passif, en réception seule.

### VanLiveConnect
https://github.com/0xCAFEDECAF/VanLiveConnect

Intérêt : décodage étendu du VAN Confort (ordinateur de bord, radio, alertes…) et diffusion WebSocket JSON. Licence relevée le 13/12/2026 : **MIT**. Développé sur une Peugeot 406 ; la 307 n'est pas citée ; le README ne précise pas si le projet émet sur le bus. Décision proposée : **INSPIRE** (tables de décodage, à confirmer par capture sur la 307).

### esp32_rmt_van_rx
https://github.com/morcibacsi/esp32_rmt_van_rx

Intérêt : lecteur VAN pour ESP32 fondé sur le périphérique RMT, réception seule, VAN Confort et VAN Carrosserie simultanément. Licence relevée le 13/12/2026 : **MIT**. Décision proposée : **ADAPT**, en alternative à VanBus.

Comparaison et recommandation : [récepteur VAN passif](adapters/psa-van-recepteur-passif.md). Ces décisions proposées attendent la revue d'Eric.

### Audio Macross et PeppyMeter (référence visuelle LCH-17)
https://audio.debucquoi.com/#collection · https://github.com/project-owner/PeppyMeter

Intérêt : annuaire de vu-mètres libres consulté le 13/12/2026 pour le style des cadrans à aiguilles ; PeppyMeter y est publié sous **GPL-3.0**, les autres projets sous leurs licences d’origine. Décision : **INSPIRE** seulement. Le widget LCH-17 est dessiné en Canvas Kotlin, sans code, image ni police reprise.

### CarLauncher (référence fonctionnelle LCH-25 à LCH-27)

Intérêt : launcher Android vendu avec son code, sans licence de réutilisation. Principe de lecture des données de l’autoradio et parcours d’apprentissage étudiés le 15/12/2026 dans l’exemplaire acheté par Eric. Décision : **INSPIRE** seulement. Le code, les textes et les écrans Blobora sont écrits à neuf ; seuls des faits d’interopérabilité sont repris (noms de propriétés, de services et de diffusions, numéros de messages, positions de bits).

## Méthode

Pour chaque projet :
1. dépôt officiel et version précise ;
2. licence actuelle du code ;
3. licences des dépendances ;
4. licence des assets, modèles et schémas ;
5. activité et maintenance ;
6. compatibilité technique ;
7. qualité et sécurité ;
8. obligations d'attribution ;
9. compatibilité avec la licence Blobora ;
10. décision REUSE / ADAPT / DEPEND / INSPIRE / REJECT.

Aucune intégration substantielle avant validation de cette analyse.
