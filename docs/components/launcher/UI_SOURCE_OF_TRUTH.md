# Référence visuelle et thèmes du Launcher

**Référence active unique :** le prototype [`apps/launcher/prototype/index.html`](../../../apps/launcher/prototype/index.html).

La même page autonome sert de source visuelle au Launcher Android et au Mode Autoradio Portal. `apps/launcher/ui/index.html` est la copie exacte embarquée dans l’APK ; `HomeActivity` y injecte les applications Android détectées, les préférences de thème/disposition et les actions natives. Portal livre le fichier sous `public/assets/cloud/launcher-prototype/index.html` avec sa provenance. Un changement visuel part du prototype puis met à jour les deux copies dans le même lot de livraison. Les adaptations se limitent aux données et actions ; aucun second dessin d’écran n’est maintenu.

## Archives

- L’ancienne interface verte utilisée par l’APK et sa feuille CSS sont conservées sous [`apps/launcher/themes/green/`](../../../apps/launcher/themes/green/) comme thème alternatif futur. Elles sont retirées du rendu courant et ne font plus l’objet de développement.
- L’ancienne interface verte Portal est conservée dans `src/Modules/Cloud/templates/archives/` et dans l’historique Git ; aucune route active ne doit l’afficher.
- Les maquettes antérieures restent des archives de conception. Les nouvelles captures et validations désignent le prototype ci-dessus.

## Intégration et synchronisation

1. Modifier et relire le prototype Automotive.
2. Copier exactement son HTML dans `apps/launcher/ui/index.html` et dans `Blobora-Portal/public/assets/cloud/launcher-prototype/index.html`.
3. Mettre à jour la provenance Portal avec le commit Automotive exact.
4. Mettre à jour l’injection native Launcher et l’adaptateur Portal sans dupliquer l’écran.
5. Contrôler que les trois fichiers sont identiques et que les PR Automotive/Portal sont alignées.

Le WebView Android reste local et hors ligne, sans pont JavaScript/natif ; il autorise uniquement les interactions JavaScript embarquées dans ce fichier et conserve le fallback d’accessibilité API 28. Portal transmet les snapshots synthétiques de sa session à la page même origine par `postMessage` v1. Le prototype rejette les messages d’une autre origine ou sans provenance `SIMULATED`. Aucun lien de simulation ne correspond à une source véhicule réelle.

## LCH-13 — Référence unique

Cette tâche établit la maquette comme rendu Android et Portal, archive l’ancien thème vert et versionne le lien entre dépôts. Les préférences Android alimentent les états initiaux de thème et de disposition ; les applications installées continuent d’être découvertes et lancées par le code natif.
