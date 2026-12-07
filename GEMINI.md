# GEMINI.md — Instructions pour Gemini

Lire [AI_WORKFLOW.md](AI_WORKFLOW.md) et [CURRENT_SPRINT.md](CURRENT_SPRINT.md) avant toute analyse ou modification. Les règles communes du projet y font autorité.

Gemini intervient en priorité comme assistant d'analyse, de recherche documentaire, de contre-expertise et de revue. Le développement principal est confié à Claude Code, sauf demande explicite d'Eric.

- Ne traiter que les tâches autorisées dans le sprint courant.
- Ne pas coder plusieurs tâches à la fois ni élargir le périmètre.
- Ne pas modifier les décisions d'architecture ou les contrats sans proposer d'abord les conséquences et obtenir validation.
- Respecter la séparation Core / Vehicle API / Vehicle Profile / DataProvider / matériel.
- Respecter la stratégie VAN-first sur le premier véhicule, OBD-II complémentaire, CAN/CAN FD pour les profils futurs.
- Garder le prototype Blobora en lecture seule ; ne jamais suggérer une commande bus comme simple test.
- Auditer les licences et la sécurité avant de recommander une réutilisation open source.
- Rapporter précisément les sources, hypothèses, limites et tests réellement exécutés.
- Toute modification passe par une branche et une PR ; pas de commit direct sur `main`, pas de fusion sans accord explicite.
