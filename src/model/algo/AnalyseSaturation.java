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
}
