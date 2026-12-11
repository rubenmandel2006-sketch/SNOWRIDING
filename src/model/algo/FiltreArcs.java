package model.algo;

import java.util.HashSet;
import java.util.Set;
import model.Arc;
import model.Criteres;
import model.Piste;
import model.Remontee;
import model.Liaison;

/**
 * Filtre les arcs utilisables sans copier le graphe : les algorithmes vérifient simplement
 * si un arc est utilisable et combien il pèse. Peut contenir des fermetures simulées.
 */
public class FiltreArcs {
    private final Set<Liaison> fermeturesSimulees;

    /** Crée un filtre sans fermeture simulée. */
    public FiltreArcs() {
        this.fermeturesSimulees = new HashSet<>();
    }

    /**
     * Crée un filtre avec des fermetures simulées : l'état réel des liaisons ne change pas.
     * @param fermeturesSimulees liaisons à considérer comme fermées
     */
    public FiltreArcs(Set<Liaison> fermeturesSimulees) {
        this.fermeturesSimulees = new HashSet<>(fermeturesSimulees);
    }

    /**
     * Indique si un arc fait partie du graphe filtré.
     * @param a l'arc
     * @param c les critères (null = seulement l'état ouvert / fermé)
     * @return vrai si l'arc est utilisable
     */
    public boolean estUtilisable(Arc a, Criteres c) {
        if (!a.estOuvert() || fermeturesSimulees.contains(a.getLiaison())) {
            return false;
        }
        if (c == null) {
            return true;
        }
        if (a.estPiste()) {
            Piste p = (Piste) a.getLiaison();
            return p.getNiveau().compareTo(c.getNiveauMax()) <= 0 && !c.getTypesPisteExclus().contains(p.getType());
        }
        Remontee r = (Remontee) a.getLiaison();
        return !c.getTypesRemonteeExclus().contains(r.getType());
    }

    /**
     * Poids d'un arc selon le critère optimisé, avec le malus des préférences.
     * @param a l'arc
     * @param c les critères
     * @return le poids, toujours positif ou nul
     */
    public double poids(Arc a, Criteres c) {
        double p;
        switch (c.getCritereOptimisation()) {
            case DISTANCE:
                p = a.longueur();
                break;
            case NB_REMONTEES:
                p = a.compteCommeRemontee() ? 1 : 0;
                break;
            default:
                p = a.duree(c.getNiveauUsager()); // H10, H16, H19
        }
        boolean moinsApprecie;
        if (a.estPiste()) {
            Piste piste = (Piste) a.getLiaison();
            moinsApprecie = c.getTypesPisteEvites().contains(piste.getType())
                    || (c.getNiveauPrefere() != null && piste.getNiveau() != c.getNiveauPrefere());
        } else {
            moinsApprecie = c.getTypesRemonteeEvites().contains(((Remontee) a.getLiaison()).getType());
        }
        if (moinsApprecie) {
            p = p * c.getMalus(); // malus appliqué au plus une fois
        }
        return p;
    }

    /**
     * Indique si une liaison est fermée en simulation.
     * @param l la liaison
     * @return vrai si elle fait partie des fermetures simulées
     */
    public boolean estFermeeEnSimulation(Liaison l) {
        return fermeturesSimulees.contains(l);
    }

    /**
     * Renvoie une copie des fermetures simulées.
     * @return une copie des fermetures simulées
     */
    public Set<Liaison> getFermeturesSimulees() {
        return new HashSet<>(fermeturesSimulees);
    }
}
