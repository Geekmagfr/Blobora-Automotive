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
Intérêt : launcher aftermarket et simplicité.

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
