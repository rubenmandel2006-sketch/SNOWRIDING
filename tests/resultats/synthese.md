# Synthèse des 64 tests du plan (Livrable 4) - résultats obtenus

Résultats produits par `./build.sh tests` (JUnit 5 + scénarios console) et `./build.sh demo-gui` (TF-09, sous Xvfb).
La colonne « Obtenu » reprend la sortie réelle (lignes OBTENU de JUnit, lignes de la console pour les scénarios).

## TU - Tests unitaires (11/11)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TU-01 | Durée d'une piste selon le niveau (H19) | P2 : 3,2 min (noir) ; 5,2 min (vert) ; 4 min (bleu) | noir 3.20 ; vert 5.20 ; bleu 4.00 | OK |  |
| TU-02 | Durée d'une remontée | R1 : 8 + 5 = 13 min | 13.00 min | OK |  |
| TU-03 | Redescente sans attente (H16) | R1d : 8 min | 8.00 min | OK |  |
| TU-04 | Fermer R1 ferme aussi R1d | R1 et R1d ne sont plus ouverts | R1 ouvert = false ; R1d ouvert = false | OK |  |
| TU-05 | FiltreArcs.estUtilisable | P1 vrai ; P2 faux ; R3 faux | P1 true ; P2 false ; R3 false | OK |  |
| TU-06 | FiltreArcs.poids avec malus (H17) | 4 x 1,5 = 6 | 6.00 | OK |  |
| TU-07 | Criteres.sansContrainte | niveau max NOIRE, TELESKI encore exclu, critères de départ inchangés | copie : niveau max NOIRE, exclus [TELESKI] ; départ : niveau max BLEUE, exclus [TELESKI] | OK |  |
| TU-08 | NiveauPiste.compareTo | VERTE < BLEUE < ROUGE < NOIRE | VERTE < BLEUE < ROUGE < NOIRE | OK |  |
| TU-09 | Arc.capacite (H24) | infini (Integer.MAX_VALUE) ; 1800 ; 1800 | infini (Integer.MAX_VALUE) ; 1800 ; 1800 | OK |  |
| TU-10 | setDebit refuse <= 0 (ERR12) | exception pour 0 et -500, débit reste 1800 ; puis 2000 | exception pour 0 et -500, débit gardé 1800 ; puis 2000 | OK |  |
| TU-11 | Totaux d'un itinéraire | 24 min ; 5300 m ; 1 remontée ; 2 descentes | 24 min ; 5300 m ; 1 remontée ; 2 descentes | OK |  |

## TC - Chargement et validation (10/10)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TC-01 | Chargement de D1 | 9 sommets, 16 liaisons, 17 arcs, 6 services, bas {S1}, débit R1 = 1800 | 9 sommets, 16 liaisons, 17 arcs, 6 services, bas {S1}, débit R1 = 1800 | OK |  |
| TC-02 | Chargement de D2 | 5 sommets, 6 liaisons, 6 arcs, 3 services, bas {B1, B2} | 5 sommets, 6 liaisons, 6 arcs, 3 services, bas {B1, B2} | OK |  |
| TC-03 | Chargement de D3 | 18 sommets, 40 liaisons, 43 arcs, 9 services, bas {V1, V2}, aucun avertissement | 18 sommets, 40 liaisons, 43 arcs, 9 services, bas {V1, V2}, 0 avertissement | OK |  |
| TC-04 | #REMONTEES vide (D0) | 3 sommets, 2 arcs, avertissement « aucune remontée » | 3 sommets, 2 arcs, avertissement : [Aucune remontée dans la section #REMONTEES : domaine chargé sans remontée.] | OK |  |
| TC-05 | Fichier absent (ERR1) | « Fichier introuvable », D1 reste actif | NoSuchFileException : donnees/absent.txt | OK | Le message et le maintien de D1 sont vérifiés par le contrôle CTRL-ERR (ControleurTest). |
| TC-06 | Erreurs de syntaxe E2a à E2f (ERR2, cas 6) | message avec le numéro de ligne pour chaque fichier, D1 reste actif | Ligne 23 : 9 champs trouvés, 10 attendus pour une piste / Ligne 23 : niveau ORANGE inconnu (VERTE, BLEUE, ROUGE, NOIRE) / Ligne 23 : la longueur doit être un nombre positif (-1500) / Ligne 24 : l'identifiant P1 est déjà utilisé / Ligne 29 : le sommet S10 n'... | OK | E2f : l'absence de bas de station est vue en fin de fichier (pas de numéro de ligne). D1 reste actif : contrôle CTRL-ERR. |
| TC-07 | Anomalies topologiques E3a à E3c (ERR3) | arc faux enlevé avec un avertissement ; 16 liaisons | 16 liaisons, [Ligne 41 : R6 ignorée, départ et arrivée identiques.] / 16 liaisons, [Ligne 34 : P12 ignorée, elle ne descend pas.] / 16 liaisons, [Ligne 41 : R6 ignorée, elle ne monte pas.] | OK |  |
| TC-08 | Débit manquant (E2g, ERR12) | « Ligne 36 : débit manquant (10 champs trouvés, 11 attendus pour une remontée) » | Ligne 36 : débit manquant (10 champs trouvés, 11 attendus pour une remontée) | OK |  |
| TC-09 | Débit faux (E2h, E2i, ERR12) | « le débit doit être un entier strictement positif (-500) » ; « débit « mille » non numérique » | Ligne 36 : le débit doit être un entier strictement positif (-500) / Ligne 36 : débit « mille » non numérique (entier attendu) | OK |  |
| TC-10 | Export puis rechargement (H11, H28) | R1 = 2000, P7 fermée, R1d recréé | R1 = 2000, P7 FERME, R1d recréé = true, 16 liaisons, 17 arcs ; écrasement de l'original refusé | OK |  |

## TA - Algorithmes (14/14)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TA-01 | P1 : Dijkstra (cas 1) | R1, P1, P7 ; 24 min ; 5300 m ; 1 remontée ; 2 descentes | R1, P1, P7 ; 24.0 min ; 5300 m ; 1 remontée ; 2 descentes | OK |  |
| TA-02 | P1 avec coefficient de niveau | R1, P2, P7 ; 20,2 min | R1, P2, P7 ; 20.2 min | OK |  |
| TA-03 | P2 : service le plus proche (cas 3) | S8 en 9 min, puis S1 en 16 min | S8 en 9 min (P4, P7), puis S1 en 16 min (P4, P7, P9, P11) | OK | Égalité S1 / S9 à 16 min après fermeture de la salle de S8 : départagée par l'ordre d'insertion, S9 sort d'abord mais n'a pas de salle, puis S1. |
| TA-04 | P3 : critère bloquant (cas 2) | « niveau maximum BLEUE » ; secours R1, P2, R2, P3, R3 (40 min) ; avertissements P2 et P3 | ERR6 ; bloquant [niveau maximum BLEUE] ; secours R1, P2, R2, P3, R3 (40 min) ; avertissements 2 | OK |  |
| TA-05 | P4 : parcours (cas 5) | 84 min, 13 arcs, fin en S1 | 84 min, 13 arcs (R1, P1, P7, P9, P11, R1, P1, R2, P4, P7, R4, P10, P11), fin en S1 | OK |  |
| TA-06 | P5 : fermeture de R3 (cas 4) | S7 inatteignable ; aucun cul-de-sac ; zones {S7} et le reste ; R3 toujours ouvert | inatteignables {S7} ; culs-de-sac {} ; fortement connexe false ; zones {S1, S2, S3, S4, S5, S6, S8, S9} {S7} ; bloquants débutant {} ; R3 OUVERT | OK |  |
| TA-07 | P5 : cul-de-sac (ERR10) | S7 cul-de-sac ; liaison à fermer R3 | culs-de-sac {S7} ; liaisons à fermer [R3] | OK |  |
| TA-08 | Kosaraju avec 2 bas de station | zones {B1, H1}, {H2, B2}, {C1} ; C1 cul-de-sac | zones {B1, H1} {B2, H2} {C1} ; culs-de-sac {C1} ; bloquants débutant {H2} | OK | H2 est aussi bloquant pour un débutant, comme prévu au L3. |
| TA-09 | P7 : flux vers S7 | 900, coupe {R3}, une seule chaîne R1, P1, R2, P3, R3 | infini = 9201 ; chaînes [R1, P1, R2, P3, R3 : +900] ; flux 900 ; coupe {R3} | OK |  |
| TA-10 | P7 : autres cibles | S9 : 1200 {R4} ; les autres : 1800 {R1} | S9 : 1200 {R4} ; S2 : 1800 {R1} ; S3 : 1800 {R1} ; S4 : 1800 {R1} ; S5 : 1800 {R1} ; S6 : 1800 {R1} ; S8 : 1800 {R1} ; Altitude : 1800 {R1} | OK | « Les autres » = S2 à S8 sauf S7 (déjà TA-09) et secteur Altitude, comme dans le texte du L4 (VI.B.5). |
| TA-11 | P7 avec super-source, IS sur D2 | H2 : 2700 {T1, T2} ; C1 : 900 {T1} ; IS(T1) = 2,40, IS(T2) = 0,30 | H2 : 2700 {T1, T2} ; C1 : 900 {T1} ; IS(T1) = 2,40, IS(T2) = 0,30 ; nR [4, 1], N = 5 | OK |  |
| TA-12 | Indices de saturation | nR = 15, 20, 8, 8, 19 ; IS = 0,88 ; 1,06 ; 0,94 ; 0,70 ; 1,34 | R1 nR=15 IS=0,88 ; R2 nR=20 IS=1,06 ; R3 nR=8 IS=0,94 ; R4 nR=8 IS=0,70 ; R5 nR=19 IS=1,34 ; N = 70, D = 7400 | OK |  |
| TA-13 | Remontées critiques | R1, R2, R3, R4 (pas R5) | {R1, R2, R3, R4} | OK |  |
| TA-14 | Goulot sur un grand domaine (D3) | 1500, coupe {R11} ; IS(R11) = 3,73 ; R11 critique | Glacier : 1500 {R11} ; IS(R11) = 3,73 ; R11 critique = true | OK | Contrôle D3 complémentaire (Jandri 4300 {R1, R8}, Pied Moutet 1800 {R5}, critiques R2, R5, R11, R13, V1 -> G3 en 51 min) : réussi. |

## TI - Intégration (5/5)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TI-01 | Chaîne complète de l'UC1 | afficherItineraire appelé une fois avec R1, P1, P7 (24 min) | afficherItineraire appelé 1 fois : R1, P1, P7 (24 min) | OK |  |
| TI-02 | Une erreur remonte jusqu'à la vue | afficherErreur « sommet S10 inconnu », menu réaffiché | afficherErreur("Sommet « S10 » inconnu dans le domaine « Domaine fictif SnowRide » (ERR11).") puis menu réaffiché 2 fois, pas de plantage | OK |  |
| TI-03 | Changement de domaine actif | T1, P2, P3 en 16 min ; « S1 » inconnu dans D2 | actif = Domaine des cas limites ; B1 -> B2 : T1, P2, P3 en 16.0 min ; Sommet « S1 » inconnu dans le domaine « Domaine des cas limites » (ERR11). | OK |  |
| TI-04 | Mode gestionnaire | refus, refus, puis R3 fermée | sans connexion : refus (true) ; faux mot de passe : refus (true) ; bon mot de passe : R3 FERME | OK |  |
| TI-05 | Chaîne complète de l'UC7 | flux 900, coupe {R3} ; puis 900 avant et 0 après ; R3 reste ouverte | rapport 1 : flux 900, coupe [R3] ; simulation : avant 900, après 0 ; R3 OUVERT | OK |  |

## TF - Fonctionnels (9/9)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TF-01 | UC1 : itinéraire | R1, P1, P7 ; 24 min ; 5300 m | 1 R1 Télécabine Grand Pic TELECABINE 13,0 13,0 / 2 P1 Les Crêtes piste BLEUE DAMEE 6,0 19,0 / 3 P7 Les Sapins piste BLEUE DAMEE 5,0 24,0 / Total : 24,0 min / 5300 m / 1 remontée(s) / 2 descente(s) | OK |  |
| TF-02 | UC2 : parcours | 84 min, fin en S1 | 13 P11 Forêt piste VERTE DAMEE 5,0 84,0 / Total : 84,0 min / 17900 m / 4 remontée(s) / 9 descente(s) / Objectif : 90 min (DUREE) / obtenu 84,0 min / écart 6,0 / fin en S1 (retour demandé) | OK |  |
| TF-03 | UC3 : fermeture validée | rapport du cas 4 ; R3 fermée ; plus de chemin vers S7 (ERR5) | 1) Sommets inatteignables depuis les bas de station : S7 Haut du Glacier / 2) Culs-de-sac (pas de retour au bas de station) : aucun / 3) Graphe fortement connexe : NON - zones : {S7} {S1, S2, S8, S4, S3, S5, S6, S9} / Fermeture validée : R3. / État temps ré... | OK |  |
| TF-04 | UC4 : consultation | 8 pistes et 2 remontées (R2 : 2000, R3 : 900) | Pistes (8) : / Remontées (2) : / R2 Télésiège Marmottes Altitude TELESIEGE 6,0 3,0 non OUVERT 2000 skieurs/h / R3 Téléski Glacier Altitude TELESKI 7,0 2,0 non OUVERT 900 skieurs/h | OK |  |
| TF-05 | UC5 : chargement et export | D2 actif ; export rechargeable ; E2g refusé | Domaine « Domaine des cas limites » chargé : 5 sommets, 6 liaisons (6 arcs), 3 services. / Domaine actif : Domaine fictif SnowRide (9 sommets / 11 pistes / 5 remontées) / Domaine actif : Domaine des cas limites (5 sommets / 4 pistes / 2 remontées) / État ex... | OK |  |
| TF-06 | UC6 : critères combinés | ERR6 « TELESKI exclu » ; secours R1, P2, R2, P3, R3 en 39,1 min | [!] ERR6 : Aucun chemin avec vos critères. Critère(s) bloquant(s) : TELESKI exclu. / 2 P2 Le Couloir piste NOIRE BOSSES 3,6 16,6 / 5 R3 Téléski Glacier TELESKI 9,0 39,1 / Total : 39,1 min / 6800 m / 3 remontée(s) / 2 descente(s) | OK | « Usager rouge » lu comme niveau de l'usager ROUGE sans niveau maximum : sinon P2 (noire) ne pourrait pas être dans le secours attendu. |
| TF-07 | UC7 : analyse de saturation | 900, coupe {R3}, IS R5 1,34 / R2 1,06, critiques R1 à R4 ; 900 avant, 0 après, R3 ouverte | Flux maximal depuis les bas de station : 900 skieurs/h / Coupe minimale : R3 (Téléski Glacier, 900 skieurs/h) / R2 20 28,6 % 2000 27,0 % 1,06 à surveiller / R5 19 27,1 % 1500 20,3 % 1,34 goulot potentiel / Remontées critiques : R1, R2, R3, R4 / Flux maximal... | OK |  |
| TF-08 | EF11 : modifier le débit | « abc » refusé (ERR11) ; « -5 » refusé (ERR12) ; 2000 accepté | [!] Saisie invalide « abc » : un entier est attendu (ERR11). Débit inchangé : 1500 skieurs/h. / [!] ERR12 : Le débit doit être un entier strictement positif (-5). Débit inchangé : 1500 skieurs/h. / Débit de R5 : 2000 skieurs/h. | OK |  |
| TF-09 | GUI (EF8 à EF10) | itinéraire surligné ; R3 grisée ; mêmes résultats qu'en console | TF-01 depuis la carte : itinéraire surligné (3 arcs), total 24,0 min -> OK ; Clic gestionnaire sur R3 : R3 FERME, S7 rouge -> OK ; S1 -> S7 après fermeture : ERR5 affiché -> OK | OK | Fait automatiquement sous Xvfb (outils.DemoGui), à refaire à la main par l'équipe pour la soutenance. |

## TM - Après modification de l'état (6/6)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TM-01 | Fermer une piste change l'itinéraire | avant R1, P2, P7 (22 min) ; après R1, P2, R2, P3, P8 (34 min) | 2 P2 Le Couloir piste NOIRE BOSSES 4,0 17,0 / Total : 22,0 min / 4700 m / 1 remontée(s) / 2 descente(s) / P7 (Les Sapins) est maintenant FERMÉE. / 3 R2 Télésiège Marmottes TELESIEGE 9,0 26,0 / 5 P8 Liaison Glacier piste VERTE LIAISON_PLATE 3,0 34,0 / Total ... | OK |  |
| TM-02 | Fermer R1 (ERR5, ERR7) | aucun chemin ; alerte borne isolée avec le poste de S1 ; flux vers S3 = 0 | [!] ALERTE BORNE ISOLÉE (ERR7) : aucun arc sortant ouvert depuis S1 Bas de station (1200 m). Poste de secours : Poste de secours du village (ici, S1). / [!] ERR5 : Aucun chemin ouvert de S1 à S8, même sans critère (coupure du domaine). Points accessibles de... | OK |  |
| TM-03 | Changer un temps d'attente | même chemin, 34 min au lieu de 24 | 3 P7 Les Sapins piste BLEUE DAMEE 5,0 24,0 / Total : 24,0 min / 5300 m / 1 remontée(s) / 2 descente(s) / Temps d'attente de R1 : 15,0 min. / Total : 34,0 min / 5300 m / 1 remontée(s) / 2 descente(s) | OK |  |
| TM-04 | Fermer puis rouvrir R3 | 900 -> 0 -> 900 | Flux maximal depuis les bas de station : 900 skieurs/h / Coupe minimale : R3 (Téléski Glacier, 900 skieurs/h) / R3 (Téléski Glacier) est maintenant FERMÉE. / Flux maximal depuis les bas de station : 0 skieurs/h / ! Flux nul : la zone est inatteignable depui... | OK |  |
| TM-05 | Changer le débit de R5 | IS(R5) 1,34 -> 1,07 ; nR inchangés | R5 19 27,1 % 1500 20,3 % 1,34 goulot potentiel / Débit de R5 : 2000 skieurs/h. / R5 19 27,1 % 2000 25,3 % 1,07 à surveiller | OK |  |
| TM-06 | Simulation non validée | R3 ouverte ; S1 -> S7 en 40 min ; flux 900 | Simulation annulée : l'état réel du domaine n'a pas changé. / État temps réel : 11/11 pistes ouvertes / 5/5 remontées / débit ouvert 7400 skieurs/h / 5 R3 Téléski Glacier TELESKI 9,0 40,0 / Total : 40,0 min / 6800 m / 3 remontée(s) / 2 descente(s) / Flux ma... | OK |  |

## TL - Cas limites (9/9)

| Id | Objectif | Attendu | Obtenu | OK/KO | Remarque |
|---|---|---|---|---|---|
| TL-01 | Départ = arrivée (ERR4) | message et proposition de parcours, pas de calcul | [!] Le départ et l'arrivée sont identiques (ERR4). Pour tourner depuis S1, utilisez la recherche de parcours (UC2). / Lancer une recherche de parcours depuis S1 ? (O/N) : N | OK |  |
| TL-02 | Aucun chemin (ERR5) | aucun chemin, même sans critère | [!] ERR5 : Aucun chemin ouvert de B2 à B1, même sans critère (coupure du domaine). Points accessibles depuis le départ : B2, H2. | OK |  |
| TL-03 | Critères trop restrictifs ensemble (ERR6) | « combinaison des critères » | [!] ERR6 : Aucun chemin avec vos critères ; aucun critère seul ne bloque : c'est la combinaison des critères [niveau maximum BLEUE, TELESKI exclu] qui bloque. | OK |  |
| TL-04 | Borne isolée (ERR7) | alerte avec le poste de secours de S1, en premier | [!] ALERTE BORNE ISOLÉE (ERR7) : aucun arc sortant ouvert depuis S1 Bas de station (1200 m). Poste de secours : Poste de secours du village (ici, S1). / [PROFIL : POSTE GESTIONNAIRE - Position : S1 Bas de station (1200 m)] / [PROFIL : BORNE USAGER - Positio... | OK |  |
| TL-05 | Retour impossible (ERR8) | ERR8 | [!] ERR8 : Aucune piste utilisable n'est accessible depuis C1. Le retour en C1 est impossible. / Aucun bas de station n'est atteignable depuis ce point : contactez le poste de secours. | OK | Aucun bas de station n'est atteignable depuis C1 : pas de parcours de repli possible, le message le dit. |
| TL-06 | Objectif trop petit (ERR9) | ERR9 ; plus petite boucle : 12 min | [!] ERR9 : Objectif trop petit (10 min) : la plus petite boucle possible demande 12,0 min. | OK |  |
| TL-07 | Saisies invalides (ERR11) | message et nouvelle saisie à chaque fois, pas d'arrêt | [!] Choix invalide « abc » : entrez le numéro d'une option (ERR11). / [!] Choix 42 hors menu (ERR11). / [!] Mot de passe incorrect : accès gestionnaire refusé (ERR11). / Au revoir. | OK |  |
| TL-08 | Domaine sans remontée | flux 0, aucun indice, message « aucune remontée » | Flux maximal depuis les bas de station : 0 skieurs/h / ! Aucune remontée ouverte dans le domaine : pas d'indice de saturation. / Au revoir. | OK | La borne S1 de D0 est aussi signalée isolée (ERR7) : sans remontée, aucun arc ne part du bas de station. C'est cohérent avec la définition du L3. |
| TL-09 | Zone qui contient un bas de station | « la zone contient un bas de station », pas de calcul | [!] La zone « S1 » contient un bas de station (S1) : le flux depuis les bas de station n'a pas de sens, pas de calcul. / [!] La zone « Village » contient un bas de station (S1) : le flux depuis les bas de station n'a pas de sens, pas de calcul. | OK |  |

**Tests réussis : 64 / 64**

Contrôles supplémentaires (hors plan) : contrôle D3 du L4 VII.A réussi ; contrôle ERR1/ERR2 « le domaine précédent reste actif » réussi.
