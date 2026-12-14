# Référence visuelle et thèmes du Launcher

**Référence active unique :** le prototype apps/launcher/prototype/index.html.

Automotive Launcher et Mode Autoradio Portal partagent le même rendu visuel. Portal distribue exactement le prototype sous public/assets/cloud/launcher-prototype/index.html. L’APK utilise apps/launcher/ui/index.html, une adaptation sans script qui conserve la composition, la palette, les widgets et la hiérarchie. Les applications installées, raccourcis et bureaux y sont injectés depuis l’état Android local. Les actions de grille et d’édition sont gérées nativement ; aucun pont JavaScript n’est exposé. Cette différence technique ne crée pas une deuxième maquette visuelle.

Toute modification visuelle part du prototype puis met à jour la copie Portal et l’adaptation Android dans le même lot de livraison. La CI Android impose des fichiers d’interface script-free et hors ligne : ce garde-fou ne doit pas être retiré. La provenance Portal conserve le commit Automotive exact.

## Archives

- L’ancienne interface verte utilisée par l’APK et sa feuille CSS sont conservées sous apps/launcher/themes/green/ comme thème alternatif futur. Elles sont retirées du rendu courant et ne font plus l’objet de développement.
- L’ancienne interface verte Portal est conservée dans src/Modules/Cloud/templates/archives/ et sa CSS sous public/assets/cloud/archive-green/. Aucune route active ne doit l’afficher.
- Les maquettes antérieures restent des archives de conception. Les nouvelles captures et validations désignent le prototype ci-dessus.

## Intégration et synchronisation

1. Modifier et relire le prototype Automotive.
2. Reporter ses évolutions visuelles dans l’adaptation script-free apps/launcher/ui/index.html et ses actions dans l’activité Android native.
3. Copier exactement le prototype dans Blobora-Portal/public/assets/cloud/launcher-prototype/index.html.
4. Mettre à jour la provenance Portal avec le commit Automotive exact et le contrat simulateur.
5. Contrôler que les vues Android et Portal sont visuellement alignées et que les PR Automotive/Portal sont liées.

Le WebView Android reste local et hors ligne, sans JavaScript ni pont natif ; le simulateur Portal utilise le JavaScript de la page prototype et envoie les snapshots synthétiques de sa session par postMessage v1, même origine. Le prototype rejette les messages d’une autre origine ou sans provenance SIMULATED. Aucun lien de simulation ne correspond à une source véhicule réelle.

## Extension Android propre à ID-17

Le widget d’animations Pioneer OEL est un emplacement natif dédié au-dessus de l’interface commune. La maquette web locale propose le même sélecteur et les mêmes gestes, sans changer la copie Portal. Sur Android, le widget lit les ressources embarquées dans l’APK sans JavaScript, réseau, pont natif, commande média ou donnée véhicule ; un tap/clic bref passe au clip suivant, et le sélecteur apparaît au survol souris ou après double tap tactile. Le fallback natif API 28 expose le même emplacement accessible. La provenance et le statut de licence des clips sont documentés avec les ressources.

## LCH-13 — Référence unique

Cette tâche établit la maquette comme rendu visuel Android et Portal, archive l’ancien thème vert et versionne le lien entre dépôts. Les préférences Android alimentent les états initiaux de thème/disposition et les applications installées restent découvertes/lancées nativement.

## Adaptation Android du tableau de bord

L’écran Android conserve une seule adaptation HTML/CSS locale, sans JavaScript ni réseau. `HomeActivity` fournit les tuiles d’applications, les raccourcis, le bureau courant et les actions éditoriales natives. La persistance des bureaux et grilles reste sur l’appareil. Les données véhicule absentes apparaissent inconnues ; aucun état du simulateur web n’est injecté dans l’APK. Les widgets OEL et vu-mètre conservent leurs vues Android natives.
