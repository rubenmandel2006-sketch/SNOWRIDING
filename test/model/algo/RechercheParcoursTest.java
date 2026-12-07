package model.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import model.Criteres;
import model.DomaineSkiable;
import model.NiveauPiste;
import model.Parcours;
import model.TypeObjectif;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la recherche de parcours. */
class RechercheParcoursTest {

    @Test
    @DisplayName("TA-05 : P4, parcours de 90 min avec retour en S1 (cas 5)")
    void ta05Parcours() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Criteres c = Criteres.parDefaut();
        c.setNiveauUsager(NiveauPiste.BLEUE);
        c.setNiveauMax(NiveauPiste.BLEUE);
        Parcours p = new RechercheParcours(d, new FiltreArcs())
                .calculerParcours(d.getSommet("S1"), TypeObjectif.DUREE, 90, true, c);
        obtenu("TA-05", String.format("%.0f min, %d arcs (%s), fin en %s", p.getDureeTotale(), p.getArcs().size(),
                p.cheminTexte(), p.getFin()));
        assertEquals("R1, P1, P7, P9, P11, R1, P1, R2, P4, P7, R4, P10, P11", p.cheminTexte());
        assertEquals(84.0, p.getDureeTotale(), 0.01);
        assertTrue(p.getDureeTotale() <= 90);
        assertEquals("S1", p.getFin().getIdentifiant());
    }
}
