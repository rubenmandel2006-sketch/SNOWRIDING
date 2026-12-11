package model.algo;

import exceptions.AucunCheminException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Arc;
import model.CritereOptimisation;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.Liaison;
import model.Parcours;
import model.Piste;
import model.Sommet;
import model.TypeObjectif;

/**
 * Construction d'un parcours de glisse (algorithme glouton combiné à Dijkstra).
 * À chaque étape, on va vers la piste pas encore faite dont le départ est le plus proche.
 * Méthode approchée : rapide, mais sans garantie d'obtenir le meilleur parcours.
 */
public class RechercheParcours {
    private final DomaineSkiable domaine;
    private final FiltreArcs filtre;
    private final Map<Liaison, Arc> arcDeLiaison = new HashMap<>();

    /**
     * Prépare les recherches de parcours.
     * @param domaine le domaine actif
     * @param filtre le filtre des arcs
     */
    public RechercheParcours(DomaineSkiable domaine, FiltreArcs filtre) {
        this.domaine = domaine;
        this.filtre = filtre;
        for (Arc a : domaine.getArcs()) {
            if (!a.isRedescente()) {
                arcDeLiaison.put(a.getLiaison(), a);
            }
        }
    }

    /**
     * Calcule un parcours depuis a.
     * @param a sommet de départ
     * @param t type d'objectif (durée, distance, nombre de descentes)
     * @param v valeur de l'objectif à ne pas dépasser
     * @param retour vrai si le parcours doit finir en a
     * @param c critères de l'usager
     * @return le parcours obtenu
     * @throws AucunCheminException si le retour est impossible ou si l'objectif est trop petit
     */
    public Parcours calculerParcours(Sommet a, TypeObjectif t, double v, boolean retour, Criteres c)
            throws AucunCheminException {
        // Règle 4 : distances au poids de l'objectif ; pour un nombre de descentes, au plus court en durée
        Criteres cd = c.copier();
        cd.setCritereOptimisation(t == TypeObjectif.DISTANCE ? CritereOptimisation.DISTANCE : CritereOptimisation.DUREE);
        Parcours parcours = new Parcours(a, t, v, retour, c);
        Sommet pos = a;
        Set<Piste> faites = new HashSet<>();
        int garde = 0;
        while (garde++ < 10000) {
            Dijkstra d = new Dijkstra(filtre, cd);
            d.calculer(pos, null); // distances de pos vers tous les sommets
            List<Piste> candidats = candidats(d, cd, faites);
            if (candidats.isEmpty()) {
                candidats = candidats(d, cd, null); // on accepte de refaire une piste (UC2)
            }
            if (candidats.isEmpty()) {
                break;
            }
            // Règle 1 : départ le plus proche ; égalité -> ordre du fichier (comparaison stricte)
            Piste p = candidats.get(0);
            for (Piste q : candidats) {
                if (d.distance(q.getDepart()) < d.distance(p.getDepart())) {
                    p = q;
                }
            }
            List<Arc> trajet = new ArrayList<>(d.chemin(p.getDepart()));
            trajet.add(arcDeLiaison.get(p));
            // Règle 3 : la valeur testée inclut le retour en A s'il est demandé
            double valeur = parcours.valeurObtenue() + valeur(trajet, t, c);
            List<Arc> cheminRetour = null;
            if (retour) {
                cheminRetour = cheminVers(p.getArrivee(), a, cd);
                if (cheminRetour == null) {
                    break; // il faut pouvoir revenir en A
                }
                valeur += valeur(cheminRetour, t, c);
            }
            if (valeur > v) {
                break;
            }
            // Règle 2 : les pistes du trajet comptent comme faites
            for (Arc arc : trajet) {
                parcours.ajouter(arc, arc.duree(c.getNiveauUsager()));
                if (arc.estPiste()) {
                    faites.add((Piste) arc.getLiaison());
                }
            }
            pos = p.getArrivee();
        }
        if (retour && pos != a) {
            for (Arc arc : cheminVers(pos, a, cd)) {
                parcours.ajouter(arc, arc.duree(c.getNiveauUsager()));
            }
        }
        if (parcours.getArcs().isEmpty()) {
            leverErreurParcoursVide(a, t, v, retour, c, cd);
        }
        return parcours;
    }

    /** Pistes utilisables dont le départ est atteignable (et pas encore faites si faites != null). */
    private List<Piste> candidats(Dijkstra d, Criteres c, Set<Piste> faites) {
        List<Piste> res = new ArrayList<>();
        for (Piste p : domaine.getPistes()) {
            Arc arc = arcDeLiaison.get(p);
            if (arc == null || !filtre.estUtilisable(arc, c)) {
                continue;
            }
            if (d.distance(p.getDepart()) == Double.POSITIVE_INFINITY) {
                continue;
            }
            if (faites != null && faites.contains(p)) {
                continue;
            }
            res.add(p);
        }
        return res;
    }

    /** Plus court chemin de x à y, ou null s'il n'existe pas (liste vide si x = y). */
    private List<Arc> cheminVers(Sommet x, Sommet y, Criteres c) {
        if (x == y) {
            return new ArrayList<>();
        }
        Dijkstra d = new Dijkstra(filtre, c);
        d.calculer(x, y);
        if (d.distance(y) == Double.POSITIVE_INFINITY) {
            return null;
        }
        return d.chemin(y);
    }

    /** Valeur d'une suite d'arcs pour le type d'objectif (durée réelle, mètres ou nombre de pistes). */
    private double valeur(List<Arc> arcs, TypeObjectif t, Criteres c) {
        double total = 0;
        for (Arc arc : arcs) {
            if (t == TypeObjectif.DISTANCE) {
                total += arc.longueur();
            } else if (t == TypeObjectif.NB_DESCENTES) {
                total += arc.estPiste() ? 1 : 0;
            } else {
                total += arc.duree(c.getNiveauUsager());
            }
        }
        return total;
    }

    /**
     * Si aucun parcours n'est trouvé, distingue un objectif trop court d'un retour impossible.
     * Si l'objectif est trop petit, on indique la valeur minimale nécessaire.
     */
    private void leverErreurParcoursVide(Sommet a, TypeObjectif t, double v, boolean retour, Criteres c, Criteres cd)
            throws AucunCheminException {
        Dijkstra d = new Dijkstra(filtre, cd);
        d.calculer(a, null);
        List<Piste> cand = candidats(d, cd, null);
        if (cand.isEmpty()) {
            throw new AucunCheminException(retour ? "ERR8" : "ERR5",
                    "Aucune piste utilisable n'est accessible depuis " + a + "."
                            + (retour ? " Le retour en " + a + " est impossible." : ""),
                    null, new LinkedHashSet<>(d.getSommetsFixes()), retour ? versBasStation(a, c) : null);
        }
        double min = Double.POSITIVE_INFINITY;
        for (Piste p : cand) {
            List<Arc> trajet = new ArrayList<>(d.chemin(p.getDepart()));
            trajet.add(arcDeLiaison.get(p));
            double val = valeur(trajet, t, c);
            if (retour) {
                List<Arc> r = cheminVers(p.getArrivee(), a, cd);
                if (r == null) {
                    continue;
                }
                val += valeur(r, t, c);
            }
            if (val < min) {
                min = val;
            }
        }
        if (min == Double.POSITIVE_INFINITY) {
            throw new AucunCheminException("ERR8",
                    "Retour en " + a + " impossible avec les pistes ouvertes et vos critères.",
                    null, null, versBasStation(a, c));
        }
        String unite = " min";
        if (t == TypeObjectif.DISTANCE) {
            unite = " m";
        } else if (t == TypeObjectif.NB_DESCENTES) {
            unite = " descente(s)";
        }
        throw new AucunCheminException("ERR9", String.format(Locale.FRANCE,
                "Objectif trop petit (%.0f%s) : la plus petite boucle possible demande %.1f%s.", v, unite, min, unite),
                null, null, null);
    }

    /** Chemin de repli vers le bas de station le plus proche, autre que a, ou null. */
    private Itineraire versBasStation(Sommet a, Criteres c) {
        Dijkstra d = new Dijkstra(filtre, c);
        d.calculer(a, null);
        Sommet meilleur = null;
        for (Sommet s : d.getSommetsFixes()) { // fixés par distance croissante
            if (s != a && s.isBasStation()) {
                meilleur = s;
                break;
            }
        }
        if (meilleur == null) {
            return null;
        }
        Itineraire it = new Itineraire(a, meilleur, c);
        for (Arc arc : d.chemin(meilleur)) {
            it.ajouter(arc, arc.duree(c.getNiveauUsager()));
        }
        return it;
    }
}
