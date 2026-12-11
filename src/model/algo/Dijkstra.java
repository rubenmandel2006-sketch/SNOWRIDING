package model.algo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import model.Arc;
import model.Criteres;
import model.Sommet;
import model.TypeService;

/**
 * Algorithme de Dijkstra sur le graphe filtré pour trouver les plus courts chemins.
 * File de priorité Java : on ajoute un nouveau couple à chaque amélioration et on ignore
 * les anciens couples dépassés quand on trouve une meilleure distance.
 */
public class Dijkstra {
    private final FiltreArcs filtre;
    private final Criteres criteres;
    private Map<Sommet, Double> distance;
    private Map<Sommet, Arc> arcPrecedent;
    private Set<Sommet> fixes;

    /** Couple (sommet, distance) de la file ; à distance égale, l'ordre d'insertion départage. */
    private static class Couple implements Comparable<Couple> {
        private final Sommet sommet;
        private final double dist;
        private final long ordre;

        Couple(Sommet sommet, double dist, long ordre) {
            this.sommet = sommet;
            this.dist = dist;
            this.ordre = ordre;
        }

        @Override
        public int compareTo(Couple autre) {
            if (dist != autre.dist) {
                return Double.compare(dist, autre.dist);
            }
            return Long.compare(ordre, autre.ordre);
        }
    }

    /**
     * Prépare un calcul.
     * @param filtre filtre des arcs (état réel + fermetures simulées)
     * @param criteres critères de l'usager (contraintes, préférences, critère optimisé)
     */
    public Dijkstra(FiltreArcs filtre, Criteres criteres) {
        this.filtre = filtre;
        this.criteres = criteres;
    }

    /**
     * Calcule les plus courts chemins depuis depart, en s'arrêtant quand arrivee est fixée.
     * @param depart sommet de départ
     * @param arrivee sommet d'arrivée, ou null pour un calcul complet
     */
    public void calculer(Sommet depart, Sommet arrivee) {
        executer(depart, arrivee, null);
    }

    /**
     * Dijkstra arrêté au premier sommet fixé qui a le service ouvert.
     * @param depart sommet de départ
     * @param t type de service cherché
     * @return le sommet du service le plus proche, ou null si aucun n'est atteignable
     */
    public Sommet calculerVersService(Sommet depart, TypeService t) {
        return executer(depart, null, t);
    }

    private Sommet executer(Sommet depart, Sommet arrivee, TypeService service) {
        // Initialisation des distances et de la file de priorité
        distance = new HashMap<>();
        arcPrecedent = new HashMap<>();
        fixes = new LinkedHashSet<>();
        PriorityQueue<Couple> file = new PriorityQueue<>();
        long compteur = 0;
        distance.put(depart, 0.0);
        file.add(new Couple(depart, 0.0, compteur++));
        // Boucle principale : on traite le sommet le plus proche
        while (!file.isEmpty()) {
            Couple c = file.poll();
            Sommet u = c.sommet;
            if (fixes.contains(u)) {
                continue; // couple périmé
            }
            fixes.add(u);
            if (u == arrivee) {
                return u; // l'arrivée est fixée : sa distance ne peut plus diminuer
            }
            if (service != null && u.aServiceOuvert(service)) {
                return u; // Premier sommet fixé qui propose le service recherché = le plus proche
            }
            // Mise à jour des voisins accessibles
            for (Arc a : u.getArcsSortants()) {
                if (filtre.estUtilisable(a, criteres)) {
                    Sommet v = a.getExtremite();
                    double nd = c.dist + filtre.poids(a, criteres);
                    if (!fixes.contains(v) && nd < distance(v)) {
                        distance.put(v, nd);
                        arcPrecedent.put(v, a);
                        file.add(new Couple(v, nd, compteur++));
                    }
                }
            }
        }
        return null;
    }

    /**
     * Distance trouvée vers un sommet.
     * @param s le sommet
     * @return la distance, ou +infini si le sommet n'a pas été atteint
     */
    public double distance(Sommet s) {
        Double d = distance.get(s);
        return d == null ? Double.POSITIVE_INFINITY : d;
    }

    /**
     * Chemin vers un sommet, obtenu en remontant les arcs précédents.
     * @param arrivee le sommet
     * @return la liste des arcs depuis le départ (vide si arrivee est le départ ou n'est pas atteint)
     */
    public List<Arc> chemin(Sommet arrivee) {
        List<Arc> res = new ArrayList<>();
        if (!fixes.contains(arrivee)) {
            return res;
        }
        Sommet s = arrivee;
        while (arcPrecedent.containsKey(s)) {
            Arc a = arcPrecedent.get(s);
            res.add(a);
            s = a.getOrigine();
        }
        Collections.reverse(res);
        return res;
    }

    /**
     * Renvoie les sommets fixés, dans l'ordre où ils ont été fixés.
     * @return les sommets fixés, dans l'ordre où ils ont été fixés
     */
    public Set<Sommet> getSommetsFixes() {
        return fixes;
    }
}
