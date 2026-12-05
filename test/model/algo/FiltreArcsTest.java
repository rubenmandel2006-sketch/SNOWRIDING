package model.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import model.Arc;
import model.Criteres;
import model.DomaineSkiable;
import model.NiveauPiste;
import model.TypePiste;
import model.TypeRemontee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la classe FiltreArcs. */
class FiltreArcsTest {

    static Arc arc(DomaineSkiable d, String id) {
        for (Arc a : d.getArcs()) {
            if (a.getIdentifiant().equals(id)) return a;
        }
        return null;
    }

    @Test
    @DisplayName("TU-05 : estUtilisable pour un skieur bleu avec TELESKI exclu")
    void tu05EstUtilisable() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Criteres c = Criteres.parDefaut();
        c.setNiveauMax(NiveauPiste.BLEUE);
        c.getTypesRemonteeExclus().add(TypeRemontee.TELESKI);
        FiltreArcs f = new FiltreArcs();
        boolean p1 = f.estUtilisable(arc(d, "P1"), c);
        boolean p2 = f.estUtilisable(arc(d, "P2"), c);
        boolean r3 = f.estUtilisable(arc(d, "R3"), c);
        obtenu("TU-05", "P1 " + p1 + " ; P2 " + p2 + " ; R3 " + r3);
        assertTrue(p1);
        assertFalse(p2);
        assertFalse(r3);
    }

    @Test
    @DisplayName("TU-06 : poids de P2 avec les bosses évitées (malus H17)")
    void tu06PoidsMalus() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Criteres c = Criteres.parDefaut();
        c.getTypesPisteEvites().add(TypePiste.BOSSES);
        double p = new FiltreArcs().poids(arc(d, "P2"), c);
        obtenu("TU-06", String.format("%.2f", p));
        assertEquals(6.0, p, 0.01);
    }
}
