# Référence visuelle et thèmes du Launcher

**Référence active unique :** [prototype navigateur](../../../../apps/launcher/prototype/), fichier source [index.html](../../../../apps/launcher/prototype/index.html).

Automotive Launcher et le Mode Autoradio de Portal doivent présenter le même écran et suivre les mêmes choix d’ergonomie. Le prototype du dépôt Automotive est l’original. Portal embarque une copie publiée de ce fichier pour fonctionner sans dépendance à un serveur de développement ; sa provenance doit indiquer le commit Automotive exact. Chaque évolution visuelle met à jour l’original et sa copie Portal dans le même lot de livraison. Les différences de données sont injectées par un adaptateur, jamais par un second dessin d’écran.

## Archives

- L’ancienne interface verte utilisée par l’APK est conservée comme thème alternatif dans [apps/launcher/themes/green/index.html](../../../apps/launcher/themes/green/index.html). Elle n’est plus la référence ni une cible de développement.
- L’ancienne interface verte de Portal reste disponible dans son historique et dans l’archive du module Cloud ; elle ne doit plus être ouverte en Mode Autoradio.
- Les maquettes précédentes restent des archives de conception. Les nouvelles captures et validations doivent désigner le prototype ci-dessus.

## Synchronisation

1. Modifier et relire le prototype Automotive.
2. Copier exactement son HTML dans `Blobora-Portal/public/assets/cloud/launcher-prototype/index.html`.
3. Mettre à jour la provenance Portal avec le SHA du commit Automotive.
4. Mettre à jour l’intégration Portal et le Launcher Android dans les PR concernées.
5. Contrôler que les deux interfaces chargent le même contenu ; aucune validation matérielle n’est implicite.

La copie Portal est un artefact de distribution nécessaire aux dépôts indépendants, pas une maquette concurrente. Le simulateur Portal devra alimenter le prototype via un contrat de données versionné au jalon CLD-05 prévu ; les contrôles ne doivent pas fabriquer de valeurs hors session active.

## LCH-13 — Référence unique

Cette tâche formalise le prototype comme référence, archive sans supprimer l’ancien thème vert et définit la synchronisation entre dépôts. L’intégration du prototype dans l’APK et l’adaptateur de simulation sont des critères de suivi séparés ; tant qu’ils ne sont pas validés, le prototype reste navigateur et l’APK n’est pas réputé aligné.
