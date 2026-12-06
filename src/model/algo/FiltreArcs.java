package model.algo;

import java.util.HashSet;
import java.util.Set;
import model.Arc;
import model.Criteres;
import model.Piste;
import model.Remontee;
import model.Liaison;

public class FiltreArcs {
    private final Set<Liaison> fermeturesSimulees;

    public FiltreArcs() {
        this.fermeturesSimulees = new HashSet<>();
    }

    public FiltreArcs(Set<Liaison> fermeturesSimulees) {
        this.fermeturesSimulees = new HashSet<>(fermeturesSimulees);
    }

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

    public boolean estFermeeEnSimulation(Liaison l) {
        return fermeturesSimulees.contains(l);
    }

    public Set<Liaison> getFermeturesSimulees() {
        return new HashSet<>(fermeturesSimulees);
    }
}
