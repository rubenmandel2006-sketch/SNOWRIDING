# Écarts par rapport aux livrables 3 et 4 (et raisons)

Ces écarts sont repris dans le rapport final (partie VIII.B).

| N° | Écart | Où | Raison |
|---|---|---|---|
| 1 | Les arcs de redescente sont créés à la fin du chargement par `DomaineSkiable.creerArcsRedescente()` et non dans `ajouterLiaison`. | model | Le L3 (V.B.5) range les arcs « pistes, puis remontées, puis redescentes » ; cet ordre sert à départager les égalités de Dijkstra. |
| 2 | `Vue.afficherMenu(boolean)` devient `afficherMenu(List<String> titre, List<String> options)` ; `afficherDomaine` devient `afficherConsultation(domaine, liaisons, services)` ; `afficherRapport` reçoit aussi le rapport « avant ». | view | Trois menus (principal, usager, gestionnaire) et une consultation filtrée ; la vue affiche les nouvelles anomalies (EF4). |
| 3 | L'attribut `Criteres.arrivee` du diagramme L3 est retiré ; ajout de `copier()` et `sansContraintes()`. | model | L'arrivée est un paramètre de la recherche ; `sansContraintes()` sert à distinguer ERR5 de ERR6 (pseudo-code L3 VI.A.3). |
| 4 | `AucunCheminException` porte un code (ERR5, ERR6, ERR8, ERR9). | exceptions | Le contrôleur affiche un message différent selon le cas. |
| 5 | `RapportSaturation` garde aussi les nR, N, D, un titre et des messages. | model | Afficher le tableau des IS demandé (nR, parts, niveau) et les cas « aucune remontée » / « flux nul ». |
| 6 | `AnalyseSaturation` prend le filtre dans son constructeur et donne `getChainesTrouvees()`, `getPassages()`, `getTotalPassages()`, `getDebitTotal()`. `AnalyseAccessibilite.bfs` et `kosaraju` sont visibles dans le package (et non privés), avec `atteignablesDepuisBas`. | model.algo | Réutiliser le BFS de P5 pour les remontées critiques (L4 V.C) et vérifier les chaînes trouvées (TA-09). |
| 7 | `Trajet` garde la durée de chaque arc et une liste d'avertissements. | model | Feuille de route numérotée avec cumul ; avertissements du chemin de secours (ERR6). |
| 8 | Méthodes ajoutées au contrôleur : `changerEtatService`, `modifierTempsAttente`, `validerFermeture`, `choisirBorne`, `deconnecter`, `consulter`. | controller | Actions du gestionnaire et de l'usager prévues dans les UC mais absentes du diagramme. |
| 9 | ERR7 : l'alerte « borne isolée » est affichée une fois par changement d'état et à l'entrée d'une session, pas à chaque menu. | controller | Éviter de répéter le même message à chaque affichage du menu. |
| 10 | Fichiers faux : dans E2d, le doublon de P1 est ajouté ligne 24 ; E2f (aucun bas de station) est signalé en fin de fichier, sans numéro de ligne. | donnees | Le message attendu au L3 est « Ligne 24 » ; l'absence de bas de station ne se voit qu'à la fin. |
| 11 | `Main` accepte des fichiers à charger au démarrage et l'option `--gui`. | Main | Lancer les scénarios et la GUI sans ressaisir les chemins. |
| 12 | `VueGraphique` a quelques méthodes publiques en plus (`rechercher`, `pointDeArc`, `couleurSommet`...). | view | Démonstration automatique de la GUI (TF-09) sous Xvfb. |

## Interprétations (pas des écarts de code)

- **TF-06** « usager rouge » : niveau de l'usager ROUGE, sans niveau maximum. Seule « TELESKI exclu » est une contrainte ; sinon le secours attendu (avec la noire P2) serait impossible.
- **TA-10** « les autres » : S2 à S8 sauf S7 (déjà testé en TA-09), et le secteur Altitude, comme dans le texte du L4 (VI.B.5).
- **ERR8** : si le départ est lui-même un bas de station, le parcours de repli vise un autre bas de station.
- **D0** : la borne S1 est signalée isolée (ERR7), car aucun arc ne part du bas de station quand il n'y a pas de remontée.
