# Launcher — cadrage fonctionnel

## Rôle
Gérer l'écran d'accueil de l'équipement Android embarqué, afficher les widgets, permettre la navigation entre les applications et présenter les informations véhicule accessibles.

La checklist fonctionnelle vivante et les points à préciser sont suivis dans [FEATURE_CHECKLIST.md](FEATURE_CHECKLIST.md).

## Fonctions décrites à ce stade
- écran d'accueil et widgets ;
- navigation entre applications ;
- affichage d'informations récupérées par bus véhicule ou OBD-II.
- thème clair/sombre sélectionnable manuellement ou automatiquement selon le soleil ou, lorsque disponible, l'état des phares.

La maquette navigateur contient aussi l’historique local des pleins (LCH-34) et un widget facultatif d’estimation du coût du trajet (LCH-35). Ces prototypes restent distincts des fonctions livrées dans l’APK : aucune donnée de consommation réelle, connexion au bus, synchronisation Portal ou qualification Android n’est fournie par ces tâches.

## Préférences d'apparence (LCH-10)
Le choix clair/sombre est enregistré localement. Le mode solaire calcule les horaires du jour hors ligne à partir d'une position approximative conservée localement lorsque la permission de localisation approximative a été accordée. Sans position, le Launcher utilise une position indicative liée au fuseau horaire ; aux latitudes où le soleil ne se lève ou ne se couche pas, il utilise une plage de repli 07:00–20:00. Aucun service météo ni appel Internet n'est utilisé.

Le mode phares est exposé dans les préférences, mais la lecture d'un signal de phares véhicule dépendra d'une source Vehicle API validée. Tant qu'aucun signal n'est fourni, le Launcher suit les mêmes horaires solaires. Cette option ne commande jamais l'éclairage du véhicule.

## Dépendances et frontières
Le Launcher consomme des états sémantiques depuis la Vehicle API et les adaptateurs disponibles. Il ne décode pas directement de trames CAN constructeur. Il doit rester utilisable dans les limites de performances et de connectivité de l'équipement cible.

## À compléter depuis le cahier des charges individuel
Écrans et parcours, personnalisation, widgets, permissions, sources véhicule exactes, compatibilité Android, fonctionnement au démarrage, modes dégradés, critères d'acceptation et tests.

La cible exacte doit préciser si « Android Auto » désigne un autoradio sous Android, la projection Android Auto depuis un téléphone ou Android Automotive OS.

## Interfaces interchangeables

La proposition validée le 15/12/2026 est détaillée dans [Theme Engine & Universal Widgets](THEME_ENGINE.md). Origin est le thème historique par défaut ; Horizon constitue la première alternative. Le web Auto Cloud est la première cible de réalisation, suivie du report local puis Android après validation ergonomique.

## Validation visuelle Origin (LCH-37)

[Procédure de développement et qualification](VISUAL_VALIDATION.md) : aperçu de l'adaptation HTML/CSS Android sans APK, puis validation sur émulateur. Les thèmes alternatifs restent hors lot.
