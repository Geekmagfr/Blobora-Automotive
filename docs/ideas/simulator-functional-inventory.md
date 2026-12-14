# ID-14 — Inventaire fonctionnel du simulateur automobile

Proposition d'Eric du 10/12/2026, conservée à l'étude. Complément des ID-11/12 (dynamique moteur et conseil de rapport) et ID-13 (packs de profils). Aucun changement du sprint ni du contrat Vehicle API à ce stade.

## Inventaire des fonctions (candidats, valeurs synthétiques)

| Domaine | Paramètres et états proposés |
|---|---|
| Moteur | Régime, température liquide de refroidissement, température d'huile, niveau d'huile et alerte niveau bas, pression d'huile et alerte pression basse, charge, moteur arrêté/en marche, anomalie antipollution |
| Transmission | Rapport, point mort, embrayage, marche arrière, conseil de rapport (ID-11/12) |
| Combiné | Vitesse, carburant, kilométrage total et journalier, voyants, alertes |
| Ordinateur de bord (ODB) | Consommation instantanée et moyenne, autonomie restante, vitesse moyenne, distance parcourue |
| EMF | Date, heure, température extérieure, messages textuels dont risque de verglas |
| Audio RD3/RT3 | Volume, source, fréquence radio, piste/chargeur CD, commandes au volant |
| Climatisation | Consigne, ventilation, répartition de l'air, compresseur |
| Stationnement | Distance par obstacle/capteur, bips, activation, disponibilité selon équipement |
| Éclairage et COM2000 | Position, croisement, route, antibrouillards, clignotants, warnings, stop, recul, essuie-glaces, lave-glace, cadence, capteurs pluie/luminosité, klaxon, régulateur |
| Ouvrants | Portes, coffre, capot, condamnation, super-condamnation, lève-vitres |
| Sécurité | Airbags, prétensionneurs, bouclage de ceinture, alarme antivol, états et alertes ABS/ESP |
| Diagnostic | Défauts, codes DTC synthétiques, indisponibilité, latence, pertes de communication, alertes huile et température moteur |

Chaque famille doit pouvoir être activée ou désactivée selon le profil. Ne pas assimiler une commande du conducteur à l'état effectivement obtenu (ex. commodo feux vs feux allumés). Ne pas confondre niveau, pression, température d'huile et température de liquide de refroidissement ; une alerte peut être disponible sans mesure numérique. Les voyants de sécurité sont des états de test, jamais des commandes d'actionneur.

## Hypothèses réseau fournies par Eric (à vérifier)

Peugeot 307 HDi 110 phase 1, jusqu'à mi-2005 : architecture hybride VAN/CAN. La proposition cite VAN Confort 125 kbit/s (ODB, EMF, audio, climatisation, stationnement), VAN Carrosserie 62,5 kbit/s (combiné, COM2000, ouvrants, sécurité), CAN motopropulseur 250 kbit/s (ECU moteur, ABS/ESP), et ligne K pour le diagnostic. Ce classement, ces débits, la topologie, la présence de la ligne K, les équipements et l'accessibilité de chaque signal sont des **hypothèses documentaires non vérifiées sur l'exemplaire** ; le nombre exact de réseaux et le rattachement de chaque calculateur ne sont pas figés. Une donnée peut transiter entre réseaux via BSI ; sa présence à l'affichage ne démontre pas son accessibilité via une passerelle donnée.

Liens communiqués par Eric (pistes, non validées dans cette fiche) :
- [Forum Caradisiac](https://forum-auto.caradisiac.com/topic/72992-307-can-ou-van/)
- [Techniconnexion](https://www.techniconnexion.com/t19908-besoin-d-explication-sur-bus-can-van)
- [Peugeot Forums](https://www.peugeotforums.com/threads/307-2003-aftermarket-unit-vanbus-or-canbus.65810/?tl=fr)

Le profil réel reste celui de la [307 SW 2004 AEE2001](../vehicles/peugeot-307-2004-aee2001.md), motorisation déclarée 1.6 HDi 110 à confirmer ([fiche technique documentaire](../vehicles/peugeot-307-1-6-hdi-fiche-technique.md)) ; ne pas transposer les caractéristiques d'une autre motorisation. Voir [réseaux véhicule](../VEHICLE_NETWORKS.md). OBD-II est un accès diagnostic ; ligne K est un support de communication, pas une preuve d'accès à tous les calculateurs ou alertes. L'alerte niveau d'huile ou de température ne doit pas être attribuée à la ligne K sans preuve. Aucun brochage, débit effectivement mesuré, PID constructeur, identifiant de trame ou décodage n'est validé ici.

## Proposition d'organisation du banc

- Mode manuel : signaux indépendants, injection d'anomalies, états inconnus/périmés et divergences entre sources.
- Mode dynamique : corréler uniquement les valeurs modélisées à partir d'un profil mécanique documenté (ID-11/12) ; conserver la provenance synthétique.
- Panneaux thématiques : combiné à aiguilles et numérique, ODB, carrosserie/3D facultative, confort/audio, stationnement, diagnostic et journal.
- Fournisseurs logiques simulés distincts (VAN, CAN, diagnostic dont ligne K si profil pertinent) ; aucune émission physique. Conserver source logique séparée de l'origine SIMULATED.
- Profil importable (ID-13) : déclarer les équipements, signaux disponibles/non disponibles, mappings et calibrations ; mode dégradé pour packs incomplets.
- Test de cohérence : scénarios rejouables, moteur froid puis chaud, porte ouverte, conduite et changement de rapport, marche arrière/obstacle, anomalie huile, surchauffe, défaut antipollution, perte de source et rétablissement. Seuils et valeurs de démonstration explicitement synthétiques ; pas de seuil universel ni de diagnostic réel.
- Ne pas considérer une donnée inconnue comme zéro ou une alerte inconnue comme éteinte. Les alertes simulées ne remplacent jamais le combiné ou les systèmes d'origine.

## Suite à arbitrer

Étudier la couverture existante du contrat v1, les nouveaux signaux à spécifier/versionner, puis prioriser par lots (instrumentation/alertes, ODB, carrosserie, confort, diagnostic) lors de SIM-02, SIM-04, SIM-09/10 ou de nouvelles tâches explicitement approuvées. Audit documentaire des sources et validation sur banc puis véhicule indispensables avant tout mapping réel. Lecture seule côté Blobora, aucune commande véhicule, aucun effacement DTC ni codage.
