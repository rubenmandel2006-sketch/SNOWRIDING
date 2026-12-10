# SnowRide – Gestion d'un domaine skiable (ING2 Groupe 03)

Projet Théorie des graphes + Java, ECE Paris, 2026-2027.
Équipe : Alexis AMOURI, Garance SERSIRON, Ruben MANDEL-FUCHS. Enseignant : M. BOUBAKRI.

Le domaine est représenté par un multigraphe orienté valué en listes d'adjacence.
Le programme suit l'architecture MVC : `model` (données et algorithmes), `controller`, `view` (console et interface graphique Swing).

## Prérequis

- Java 17 ou plus récent (`java -version`). Aucune autre bibliothèque pour le programme.
- Pour les tests : JUnit 5, déjà fourni dans `lib/junit-platform-console-standalone-1.10.2.jar`.

## Compiler et lancer

Linux / macOS :

```bash
./build.sh compile          # compile src/ dans out/classes
./build.sh console          # console avec D1, D2 et D3 déjà chargés
./build.sh console donnees/domaine_fictif.txt   # console avec un seul domaine
./build.sh gui              # interface graphique (D1 et D3)
./build.sh tests            # 42 tests JUnit + 23 scénarios console, résultats dans tests/resultats/
./build.sh doc              # javadoc HTML dans doc/
./build.sh demo-gui         # démonstration de la GUI et génération de captures
```

Windows : mêmes commandes avec `build.bat` (ex. `build.bat console`).

Sans script : `javac -encoding UTF-8 -d out/classes $(find src -name "*.java")` puis
`java -cp out/classes Main donnees/domaine_fictif.txt` (ou `java -cp out/classes Main --gui`).

**Mot de passe gestionnaire : `snowride`** (constante `Controleur.MOT_DE_PASSE`).

## Ouvrir le projet dans IntelliJ IDEA

1. *File > Open* et choisir le dossier `SnowRide`.
2. Clic droit sur `src` > *Mark Directory as > Sources Root* ; clic droit sur `test` > *Mark Directory as > Test Sources Root*.
3. *File > Project Structure > Libraries > + > Java* : ajouter `lib/junit-platform-console-standalone-1.10.2.jar`.
4. *Project Structure > Project* : SDK 17 ou plus.
5. Créer une configuration *Application* : classe principale `Main`, arguments `donnees/domaine_fictif.txt`
   (ajouter `--gui` pour l'interface graphique), **répertoire de travail = dossier racine du projet**
   (les chemins `donnees/...` sont relatifs).
6. Les tests se lancent avec un clic droit sur le dossier `test` > *Run 'All Tests'*.

## Organisation

```
src/
  Main.java                      lancement (console, ou --gui)
  model/                         DomaineSkiable, Sommet, Arc, Liaison, Piste, Remontee, Service, Secteur,
                                 Criteres, Trajet, Itineraire, Parcours, RapportAccessibilite,
                                 RapportSaturation et les énumérations
  model/algo/                    FiltreArcs, Dijkstra, RechercheItineraire,
                                 RechercheParcours, AnalyseAccessibilite, AnalyseSaturation
  model/io/                      ChargeurDomaine, SauvegardeEtat
  controller/                    Controleur
  view/                          Vue (interface), VueConsole, VueGraphique
  exceptions/                    InvalidDomainFormatException, AucunCheminException
test/                            tests JUnit (une classe de test par classe testée), FausseVue, outils
donnees/                         D0 à D3, fichiers volontairement faux E2a à E3c, positions .pos de la GUI
tests/scenarios/                 un fichier de saisies (.in) et un fichier de résultats attendus (.attendu) par test TF, TM, TL
tests/scenarios/demos/           démonstrations console utilisées pour les captures du rapport
tests/resultats/                 sorties réelles, synthese.md, captures PNG
doc/                             javadoc HTML
rapport/                         rapport final (.docx et .pdf)
```

## Fichiers de domaine

Les fichiers de domaine sont au format texte (avec le débit des remontées en 11e champ). Sections dans l'ordre
`#DOMAINE`, `#SECTEURS`, `#SOMMETS`, `#PISTES`, `#REMONTEES`, `#SERVICES` ; champs séparés par `;` ;
lignes `//` = commentaires. Les arcs de redescente (ex. R1d) ne sont pas écrits : ils sont créés au chargement.

Le fichier facultatif `<domaine>.pos` (`identifiant;x;y`) donne la position des sommets dans la GUI ;
sans lui, les sommets sont placés automatiquement (colonne par secteur, hauteur selon l'altitude).

## Tests

- `./build.sh tests` lance les 40 tests JUnit numérotés (TU, TC, TA, TI) + 2 contrôles, puis rejoue les
  23 scénarios console (TF-01 à TF-08, TM, TL) avec une redirection d'entrée, par exemple :
  `java -cp out/classes Main donnees/domaine_fictif.txt < tests/scenarios/TF-01.in`.
  `outils.VerifScenarios` vérifie que les lignes attendues apparaissent dans la sortie, dans l'ordre.
- Interface graphique (TF-09) : `./build.sh demo-gui`.
- Bilan : `tests/resultats/synthese.md` (64 tests, attendu / obtenu / OK-KO).
- Captures : `tests/lancer_demos.sh` puis `python3 tests/captures.py` génèrent les captures d'écran dans `tests/resultats/captures/`.
