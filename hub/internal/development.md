# Architecture et développement

## Project Hub

Le site repose sur MkDocs et des sources Markdown versionnées dans `hub/`. Le thème et les styles de la vitrine peuvent évoluer sans modifier la structure des contenus techniques.

- `mkdocs.yml` : prévisualisation locale complète.
- `mkdocs.public.yml` : build public limité à `hub/public/`.
- `scripts/hub.py` : serveur local, validation des frontières et build public.
- `requirements-hub.txt` : dépendance facultative MkDocs.

## Sources de référence

Le cahier des charges, les contrats d'API, les documents de sécurité et les roadmaps à la racine de `docs/` restent normatifs. Le Hub en donne une synthèse destinée à son audience ; il ne doit pas créer une seconde source de vérité.

## Règle éditoriale

La documentation technique reste formelle, précise et professionnelle. La vitrine publique peut adopter un ton adapté à son public. Les états annoncés doivent toujours correspondre à la roadmap et aux preuves du dépôt.
