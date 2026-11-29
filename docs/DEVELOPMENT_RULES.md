# Règles systématiques

## Avant chaque changement

- identifier le jalon ;
- lire les documents concernés ;
- vérifier l'architecture ;
- rechercher une solution existante ;
- vérifier licences ;
- définir les tests.

## Interdictions

- gros refactor opportuniste ;
- dépendance inutile ;
- code Peugeot dans Core ;
- accès matériel depuis extension web ;
- CAN write pour un prototype ;
- fonctionnalité véhicule sans test simulateur lorsqu'elle est simulable.

## Après chaque changement

- tests ;
- simulateur ;
- émulateur/BlueStacks/tablette si pertinent ;
- documentation ;
- contrôle des logs ;
- mesure mémoire si fonction lourde.

## Performance

Pour toute fonction lourde, mesurer :
- démarrage ;
- RAM ;
- CPU ;
- FPS ;
- stockage ;
- réseau.

## Definition of Done

« Compile » n'est pas synonyme de « terminé ».
