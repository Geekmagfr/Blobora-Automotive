# CORE-03 — Vehicle Data Hub

Référence Python hors véhicule pour conserver les dernières observations sémantiques par profil, signal et fournisseur, puis résoudre une valeur à l'instant de lecture. Elle consomme le contrat [Vehicle API v1](../../../contracts/vehicle-api/v1/README.md) et n'ouvre aucun transport. Il n'y a ni trame brute, ni commande, ni écriture véhicule.

## Utilisation

`DataHub.ingest(iterable)` valide un lot complet de 0 à 64 observations contre le schéma v1 et le contrôle de chronologie avant toute mise à jour. En cas d'erreur, aucune observation du lot n'est conservée. Pour chaque triplet profil/signal/fournisseur, une observation ne remplace l'état conservé que si son `receivedAt` est aussi récent ou plus récent ; les autres fournisseurs restent indépendants.

`DataHub.resolve(profile, signal, now)` recalcule la fraîcheur au moment de lecture : l'âge part de `observedAt` si présent, sinon `receivedAt`. Une observation reçue dans le futur est `unknown`; à `âge >= ttlMs`, elle est `stale`. Une valeur périmée ou inconnue n'est jamais présentée comme courante. L'horloge de lecture doit être un `datetime` avec fuseau.

Le résultat contient les candidats avec leur provenance, leur état et leur âge, la valeur sélectionnée, ainsi qu'un indicateur `conflict`. Les conflits entre observations courantes sont conservés et exposés : aucune moyenne ni substitution silencieuse. Les observations `invalid`, `unavailable` et `stale` ne sont pas candidates à la sélection.

## Arbitrage

Le constructeur accepte une politique optionnelle `priorities` de forme `profil -> signal -> liste ordonnée de fournisseurs`, par exemple :

```python
priorities = {
    "generic-demo": {
        "vehicle.speed": ["OBD2", "SIMULATOR"],
    },
}
hub = DataHub(priorities)
```

Un fournisseur listé prime les fournisseurs omis. Dans le même rang, la qualité ordonne `measured`, `calculated`, puis `simulated`. Si plusieurs candidats ex æquo à la première place divergent, l'état résolu est `conflict` et `value` reste `None`. Sans politique configurée, l'arbitrage utilise qualité puis fraîcheur ; une égalité contradictoire reste `conflict`. Un conflit entre sources non gagnantes reste signalé même lorsqu'une priorité choisit un gagnant.

Ces priorités sont de la configuration fournie par le profil appelant. Aucune priorité physique Peugeot ni disponibilité de signal n'est présumée par cette référence.

## Limites

Appels synchrones, propriétaire unique, sans stockage durable ni historique au-delà de la dernière observation par source. Les règles ne constituent pas une validation sur véhicule ou matériel. Le Data Hub n'applique pas lui-même les contrôles de permissions définis séparément par CORE-04.

## Validation locale

Depuis la racine du dépôt, après installation des dépendances de test dans un environnement isolé (`python -m pip install -r requirements-contracts.txt`) :

```sh
python -m unittest discover -s tests -p test_datahub.py -v
```
