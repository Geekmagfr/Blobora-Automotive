# IDEES.md — Boîte à idées Blobora Automotive

**Rôle :** conserver les pistes produit et techniques qui ne sont pas encore des tâches validées. Une idée n'est ni une spécification complète ni une promesse de réalisation.

## Règles

- Une idée reçoit un identifiant stable `ID-xx`, jamais renuméroté ni réutilisé.
- Une idée reste ici tant qu'Eric n'a pas explicitement demandé son étude ou son intégration dans la roadmap.
- Son passage en développement nécessite une décision explicite, une spécification, des critères d'acceptation et une ou plusieurs tâches dans la roadmap du composant concerné.
- Ne pas transformer spontanément une idée en tâche de sprint.
- Une idée écartée reste dans le fichier avec ⊘, la date et la raison.

**Légende :** ☐ à étudier · ◐ étude en cours · ☑ acceptée et intégrée à une roadmap · ⊘ écartée.

---

## Interface et expérience embarquée

- ☐ **ID-01 — Écran complémentaire en partie haute du tableau de bord**  
  Étudier l'ajout d'un écran dédié installé dans la partie haute du tableau de bord, en complément de l'autoradio principal. Il pourrait afficher en un coup d'œil des informations utiles à la conduite et des états du véhicule : ouvrants (portes et coffre), éclairage et clignotants, warnings, ainsi que certaines données moteur ou de déplacement lorsque leur source est fiable. Pour la Peugeot 307 de référence, étudier une alimentation des états de carrosserie par VAN/BSI via le fournisseur validé, et l'OBD-II en complément pour les données moteur.  
  **À préciser avant spécification :** emplacement et dimensions, lisibilité et luminosité, type d'écran, alimentation et mise en veille, liaison avec le système principal, contenu exact, comportement en cas de perte de données et contraintes de sécurité. Ne pas présumer que les signaux sont déjà disponibles ou validés.

- ☐ **ID-02 — Personnalisation avancée du tableau de bord Launcher**  
  Étudier la disposition, la taille et l'activation des widgets, ainsi que la sélection du véhicule et des sources de données. À articuler avec la configuration du Launcher décrite dans le cahier des charges Cloud.

- ☐ **ID-03 — Visualisation 3D du véhicule**  
  Étudier une représentation 3D interactive du véhicule dont les états visuels sont alimentés uniquement par la Vehicle API sémantique. La 3D reste une extension facultative et ne doit pas être une dépendance du Core.

- ☑ **ID-17 — Animations OEL Pioneer (.lkd) dans le Launcher** — Développement explicitement demandé par Eric le 13/12/2026, périmètre initial limité au widget rectangulaire d’animation seule, avec intégration des 83 clips. En cours sous [LCH-16](docs/components/launcher/ROADMAP.md) ; décisions et provenance dans le [cahier des charges](docs/ideas/pioneer-oel-lkd.md). Les clips sont présents avec un statut de licence amont non déterminé.

## Données, trajets et véhicule

- ☐ **ID-04 — Rapports avancés de trajets et coûts**  
  Approfondir les analyses par trajet, plein, kilométrage, coût carburant/énergie et comparaison de périodes, en conservant la provenance des valeurs mesurées, calculées ou saisies.
- ☐ **ID-05 — Commandes au volant**  
  Étudier la détection et la prise en charge des commandes au volant selon les interfaces réellement présentes sur chaque autoradio et véhicule. Ne pas supposer qu'elles passent toutes par le CAN. Sur la 307 VAN, les appuis de la commande radio sous volant circulent en trames numériques : pistes dans le [guide du bus VAN §1.5 et §2.6](docs/hardware/peugeot-307-bus-van-guide.md) ; solutions du commerce (Connects2 `CTSPG006.2`, KARAA `SW1PSAV`) et remplacement par une carte ESP32 dans [Commandes au volant de la 307](docs/hardware/peugeot-307-commandes-au-volant.md).
- ☐ **ID-06 — Contrôle FM / DAB+**  
  Étudier les possibilités de contrôle radio selon le matériel et les API documentées de l'autoradio.
- ☐ **ID-07 — Caméras et vision périphérique**  
  Étudier les caméras compatibles, les flux, l'alimentation, la latence et les traitements possibles sur Blobbox. Toute fonction d'aide à la conduite nécessiterait une validation spécifique et ne serait pas présentée comme homologuée.

## Simulation dynamique et aide au changement de rapport

- ☑ **ID-11 — Simulation cohérente moteur/transmission et instrumentation** — Proposition d'Eric du 10/12/2026, enrichie en collaboration avec l'assistant : mode manuel indépendant pour les anomalies et mode dynamique corrélant vitesse, régime, rapport et charge ; compteurs à aiguille doublés d'une valeur numérique. Orientation acceptée le 10/12/2026, réalisation planifiée dans [SIM-01, SIM-09 et SIM-10](docs/simulator/ROADMAP.md). Voir [cadrage](docs/ideas/dynamic-simulator-gear-advisor.md).
- ☑ **ID-12 — Indicateur de changement de rapport et calibration** — Proposition d'Eric du 10/12/2026 : reproduire un indicateur de changement de rapport moderne dans le simulateur, puis en faire une fonctionnalité de rétrofit consultative. Complément de l'assistant approuvé : estimation par vitesse/régime si aucun signal direct fiable, calibration et suppression des conseils en cas d'incertitude. Voir [LCH-08 et LCH-09](docs/components/launcher/ROADMAP.md) et [cadrage](docs/ideas/dynamic-simulator-gear-advisor.md). Aucun accès véhicule validé.

- ☐ **ID-14 — Inventaire fonctionnel complet du simulateur et réseaux logiques** — Proposition d'Eric du 10/12/2026 : instrumentation, ODB, EMF, confort, audio, carrosserie, sécurité, stationnement, CAN motopropulseur, diagnostic et ligne K, alertes huile et température. Hypothèses réseau à vérifier ; simulation synthétique indépendante du véhicule réel. Voir [fiche ID-14](docs/ideas/simulator-functional-inventory.md). Liens : ID-03, ID-11, ID-12, ID-13.

## Plateforme et extensions

- ☐ **ID-08 — Thèmes et forks de l'interface**  
  Étudier les mécanismes de thèmes et de variantes de Launcher sans dupliquer le Core.
- ☐ **ID-09 — Catalogue d'extensions communautaires**  
  Étudier la distribution, la signature, les permissions et l'audit de licence des extensions.
- ☐ **ID-10 — Installation multi-véhicules**  
  Étudier la gestion de plusieurs profils véhicule et le changement de profil sans modifier le noyau.

- ☑ **ID-13 — Packs de profils véhicule importables et partage communautaire** — Proposition d'Eric du 10/12/2026 : regrouper dans une archive le modèle 3D, les profils VAN/CAN et fournisseurs, les apprentissages des commandes, la fiche technique et les calibrations moteur/transmission pour une expérience plug-and-play maximale. Les packs incomplets doivent rester utilisables, avec finalisation guidée par l'utilisateur. Étudier une bibliothèque communautaire permettant de partager les profils complets ou partiels. Voir [fiche de cadrage ID-13](docs/ideas/vehicle-profile-packs.md). Liens : ID-03, ID-05, ID-09, ID-10, ID-11 et ID-12 ; Premier lot CORE-10 : contrat et inspection ; installation et catalogue restent à planifier.

- ☑ **ID-15 — Configuration personnelle transportable** : fichier optionnel info-perso.json, données privées séparées des packs communautaires, import volontaire, export privé explicite ; piste transversale Blobora. Voir [cadrage](docs/ideas/personal-config-diagnostic.md).
- ☑ **ID-16 — Diagnostic permanent, partage et adaptation automatique** : diagnostic autonome enrichi (CORE-09), écran permanent dans le Launcher (LCH-01), démarrage léger et adaptation par Capability Manager (LCH-02/CORE-05), Companion en consultation facultative. Voir [cadrage](docs/ideas/personal-config-diagnostic.md).

---

Une idée ne devient pas automatiquement une fonctionnalité. Les propositions restent soumises à faisabilité, sécurité, performances, compatibilité matérielle et audit des licences.

## Mémoire des idées, ressources et enseignements

Le présent registre conserve également les pistes de veille et les enseignements, pas uniquement les fonctionnalités à développer. Les règles communes sont définies dans [Blobora Project Template — gouvernance des idées et connaissances](https://github.com/Geekmagfr/Blobora-Project-Template/blob/main/docs/IDEAS-AND-KNOWLEDGE.md).

- Préserver les identifiants, les textes et les états existants ; ne jamais renuméroter ni réutiliser un identifiant.
- Pour toute nouvelle entrée, séparer la proposition initiale, les compléments, les faits vérifiés et la décision du mainteneur.
- Préciser l'origine lorsqu'elle est connue (mainteneur, contributeur, agent IA, co-construction, projet tiers ou expérimentation). Ne pas inventer la provenance des idées historiques.
- Une idée acceptée reste liée à la spécification, aux critères d'acceptation et à la roadmap correspondants.
- Conserver les ressources open source utiles même lorsqu'elles ne sont pas retenues. Noter la source officielle, la date d'étude, la licence et l'état de maintenance uniquement lorsqu'ils ont été vérifiés, ainsi que l'intérêt envisagé ou la raison du rejet.
- Les analyses détaillées, tests de compatibilité et audits de licence restent dans des fiches dédiées, reliées depuis le registre.
- Conserver les enseignements qui évitent de refaire une étude, avec un lien vers les preuves, tests ou décisions.
- Ne pas archiver de secrets, données personnelles ou détails de sécurité exploitables.

### Veille et ressources open source

Aucune ressource tierce supplémentaire n'est enregistrée par cette mise à jour. Ajouter une entrée seulement après identification d'une source fiable ; ne pas présenter une piste comme auditée ou approuvée.

### Décisions et enseignements

Les décisions techniques restent dans les documents normatifs et les ADR lorsqu'ils existent. Ajouter ici un résumé et un lien seulement si l'enseignement est réutilisable ; éviter les copies divergentes.

