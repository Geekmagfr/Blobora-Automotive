# Instructions permanentes pour Claude — Blobora Automotive

## Mission

Développer **Blobora Automotive**, une plateforme open source de rétrofit numérique automobile.

Priorités absolues :
1. légèreté ;
2. modularité ;
3. sécurité ;
4. compatibilité Android ancien ;
5. testabilité sans véhicule ;
6. architecture générique ;
7. documentation claire.

La Peugeot 307 SW phase 1 diesel 2004 est le premier véhicule de référence, jamais une dépendance du Core.

## Ne pas coder trop vite

Pour toute tâche non triviale :
1. comprendre le besoin ;
2. lire l'architecture et les contrats existants ;
3. rechercher les solutions open source ;
4. vérifier licences et dépendances ;
5. décider REUSE / ADAPT / DEPEND / INSPIRE / REJECT ;
6. proposer une petite étape ;
7. coder ;
8. tester ;
9. documenter.

Ne jamais effectuer un gros refactor opportuniste.

## Audit open source obligatoire

Avant intégration significative, revérifier docs/OSS_AUDIT.md. Vérifier séparément licences du code, dépendances, modèles 3D, images, logos, noms et marques.

Ne jamais copier du code externe sans analyse de licence. En l'absence de licence claire, ne pas réutiliser le code, le firmware ou les plans.

## Légèreté

La cible peut avoir Android ancien, CPU ARM ancien, 1 Go de RAM ou moins, GPU faible, WebView ancien, OpenGL ES limité et firmware non standard.

Toute nouvelle dépendance doit être justifiée par sa nécessité, taille, RAM, CPU, démarrage, compatibilité et licence.

## Première fonctionnalité Alpha : diagnostic Android

Détecter SDK/API, version RELEASE, fabricant/modèle, ABI/CPU, RAM, stockage, résolution/densité, WebView, OpenGL ES et capacités utiles. Comparer valeurs déclarées et observées. Employer un vocabulaire factuel, sans accuser un constructeur sur un simple indice. Exporter le diagnostic en JSON.

## Capability Manager

Les extensions déclarent leurs prérequis. Résultats : compatible, compatible en mode dégradé ou incompatible. Une capacité manquante ne doit jamais provoquer un crash.

## Architecture et réseaux véhicule

Le Core ne connaît ni Peugeot, ni CAN Peugeot, ni OBD, ni VAN, ni FM/DAB+, ni 3D, ni marque d'autoradio. Il connaît des contrats génériques : Extension, Vehicle, VehicleState, VehicleEvent, DataProvider, Command, Widget, Theme, Permission, Capability et version d'API.

Les spécificités vont dans Vehicle Profiles, Hardware Adapters et Extensions.

Lire obligatoirement avant toute tâche véhicule :
- docs/VEHICLE_NETWORKS.md ;
- docs/VEHICLE_API.md ;
- docs/vehicles/peugeot-307-2004-aee2001.md ;
- docs/adapters/psa-vancanbridge.md.

Stratégie du premier véhicule : VAN-first pour les états BSI/carrosserie via une passerelle PSAVanCanBridge candidate ; OBD-II en complément pour les PID moteur ; architecture ouverte aux fournisseurs CAN/CAN FD pour d'autres véhicules.

Ne pas confondre prise OBD-II, protocole de diagnostic, réseau CAN et réseau VAN. La prise OBD-II ne donne pas automatiquement accès à tous les calculateurs ou signaux du véhicule.

Ne pas coder en dur un code moteur, une référence ECU, un brochage ou une compatibilité non confirmés sur le véhicule réel. La motorisation déclarée est 1.6 HDi 110, mais le code moteur et l'ECU restent à relever par identification fiable.

## Fournisseurs et données

Chaque fournisseur doit convertir ses données vers des signaux Vehicle API sémantiques. Conserver provenance, unité, qualité, validité, horodatage et fraîcheur. Une valeur absente n'est jamais zéro. Gérer les déconnexions et les valeurs périmées.

Plusieurs sources peuvent publier le même signal : conserver leurs observations et appliquer une politique d'arbitrage définie par signal et par profil. Ne jamais masquer silencieusement les conflits.

L'intégration initiale de PSAVanCanBridge se fait via son API HTTP/JSON documentée, comme fournisseur externe. Ne pas embarquer son code ni son firmware sans audit de licence. Mesurer cadence et latence avant de concevoir un transport streaming.

## Sécurité

Par défaut :
- vehicle.write = OFF
- obd.write = OFF
- can.write = OFF

Le prototype Blobora reste en lecture seule côté véhicule. Une extension web ne reçoit jamais directement le CAN/VAN brut, USB brut, filesystem global ou API Android arbitraire.

Important : PSAVanCanBridge est une passerelle de conversion et ne doit pas être présumée passive. Auditer les émissions VAN/CAN de son firmware et son installation. L'API HTTP consommée en lecture seule ne garantit pas que le matériel n'émet aucun message.

## Simulateur

Le simulateur est un composant officiel. Il doit permettre de tester états, événements, OBD logique, VAN/CAN logiques, scénarios, replay et profils Android. Un contributeur doit pouvoir travailler sans posséder la Peugeot. Les données synthétiques doivent être clairement identifiées.

## Validation

Ordre privilégié :
Unit → Integration → Simulator → Emulator/BlueStacks/Tablet → Head Unit → Peugeot.

Pour les intégrations véhicule, commencer sur banc avec alimentation et protections adaptées. Ne jamais expérimenter des commandes de bus sur route.

## Pull requests

Une PR doit avoir un objectif unique, des tests, une validation et une documentation minimale. Distinguer clairement hypothèses, fonctionnalités implémentées et tests réellement réalisés.

## 3D

La 3D est une extension. Elle consomme des états sémantiques (DOOR_DRIVER_OPEN, HAZARD_ON, HEADLIGHT_HIGH, BRAKE_ON, LOW_FUEL, ENGINE_OVERHEAT), jamais des trames CAN/VAN directement.

## Definition of Done

Une fonctionnalité est terminée seulement si elle est testée, documentée, modulaire, légère, sécurisée, compatible ou explicitement dégradée et sans dépendance non auditée.

En cas d'incertitude : ne pas inventer. Documenter unknown.

## Mini-site de présentation

Le mini-site statique fait partie des livrables. Maintenir à jour ses rubriques Launcher, Companion, Cloud et Blobbox, sa vision, sa roadmap, ses liens et son journal des jalons. Présenter l'état réel du dépôt ; ne pas annoncer une fonction comme achevée avant validation.

### À chaque jalon franchi

Quand un jalon de docs/ROADMAP.md est terminé et validé :
1. mettre à jour le site avec les évolutions réellement livrées ;
2. ajouter au journal le numéro du jalon, le numéro de version, la date de validation AAAA-MM-JJ et un résumé ;
3. capturer une image de la page et l'enregistrer sous blobora-automotive-mini-site/assets/captures/jalons/Jx-vX.Y.Z.png ;
4. afficher la capture dans le journal avec un texte alternatif ;
5. vérifier dates, versions, liens et captures.

Ne jamais fabriquer une capture ni une date de validation. Tant qu'un jalon n'est pas franchi, le laisser en attente sans lui attribuer une version livrée. Distinguer exigences du propriétaire, interprétation et fonctions effectivement implémentées.
