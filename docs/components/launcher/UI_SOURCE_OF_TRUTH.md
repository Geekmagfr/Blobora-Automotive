# Référence visuelle et thèmes du Launcher

**Référence active unique :** la copie Portal du Mode Autoradio, [`public/assets/cloud/launcher-prototype/index.html`](https://github.com/Geekmagfr/Blobora-Portal/blob/main/public/assets/cloud/launcher-prototype/index.html), avec ses scripts et feuilles de style ([ADR-0018](../../DECISIONS.md), décision d’Eric du 14/12/2026). Elle remplace la référence Automotive fixée par LCH-13.

Le Mode Autoradio d’Auto Cloud, la maquette locale `apps/launcher/prototype/` et le Launcher Android partagent la même référence visuelle. L’APK utilise `apps/launcher/ui/index.html`, une adaptation sans script qui reprend la composition, la palette et la hiérarchie de la référence ; les applications installées, bureaux et actions Android y sont injectés depuis l’état local. Les actions d’édition ouvrent les réglages et sélecteurs natifs. Cette différence technique ne crée pas une deuxième maquette visuelle.

Toute modification visuelle part de Portal, puis est reportée dans la maquette locale et dans l’adaptation Android. Une évolution web d’Auto Cloud n’est jamais écrasée par une évolution du Launcher Android. La CI Android impose des fichiers d’interface script-free et hors ligne : ce garde-fou ne doit pas être retiré.

## Thèmes d’interface

La référence unique Portal devient multi-thèmes : **Blobora Origin** désigne l'interface active historique (et non l'archive verte), **Blobora Horizon** la première alternative. Les thèmes partagent les mêmes widgets et préférences métier ; ils ne changent pas la direction Portal → Automotive ni les garde-fous Android. Voir [THEME_ENGINE.md](THEME_ENGINE.md).

### Exception de périmètre — LCH-34

Le panneau carburant de LCH-34 est un prototype web interactif demandé pour le Launcher virtuel. Il reste dans `apps/launcher/prototype/` et n’est pas livré dans l’adaptation Android ni dans Portal : ces interfaces script-free et la source Cloud ont des cycles de livraison distincts. Aucune valeur véhicule réelle n’est connectée.

## Archives

- L’ancienne interface verte utilisée par l’APK et sa feuille CSS sont conservées sous apps/launcher/themes/green/ comme thème alternatif futur. Elles sont retirées du rendu courant et ne font plus l’objet de développement.
- L’ancienne interface verte Portal est conservée dans src/Modules/Cloud/templates/archives/ et sa CSS sous public/assets/cloud/archive-green/. Aucune route active ne doit l’afficher.
- Les maquettes antérieures restent des archives de conception. Les nouvelles captures et validations désignent le prototype ci-dessus.

## Intégration et synchronisation

1. Concevoir et relire l’évolution dans Portal (tâche CLD), sur le portail local.
2. Reporter les évolutions communes dans la maquette locale `apps/launcher/prototype/` par fusion à trois voies (`git merge-file`), en gardant ce qui est propre à Automotive : serveur local, `/api/clock`, clips embarqués.
3. Reporter les évolutions visuelles dans l’adaptation script-free `apps/launcher/ui/index.html` et dans les vues natives (tâche LCH).
4. Noter dans la PR Automotive le commit Portal repris et lier les PR des deux dépôts.
5. Ne jamais recopier un fichier d’Automotive sur la copie Portal ; restent propres à Portal l’adaptateur du simulateur, le widget Voiture, les imports dans IndexedDB et la route d’horloge.

Le WebView Android reste local et hors ligne, sans JavaScript ni pont natif ; le simulateur Portal utilise le JavaScript de la page prototype et envoie les snapshots synthétiques de sa session par postMessage v1, même origine. Le prototype rejette les messages d’une autre origine ou sans provenance SIMULATED. Aucun lien de simulation ne correspond à une source véhicule réelle.

## Extension Android propre à ID-17

Les vues Android Pioneer OEL et vu-mètre ne doivent pas être placées dans une rangée séparée au-dessus de l’interface commune. L’accueil occupe l’écran entier et toute présentation de ces widgets doit rester dans la composition du tableau de bord Cloud. L’ancienne rangée noire et son fallback ont été retirés ; l’intégration des vues natives dans les cellules du tableau de bord reste à qualifier. La provenance et le statut de licence des clips sont documentés avec les ressources.

## LCH-13 — Référence unique

*Règle de référence remplacée le 14/12/2026 par l’ADR-0018 : la référence est désormais dans Portal.* Cette tâche établit la maquette comme rendu visuel Android et Portal, archive l’ancien thème vert et versionne le lien entre dépôts. Les préférences Android alimentent les états initiaux de thème/disposition et les applications installées restent découvertes/lancées nativement.

## Adaptation Android — LCH-24

`HomeActivity` fournit les tuiles d’applications, les raccourcis, le bureau courant et les actions éditoriales natives. L’accueil est immersif et plein écran : le WebView ou le fallback API 28 occupe toute la surface, sans rangée noire ni widgets au-dessus de la maquette. La persistance des bureaux et grilles reste sur l’appareil. Les données véhicule absentes apparaissent inconnues ; aucun état du simulateur Cloud n’est injecté dans l’APK. Les vues natives OEL et vu-mètre restent dans le code, mais ne sont pas affichées tant qu’elles ne peuvent pas être intégrées aux cellules du tableau de bord sans pont JavaScript. LCH-24 est clôturée (15/12/2026) ; cette intégration reste suivie par LCH-16 et LCH-17.


## LCH-28 — Diagnostic natif

Le diagnostic reprend les couleurs et rayons de l’accueil Android et la préférence de thème calculée par le Launcher au moment de l’ouverture. L’APK autonome utilise le thème sombre par défaut. Aucun changement au rapport ou aux sondes ; les captures d’émulateur portent uniquement sur l’interface. Le volet web CLD-30 suivra ce parcours sans appel aux sondes.
