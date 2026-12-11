package model.algo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Arc;
import model.Criteres;
import model.DomaineSkiable;
import model.Liaison;
import model.Remontee;
import model.Sommet;

/**
 * Calcul de saturation du domaine (flux maximal et goulots d'étranglement) :
 * flot maximal et coupe minimale par Edmonds-Karp, indice de saturation, remontées critiques.
 * Utilise l'algorithme d'Edmonds-Karp pour trouver le débit maximum vers une zone.
 */
public class AnalyseSaturation {
    private final DomaineSkiable domaine;
    private FiltreArcs filtre;
    private Map<Arc, Integer> flux;
    private Set<Sommet> atteints = new HashSet<>();
    private final int infini;
    private final List<String> chainesTrouvees = new ArrayList<>();
    private Map<Remontee, Integer> passages = new LinkedHashMap<>();
    private int totalPassages;
    private int debitTotal;

    /** Un pas d'une chaîne augmentante : un arc pris dans le sens avant ou arrière. */
    private static class Pas {
        private final Arc arc;
        private final boolean avant;

        Pas(Arc arc, boolean avant) {
            this.arc = arc;
            this.avant = avant;
        }
    }

    /**
     * Prépare l'analyse. La capacité « infinie » des pistes vaut la somme des débits
     * de tous les arcs de remontée (redescentes comprises) + 1 : une piste ne limite jamais le flot.
     * @param domaine le domaine actif
     * @param filtre filtre des arcs (état réel + fermetures simulées)
     */
    public AnalyseSaturation(DomaineSkiable domaine, FiltreArcs filtre) {
        this.domaine = domaine;
        this.filtre = filtre;
        int somme = 0;
        for (Arc a : domaine.getArcs()) {
            if (!a.estPiste()) {
                somme += a.capacite();
            }
        }
        this.infini = somme + 1;
    }

    /** Capacité utilisée pour le flot : le débit, ou la grande valeur pour une piste. */
    private int cap(Arc a) {
        return a.estPiste() ? infini : a.capacite();
    }

    private int fluxDe(Arc a) {
        Integer f = flux.get(a);
        return f == null ? 0 : f; // un arc absent de la table a un flux de 0
    }

    /**
     * Flot maximal des sources vers les cibles (Edmonds-Karp). Le flux est créé à chaque calcul :
     * le modèle n'est pas modifié.
     * @param sources bas de station (super-source implicite)
     * @param cibles sommets de la zone étudiée (super-puits implicite)
     * @param f filtre des arcs
     * @return le nombre maximal de skieurs par heure qui peuvent atteindre la zone
     */
    public int fluxMax(List<Sommet> sources, Set<Sommet> cibles, FiltreArcs f) {
        for (Sommet s : sources) {
            if (cibles.contains(s)) {
                throw new IllegalArgumentException("La zone contient un bas de station (" + s + ") : pas de calcul.");
            }
        }
        this.filtre = f;
        flux = new HashMap<>();
        chainesTrouvees.clear();
        int total = 0;
        while (true) {
            List<Pas> chaine = chaineAugmentante(sources, cibles);
            if (chaine == null) {
                break; // plus de chaîne augmentante : le flot est maximal
            }
            // b = plus petite capacité restante sur la chaîne
            int b = Integer.MAX_VALUE;
            for (Pas p : chaine) {
                int reste = p.avant ? cap(p.arc) - fluxDe(p.arc) : fluxDe(p.arc);
                if (reste < b) {
                    b = reste;
                }
            }
            List<String> ids = new ArrayList<>();
            for (Pas p : chaine) {
                flux.put(p.arc, p.avant ? fluxDe(p.arc) + b : fluxDe(p.arc) - b);
                ids.add(p.avant ? p.arc.getIdentifiant() : p.arc.getIdentifiant() + "(arrière)");
            }
            chainesTrouvees.add(String.join(", ", ids) + " : +" + b);
            total += b;
        }
        return total;
    }

    /**
     * BFS dans le graphe résiduel, parti de toutes les sources à la fois.
     * @return la chaîne vers le premier sommet de la zone atteint, ou null (atteints est alors rempli)
     */
    private List<Pas> chaineAugmentante(List<Sommet> sources, Set<Sommet> cibles) {
        Set<Sommet> vus = new LinkedHashSet<>(sources);
        ArrayDeque<Sommet> file = new ArrayDeque<>(sources);
        Map<Sommet, Pas> precedent = new HashMap<>();
        while (!file.isEmpty()) {
            Sommet u = file.poll();
            if (cibles.contains(u)) {
                // on remonte la chaîne jusqu'à une source
                List<Pas> chaine = new ArrayList<>();
                Sommet s = u;
                while (precedent.containsKey(s)) {
                    Pas p = precedent.get(s);
                    chaine.add(0, p);
                    s = p.avant ? p.arc.getOrigine() : p.arc.getExtremite();
                }
                return chaine;
            }
            for (Arc a : u.getArcsSortants()) { // sens avant : il reste de la capacité
                if (filtre.estUtilisable(a, null) && cap(a) - fluxDe(a) > 0 && !vus.contains(a.getExtremite())) {
                    vus.add(a.getExtremite());
                    precedent.put(a.getExtremite(), new Pas(a, true));
                    file.add(a.getExtremite());
                }
            }
            for (Arc a : u.getArcsEntrants()) { // sens arrière : on peut enlever du flux
                if (filtre.estUtilisable(a, null) && fluxDe(a) > 0 && !vus.contains(a.getOrigine())) {
                    vus.add(a.getOrigine());
                    precedent.put(a.getOrigine(), new Pas(a, false));
                    file.add(a.getOrigine());
                }
            }
        }
        atteints = vus; // sert pour la coupe minimale
        return null;
    }

    /**
     * Coupe minimale du dernier calcul : arcs utilisables qui sortent des sommets atteints au dernier BFS.
     * @return les remontées de la coupe (une redescente compte pour sa remontée)
     */
    public List<Remontee> coupeMinimale() {
        List<Remontee> res = new ArrayList<>();
        for (Arc a : domaine.getArcs()) {
            if (filtre.estUtilisable(a, null) && atteints.contains(a.getOrigine())
                    && !atteints.contains(a.getExtremite()) && !a.estPiste()) {
                Remontee r = (Remontee) a.getLiaison();
                if (!res.contains(r)) {
                    res.add(r);
                }
            }
        }
        return res;
    }

    /**
     * Indice de saturation de chaque remontée ouverte : IS(R) = (nR / N) / (dR / D).
     * Les plus courts chemins viennent de Dijkstra avec les critères par défaut ; chaque remontée
     * est comptée une fois par chemin et les redescentes ne sont pas comptées.
     * @param f filtre des arcs
     * @return les IS dans l'ordre du fichier (table vide si N = 0)
     */
    public Map<Remontee, Double> indicesSaturation(FiltreArcs f) {
        this.filtre = f;
        Criteres c = Criteres.parDefaut();
        passages = new LinkedHashMap<>();
        debitTotal = 0;
        for (Remontee r : remonteesOuvertes()) {
            passages.put(r, 0);
            debitTotal += r.getDebit();
        }
        for (Sommet a : domaine.getSommets()) {
            Dijkstra d = new Dijkstra(f, c);
            d.calculer(a, null); // tous les chemins depuis A
            for (Sommet b : d.getSommetsFixes()) {
                if (b == a) {
                    continue;
                }
                Set<Remontee> vues = new HashSet<>();
                for (Arc arc : d.chemin(b)) {
                    if (!arc.estPiste() && !arc.isRedescente()) {
                        vues.add((Remontee) arc.getLiaison()); // une seule fois par chemin
                    }
                }
                for (Remontee r : vues) {
                    passages.put(r, passages.get(r) + 1);
                }
            }
        }
        totalPassages = 0;
        for (int n : passages.values()) {
            totalPassages += n;
        }
        Map<Remontee, Double> indices = new LinkedHashMap<>();
        if (totalPassages == 0) {
            return indices; // domaine sans remontée : pas de division par zéro
        }
        for (Remontee r : passages.keySet()) {
            double partTrajets = (double) passages.get(r) / totalPassages;
            double partDebit = (double) r.getDebit() / debitTotal;
            indices.put(r, partTrajets / partDebit);
        }
        return indices;
    }

    /**
     * Remontées critiques : leur fermeture seule rend des sommets inatteignables (via un parcours en largeur).
     * @return les remontées critiques dans l'ordre du fichier
     */
    public Set<Remontee> remonteesCritiques() {
        AnalyseAccessibilite acc = new AnalyseAccessibilite(domaine);
        int avant = acc.atteignablesDepuisBas(filtre).size();
        Set<Remontee> res = new LinkedHashSet<>();
        for (Remontee r : remonteesOuvertes()) {
            Set<Liaison> fermees = filtre.getFermeturesSimulees();
            fermees.add(r);
            if (acc.atteignablesDepuisBas(new FiltreArcs(fermees)).size() < avant) {
                res.add(r);
            }
        }
        return res;
    }

    /** Remontées ouvertes et non fermées en simulation, dans l'ordre du fichier. */
    private List<Remontee> remonteesOuvertes() {
        List<Remontee> res = new ArrayList<>();
        for (Remontee r : domaine.getRemontees()) {
            if (r.estOuverte() && !filtre.estFermeeEnSimulation(r)) {
                res.add(r);
            }
        }
        return res;
    }

    /**
     * Renvoie la capacité utilisée pour les pistes (9201 pour D1).
     * @return la capacité utilisée pour les pistes (9201 pour D1)
     */
    public int getInfini() { return infini; }
    /**
     * Renvoie les chaînes augmentantes du dernier calcul de flux.
     * @return les chaînes augmentantes du dernier calcul de flux
     */
    public List<String> getChainesTrouvees() { return chainesTrouvees; }
    /**
     * Renvoie les nR du dernier calcul d'IS.
     * @return les nR du dernier calcul d'IS
     */
    public Map<Remontee, Integer> getPassages() { return passages; }
    /**
     * Renvoie N, la somme des nR.
     * @return N, la somme des nR
     */
    public int getTotalPassages() { return totalPassages; }
    /**
     * Renvoie D, la somme des débits des remontées ouvertes.
     * @return D, la somme des débits des remontées ouvertes
     */
    public int getDebitTotal() { return debitTotal; }
    /**
     * Renvoie le filtre courant.
     * @return le filtre courant
     */
    public FiltreArcs getFiltre() { return filtre; }
}
