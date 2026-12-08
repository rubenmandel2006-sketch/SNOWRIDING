package model.algo;

import exceptions.AucunCheminException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import model.Arc;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.Piste;
import model.Remontee;
import model.Sommet;
import model.TypeService;

public class RechercheItineraire {
    private final DomaineSkiable domaine;
    private final FiltreArcs filtre;

    public RechercheItineraire(DomaineSkiable domaine, FiltreArcs filtre) {
        this.domaine = domaine;
        this.filtre = filtre;
    }

    public Itineraire calculerItineraire(Sommet a, Sommet b, Criteres c) throws AucunCheminException {
        if (a == b) {
            throw new IllegalArgumentException("Le départ et l'arrivée sont identiques (ERR4).");
        }
        Dijkstra d = new Dijkstra(filtre, c);
        d.calculer(a, b);
        if (d.distance(b) < Double.POSITIVE_INFINITY) {
            return construire(d, a, b, c);
        }
        // Aucun chemin trouvé : on vérifie si le problème vient du réseau ou des critères
        Dijkstra sansContraintes = new Dijkstra(filtre, c.sansContraintes());
        sansContraintes.calculer(a, b);
        if (sansContraintes.distance(b) == Double.POSITIVE_INFINITY) {
            throw new AucunCheminException("ERR5",
                    "Aucun chemin ouvert de " + a + " à " + b + ", même sans critère (coupure du domaine).",
                    null, new LinkedHashSet<>(sansContraintes.getSommetsFixes()), null);
        }
        List<String> bloquants = chercherCriteresBloquants(a, b, c);
        Itineraire secours = null;
        for (String k : bloquants) {
            Criteres ck = c.sansContrainte(k);
            Dijkstra dk = new Dijkstra(filtre, ck);
            dk.calculer(a, b);
            secours = construire(dk, a, b, ck);
            ajouterAvertissements(secours, c);
            break; // le premier chemin de secours trouvé
        }
        if (bloquants.isEmpty()) {
            throw new AucunCheminException("ERR6",
                    "Aucun chemin avec vos critères ; aucun critère seul ne bloque : c'est la combinaison des critères "
                            + c.contraintes() + " qui bloque.", bloquants, null, null);
        }
        throw new AucunCheminException("ERR6",
                "Aucun chemin avec vos critères. Critère(s) bloquant(s) : " + String.join(", ", bloquants) + ".",
                bloquants, null, secours);
    }

    private List<String> chercherCriteresBloquants(Sommet a, Sommet b, Criteres c) {
        List<String> bloquants = new ArrayList<>();
        for (String k : c.contraintes()) {
            Dijkstra dk = new Dijkstra(filtre, c.sansContrainte(k));
            dk.calculer(a, b);
            if (dk.distance(b) < Double.POSITIVE_INFINITY) {
                bloquants.add(k);
            }
        }
        return bloquants;
    }

    public Itineraire serviceLePlusProche(Sommet a, TypeService t, Criteres c) throws AucunCheminException {
        Dijkstra d = new Dijkstra(filtre, c);
        Sommet s = d.calculerVersService(a, t);
        if (s == null) {
            throw new AucunCheminException("ERR5", "Aucun service " + t + " ouvert n'est atteignable depuis " + a + ".",
                    null, new LinkedHashSet<>(d.getSommetsFixes()), null);
        }
        return construire(d, a, s, c);
    }

    private Itineraire construire(Dijkstra d, Sommet a, Sommet b, Criteres c) {
        Itineraire it = new Itineraire(a, b, c);
        for (Arc arc : d.chemin(b)) {
            it.ajouter(arc, arc.duree(c.getNiveauUsager()));
        }
        return it;
    }

    private void ajouterAvertissements(Itineraire secours, Criteres c) {
        for (Arc arc : secours.getArcs()) {
            if (!filtre.estUtilisable(arc, c)) {
                if (arc.estPiste()) {
                    Piste p = (Piste) arc.getLiaison();
                    secours.ajouterAvertissement(arc.getIdentifiant() + " (" + p.getNiveau() + ", " + p.getType()
                            + ") ne respecte pas vos critères.");
                } else {
                    Remontee r = (Remontee) arc.getLiaison();
                    secours.ajouterAvertissement(arc.getIdentifiant() + " (" + r.getType() + ") ne respecte pas vos critères.");
                }
            }
        }
    }

    public DomaineSkiable getDomaine() {
        return domaine;
    }
}
