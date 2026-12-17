# Launcher Theme Engine & Universal Widgets

**Décision produit :** Eric, 15/12/2026 — proposition Origin/Horizon validée ; réalisation web dans Auto Cloud avant Android. **Statut :** spécifié, pas validé sur autoradio. LCH-29 (cadrage), CLD-31 (première maquette dans Portal).

## Objectif et vocabulaire

Un thème est une interface complète (structure de navigation, composition des régions, surfaces, typographie, présentation des widgets), pas une simple palette. Le mode clair/sombre/auto (LCH-10), la disposition d'un bureau et le profil de performance sont des axes indépendants. Une interface n'accède jamais directement au matériel ou aux bus.

| Thème | ID stable | Intention | État |
|---|---|---|---|
| Blobora Origin | `blobora-origin` | Interface historique active, référence et repli autonome | Défaut |
| Blobora Horizon | `blobora-horizon` | Navigation latérale, grande région de widgets, information et média en colonne ; inspiration OpenLauncher | Première alternative |
| Blobora Pulse | `blobora-pulse` | Compteur central et commandes périphériques | Planifié |
| Blobora Heritage | `blobora-heritage` | Compteurs analogiques, esprit automobile | Planifié |
| Blobora Touring | `blobora-touring` | Navigation, trajets, ordinateur de bord | Planifié |
| Blobora Vision | `blobora-vision` | Télémétrie et véhicule 2D/3D | Planifié |

Le thème vert archivé reste une archive, pas Origin. Les futures alternatives sont des créations Blobora originales ; ne pas reproduire les écrans, marques ou assets de tiers.

## Contrat d'architecture

1. **Core / services** : Vehicle API, GPS, média, horloge, permissions, diagnostics, Capability Manager. Les valeurs gardent unité, provenance et état de disponibilité ; un thème ne fabrique aucune donnée.
2. **Catalogue universel de widgets** : une seule définition et implémentation par type (identifiant stable, propriétés et version, catégories/i18n, variantes compact/standard/étendu, contraintes de taille, capacités requises, cycle de vie, gestes/accessibilité). Aucun widget métier dans un thème ; réutiliser les widgets présents (vitesse, régime, carburant, température, odomètre, trajet, identité, Voiture, OEL/vu-mètre, etc.) et distinguer les fonctionnalités futures (navigation, météo, entretien). Les widgets tiers Android conservent leurs contraintes de fournisseur et ne sont pas exécutables dans la maquette web.
3. **Theme Engine** : registre de manifestes versionnés ; résout une interface autorisée et expose les régions, jetons de présentation et variantes supportées. Une sélection ne charge pas de code distant. Une zone peut accueillir tout widget compatible ; à défaut de place, une autre zone/bureau ou une représentation compacte explicite. Aucun widget supprimé silencieusement.
4. **Préférences** : identifiant de thème indépendant des données widget, unités, langue, véhicule, média, source et mode clair/sombre. Conserver instances/identifiants, réglages et bureaux ; lors d'une différence de zones, mapping non destructif avec répartition déterministe et retour possible. Une absence, incompatibilité ou erreur de chargement revient sur Origin. Pas de modification destructive du stockage lors d'un aperçu.
5. **Rendu** : Portal est la référence unique (ADR-0018). La maquette web locale Automotive reçoit ensuite les changements communs ; Android adapte le rendu sans JavaScript, sans pont natif, hors ligne, avec le fallback accessible API 28. Les widgets natifs Android utilisent les API appropriées uniquement. La vitrine isolée CLD-25 conserve son fonctionnement et ne modifie pas les préférences réelles.
6. **Performance** : profils adaptatif/économique/standard/ultra, selon capacités observées et qualification (CORE-05/06). Les effets lourds, 3D et animation restent optionnels ; ne pas brider une Blobbox capable. Les préférences et la télémétrie sont indépendantes de la qualité graphique. Respect du mouvement réduit, contraste et grandes cibles tactiles ; configuration à l'arrêt, pas d'interaction complexe en conduite.

Exemple de futur manifeste déclaratif, non contractuel tant que le schéma versionné et les signatures ne sont pas spécifiés :

```json
{
  "id": "blobora-horizon",
  "name": "Blobora Horizon",
  "version": "0.1.0",
  "themeApiVersion": 1,
  "author": "Blobora",
  "license": "AGPL-3.0-or-later",
  "capabilities": [],
  "layout": "horizon",
  "fallback": "blobora-origin"
}
```

Le SDK communautaire devra ajouter schéma, validation, intégrité/signature, licences distinctes des ressources, compatibilité, versionnement, mise à jour et rollback. Aucun chargement de thème tiers arbitraire ni JavaScript tiers dans l'APK. Catalogue futur via Auto Cloud ; les thèmes non fiables restent inactifs.

## Première livraison web (CLD-31)

Dans la référence Portal, conserver Origin inchangé par défaut ; rendre le sélecteur « Apparence et thèmes » disponible depuis Personnaliser et Paramètres, en FR/EN. Horizon propose une composition originale à colonne d'information et média verticale, tableau de bord extensible et barre d'actions. Réutiliser les mêmes éléments, catalogue, sélecteur et données du simulateur ; aucune duplication des composants ni réinitialisation de la lecture audio à la bascule. Conserver les bureaux, zones et widgets : dans cette première itération les formats de grille existants sont communs. La carte et la météo ne sont pas inventées : elles rejoindront le catalogue si leurs sources et leur UX sont validées. La disposition et les variantes supplémentaires, le profil matériel et le SDK sont des étapes ultérieures.

Critères de validation :
- Sur nouveau profil, Origin ; changement réversible instantané et persisté localement, valeur inconnue -> Origin.
- Les deux interfaces présentent une organisation réellement différente, mêmes widgets et gestes ; tester au moins 800×480 et 1280×720, clair/sombre, FR/EN, souris/clavier et comportement du mode vitrine.
- Ajouter/déplacer un widget, changer de thème, vérifier identifiants, zones, bureaux, valeurs simulées et réglages intacts ; même lecteur média et pack local. Les données inconnues restent inconnues.
- Pas de nouvel accès réseau ou matériel, ni dépendance externe ; qualification CI et validation visuelle Eric sur Portal local avant portage Android.
- Android : contrôle API 28/36, indépendance du thème et des widgets natifs, repli sûr, qualification performances 800×480 et grand écran, essai matériel distinct.

## Sources et licences

[Dossier d'inspiration fourni par Eric](inspirations/launchers-android-auto.html) (15/12/2026), conservé tel que fourni, SHA-256 `6555e00277220cb765427ba2e89fe33695d52ed4294cacecefb3b99490b8fde4`. Les images sont des liens externes documentaires, pas des ressources embarquées ; consulter en connaissance de cause, ne pas les réutiliser.

- [OpenLauncher](https://github.com/dw2lam/openlauncher) : première inspiration, code public ; vérification 15/12/2026 (métadonnées GitHub : licence null ; racine sans fichier LICENSE). Décision **INSPIRE** uniquement, aucune copie de code/ressource ; réemploi éventuel soumis à autorisation/licence vérifiée.
- AGAMA, CarWebGuru, Car Launcher et Car Nebula : inspirations ergonomiques commerciales, pas de réutilisation de leur interface propriétaire. Toute ressource à distribuer doit avoir sa propre licence.
- Open Headunit : moteur de projection, distinct d'un thème. L'audit du 17/12/2026 a relevé AGPL-3.0 et un module Android applicatif avec dépendances natives. Eric a validé le passage de l'application combinée sous AGPL-3.0 ; le build intégré est suivi par LCH-36. Voir [l'audit Open Headunit](../../OSS_AUDIT.md#open-headunit-audit-du-17122026).

## Découpage

- LCH-29 : ce cadrage, audit, ADR et inventaire (livraison documentaire).
- CLD-31 : moteur minimal et Origin/Horizon dans la référence Auto Cloud (Portal).
- LCH-30 : report web local depuis Portal, préservation de ses adaptations.
- LCH-31 : intégration native Android, sélection locale, fallback, portabilité des widgets et qualification.
- LCH-32 : variantes de rendu, profils adaptatifs et nouveaux thèmes Pulse/Heritage/Touring/Vision par lots validés.
- LCH-33 : spécifier et qualifier le Theme SDK et le catalogue communautaire, après contrat de configuration et sécurité.

Aucune de ces étapes n'autorise l'écriture véhicule. Le portage Android attend la validation UX d'Eric.
