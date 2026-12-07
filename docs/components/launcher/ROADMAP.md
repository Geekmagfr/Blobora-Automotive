# Roadmap — Launcher

**Préfixe :** LCH · **Progression initiale :** 0/7

| Jalon composant | Objectif | Tâches | Progression |
|---|---|---|---:|
| LCH-J1 | Diagnostic et socle | LCH-01 à LCH-02 | 0/2 |
| LCH-J2 | Interface et navigation | LCH-03 à LCH-05 | 0/3 |
| LCH-J3 | Données véhicule et validation | LCH-06 à LCH-07 | 0/2 |

## Tâches

- ☐ **LCH-01 — Écran de diagnostic Android** : interface de consultation du rapport produit par le service CORE-06, avec distinction entre valeurs déclarées, observées et inconnues. Export JSON depuis le service Core.
- ☐ **LCH-02 — Socle Launcher et démarrage** : application minimale, cycle de vie, démarrage, navigation de base et erreurs. Dépend de : CORE-04, CORE-05.
- ☐ **LCH-03 — UI commune et système de widgets** : composants partagés avec le Mode Autoradio Cloud et le Companion, sans implémentations divergentes. Dépend de : CLD-02, CORE-04.
- ☐ **LCH-04 — Tableau de bord et widgets essentiels** : écran d'accueil, zones tactiles et informations réellement disponibles. Dépend de : LCH-03, CORE-01.
- ☐ **LCH-05 — Navigation et raccourcis applications** : ordre, icônes et comportement selon les possibilités de l'autoradio. Dépend de : LCH-02, LCH-04.
- ☐ **LCH-06 — Affichage des états véhicule** : vitesse, régime, carburant, ouvrants et éclairage selon disponibilité, fraîcheur et provenance. Dépend de : CORE-03, SIM-01, J7.
- ☐ **LCH-07 — Performance et compatibilité autoradios** : démarrage, mémoire, fluidité et mode dégradé sur émulateurs et appareils représentatifs. Dépend de : LCH-02 à LCH-06.

Le répertoire `apps/launcher/` est actuellement un point d'accueil documentaire. Aucune application Launcher fonctionnelle n'est déclarée livrée.
