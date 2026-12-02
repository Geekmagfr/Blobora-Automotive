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
2. lire l'architecture existante ;
3. rechercher les solutions open source ;
4. vérifier licences et dépendances ;
5. décider `REUSE / ADAPT / DEPEND / INSPIRE / REJECT` ;
6. proposer une petite étape ;
7. coder ;
8. tester ;
9. documenter.

Ne jamais effectuer un gros refactor opportuniste.

## Audit open source obligatoire

Avant intégration significative, revérifier les dépôts de `docs/OSS_AUDIT.md`.

Vérifier séparément :
- licence du code ;
- licences des dépendances ;
- modèles 3D ;
- images ;
- logos ;
- noms/marques.

Ne jamais copier du code externe sans analyse de licence.

## Légèreté

La cible peut avoir :
- Android ancien ;
- CPU ARM ancien ;
- 1 Go de RAM ou moins ;
- GPU faible ;
- WebView ancien ;
- OpenGL ES limité ;
- firmware non standard.

Toute nouvelle dépendance doit être justifiée par sa nécessité, taille, RAM, CPU, démarrage, compatibilité et licence.

## Première fonctionnalité Alpha : diagnostic Android

Avant de construire une grosse UI, détecter :
- `Build.VERSION.SDK_INT` ;
- `Build.VERSION.RELEASE` ;
- fabricant/modèle ;
- ABI/CPU ;
- RAM ;
- stockage ;
- résolution/densité ;
- WebView ;
- OpenGL ES ;
- capacités utiles.

Comparer les valeurs déclarées et observées.

Exemple :
```text
Version annoncée : Android 13
Version exposée par les API : Android 9 — API 28

⚠ Incohérence détectée
Les informations déclarées par le firmware diffèrent
de l'environnement Android réellement exposé.
```

Ne pas accuser le constructeur de mentir sur un simple indice. Employer un vocabulaire factuel.

Exporter le diagnostic en JSON.

## Capability Manager

Les extensions déclarent leurs prérequis :
```json
{
  "requires": {
    "androidApi": 26,
    "webview": true,
    "opengles": "2.0"
  }
}
```

Résultats :
- compatible ;
- compatible en mode dégradé ;
- incompatible.

Une capacité manquante ne doit jamais provoquer un crash.

## Architecture

Le Core ne connaît pas :
- Peugeot ;
- CAN Peugeot ;
- OBD ;
- FM/DAB+ ;
- 3D ;
- marque d'autoradio.

Il connaît seulement :
- Extension ;
- Vehicle ;
- VehicleState ;
- VehicleEvent ;
- DataProvider ;
- Command ;
- Widget ;
- Theme ;
- Permission ;
- Capability ;
- API version.

Les spécificités vont dans Vehicle Profiles, Hardware Adapters et Extensions.

## Sécurité

Par défaut :
```text
vehicle.write = OFF
obd.write = OFF
can.write = OFF
```

Une extension web ne reçoit jamais directement le CAN, USB brut, filesystem global ou API Android arbitraire.

Lecture avant écriture. Le prototype initial reste en lecture seule côté véhicule.

## Simulateur

Le simulateur est un composant officiel. Il doit permettre de tester états, événements, OBD logique, CAN logique, scénarios, replay et profils Android.

Un contributeur doit pouvoir travailler sans posséder la Peugeot.

## Validation

Ordre privilégié :
```text
Unit → Integration → Simulator → Emulator/BlueStacks/Tablet → Head Unit → Peugeot
```

## PR

Une PR doit avoir un objectif unique, des tests, une validation et une documentation minimale.

## 3D

La 3D est une extension. Elle consomme des états sémantiques :
`DOOR_DRIVER_OPEN`, `HAZARD_ON`, `HEADLIGHT_HIGH`, `BRAKE_ON`, `LOW_FUEL`, `ENGINE_OVERHEAT`.

Jamais de trames CAN directement dans la 3D.

## Definition of Done

Une fonctionnalité est terminée seulement si elle est :
- testée ;
- documentée ;
- modulaire ;
- légère ;
- sécurisée ;
- compatible ou explicitement dégradée ;
- sans dépendance non auditée.

En cas d'incertitude : ne pas inventer. Documenter `unknown`.


## Mini-site de présentation

Le mini-site statique fait partie des livrables du projet. Maintenir à jour ses rubriques Launcher, Companion, Cloud et Blobbox, sa vision, sa roadmap, ses liens et son journal des jalons. Présenter l'état réel du dépôt ; ne pas annoncer une fonction comme achevée avant sa validation.

### À chaque jalon franchi

Quand un jalon de docs/ROADMAP.md est terminé et validé :
1. mettre à jour le site avec les évolutions réellement livrées ;
2. ajouter au journal le numéro du jalon, le numéro de version, la date de validation au format AAAA-MM-JJ et un résumé des évolutions ;
3. capturer une image de la page illustrant cette entrée et l'enregistrer sous blobora-automotive-mini-site/assets/captures/jalons/Jx-vX.Y.Z.png ;
4. afficher la capture dans le journal avec un texte alternatif décrivant le jalon ;
5. vérifier les dates, versions, liens et captures.

Ne jamais fabriquer une capture ni une date de validation. Tant qu'un jalon n'est pas franchi, le laisser en attente sans lui attribuer une version livrée. Privilégier une capture de bureau et ajouter une capture mobile lorsque le changement touche cette mise en page. Vérifier la provenance et les droits des nouvelles images, et garder le site léger et utilisable sur téléphone.

Distinguer dans le texte les exigences fournies par le propriétaire, leur interprétation et les fonctions effectivement implémentées.
