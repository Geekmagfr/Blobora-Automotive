# Une plateforme automobile, pas un simple launcher

## Le constat

Les autoradios Android du marché sont très hétérogènes : versions Android parfois trompeuses, ressources limitées, firmwares propriétaires et capacités matérielles inégalement documentées. Une application automobile doit tenir compte de cette réalité au lieu de supposer un environnement moderne et homogène.

## L'ambition

Blobora Automotive vise une plateforme de rétrofit numérique libre, modulaire et légère : un noyau minimal, une API sémantique véhicule, des profils, des adaptateurs matériels, des extensions et des thèmes.

La Peugeot 307 SW phase 1 diesel de 2004 constitue le premier terrain de validation. Elle ne définit pas la limite du projet : l'architecture doit pouvoir accueillir d'autres véhicules sans réécrire le cœur.

## Philosophie

- **Léger par conception :** les fonctions essentielles doivent rester accessibles sur du matériel modeste.
- **Modulaire :** les fonctions facultatives ne doivent pas alourdir le noyau.
- **Vérifiable :** distinguer les capacités annoncées des capacités réellement observées.
- **Prudent :** lecture seule par défaut côté véhicule ; toute commande d'écriture exige une conception et des protections spécifiques.
- **Testable :** développer et vérifier sans dépendre en permanence d'un véhicule réel.

## État du projet

Le dépôt contient le cahier des charges, les architectures, les contrats et les roadmaps des composants. La roadmap maître indique une phase de cadrage et de structuration. Aucune réalisation applicative n'est déclarée terminée.

## Pour qui ?

Passionnés d'automobile et de rétrofit, développeurs Android, électroniciens et contributeurs intéressés par une plateforme ouverte et extensible.
