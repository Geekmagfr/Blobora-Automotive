# ID-13 — Packs de profils véhicule et bibliothèque communautaire

## Proposition initiale (Eric, 10 décembre 2026)

Le fichier archive prévu pour importer le visuel 3D doit devenir un profil véhicule complet et réutilisable : visuel 3D, profil bus CAN ou VAN, apprentissage des commandes déjà réalisé sur un véhicule réel, fiche technique et apprentissage des régimes moteur. Le but est une expérience aussi plug-and-play que possible. Des archives incomplètes restent fonctionnelles ; l'utilisateur termine la configuration manquante. Les utilisateurs peuvent contribuer et partager leurs packs dans une base communautaire.

## Compléments proposés par l'assistant (à arbitrer)

Qualification : capacité transversale Automotive (Core pour import/validation et compatibilité, Launcher pour l'assistant local, Cloud pour catalogue/partage facultatif, simulateur pour validation synthétique). Réutiliser les contrats et mécanismes de configuration CLD-06/07 lorsqu'ils seront définis, sans confondre configuration personnelle et profil redistribuable. Pas de nouveau dépôt ni de format définitif à ce stade.

### Contenu déclaré par manifeste

| Bloc | Contenu possible | Si absent |
|---|---|---|
| Identité/compatibilité | marque, modèle, génération, variante moteur/boîte, architecture réseau, révisions et matériel/adaptateur compatibles | identité minimale et version indispensables ; incompatibilité ou ambiguïté explicite |
| Fiche technique | motorisation, puissance, couple, rapports, monte pneumatique, sources | saisie guidée ; aucune donnée inventée |
| Vehicle Profile | fournisseurs, signaux sémantiques, mappings déclaratifs CAN/VAN/OBD, priorités et provenance | seuls les signaux confirmés disponibles sont exposés |
| Powertrain Profile | développements de rapports, calibration vitesse/régime, conditions et incertitude | conseils de changement de rapport désactivés tant que non fiables |
| Commandes apprises | mapping des commandes au volant et entrées d'autoradio, méthode, contexte matériel, preuve | apprentissage local guidé, véhicule à l'arrêt lorsque nécessaire |
| Visuel 3D | modèle, matériaux, animations et association aux états sémantiques (portes, coffre, feux) ; licences et attribution par asset | mode 2D ou widgets standard, jamais bloquant pour le Core |
| Scénarios et preuves | fixtures synthétiques, couverture, tests par variante, rapports expurgés | niveau de validation inconnu, tests et qualification requis |
| Métadonnées de distribution | version, auteur/pseudonyme, licence, intégrité, dépendances, changelog, compatibilité API | champs minimaux à spécifier ; absence de signature distincte de confiance |

### Installation et mode dégradé

Importer depuis archive locale hors ligne ou catalogue optionnel ; inspecter identité/compatibilité, contenu et droits, vérifier intégrité, prévisualiser les fonctions utilisables et les champs manquants avant confirmation. Permettre l'import par sections, fusion contrôlée avec réglages personnels, sauvegarde et retour arrière. Conserver les données de calibration locales séparément du pack d'origine, exporter seulement des sections explicitement choisies. Un pack incomplet est utilisable avec les fonctions sûres disponibles ; jamais activer automatiquement une capacité non vérifiée.

### Variantes et confiance

Le profil [Peugeot 307 SW 2004](../vehicles/peugeot-307-2004-aee2001.md) déclare un 1.6 HDi 110 à confirmer ; les exemples de [simulation](dynamic-simulator-gear-advisor.md) utilisent un 2.0 HDi 110 FAP de référence. Ne pas les confondre ni appliquer les rapports du 2.0 au 1.6 sans preuve. Depuis le 14/12/2026, la [fiche technique 1.6 HDi](../vehicles/peugeot-307-1-6-hdi-fiche-technique.md) fournit les données documentaires du 1.6 (moteur, boîte BE4R/5L, développements, régimes) destinées aux sections `technical` et `powertrain` du premier pack 307. La compatibilité d'un pack dépend aussi du calculateur, du BSI, de la boîte, des équipements et de la passerelle. Distinguer documenté, estimé, mesuré, simulé et vérifié ; une validation communautaire sur une variante ne prouve pas une compatibilité universelle.

### Sécurité et communauté

Archive déclarative, aucun script, firmware, commande brute ou installation automatique de code ; mappings d'entrées ne confèrent aucune permission d'écriture CAN/VAN/OBD. Préserver la lecture seule, contrôler les chemins d'extraction, tailles, doublons, liens, compression et types d'assets ; vérifier les schémas et licences indépendamment de la signature. Un pack signé n'est pas nécessairement compatible ni sûr. Prévoir signalement, versions, forks/attribution, historique de revue, retrait et révocation, profils officiels distincts des contributions non vérifiées. Ne jamais publier VIN, trajets, localisation, identifiants, secrets ou traces sensibles ; extraire uniquement les paramètres nécessaires et consentis.

### Phasage proposé (non planifié)

1. Spécifier le manifeste, les sections minimales et la compatibilité avec Vehicle API et profils existants.
2. Import/export local, mode dégradé et sécurité archives ; tests de packs incomplets, malformés et incompatibles.
3. Premier pack de référence synthétique ; qualification par variante sur banc et véhicule réel.
4. Assistant de complétion/calibration, séparation des surcharges locales et export partageable.
5. Catalogue communautaire : recherche, versionnement, validation, modération et contributions ; fonctionnement local sans Cloud conservé.

Recherche des standards et formats (modèles 3D, packaging, catalogues et profils signal) à effectuer avant spécification. Cette fiche archive une idée, sans adoption de dépendance ni changement de contrat public ni ajout de tâche au sprint.


## Personnalisation privée (ID-15, acceptée le 10/12/2026)

Un fichier facultatif info-perso.json peut compléter une archive privée avant remise au propriétaire ; import explicite, stockage séparé du profil et exclusion automatique des exports communautaires. Voir [ID-15/16](personal-config-diagnostic.md). Aucun VIN ni e-mail dans le dépôt ou les fixtures réelles.


## Premier lot accepté CORE-10

[Contrat de manifeste et inspection](../../contracts/vehicle-profile-pack/v1/README.md). ZIP et JSON Schema réutilisent les bibliothèques et dépendances de test existantes ; pas de moteur 3D ni nouveau runtime. GLB est un emplacement réservé, non interprété ni déclaré valide. Les schémas des sections, la qualification, le catalogue et les signatures sont des travaux ultérieurs.
