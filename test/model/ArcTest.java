package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la classe Arc. */
class ArcTest {

    /** Cherche un arc de D1 par son identifiant affiché (R1d compris). */
    static Arc arc(DomaineSkiable d, String id) {
        for (Arc a : d.getArcs()) {
            if (a.getIdentifiant().equals(id)) {
                return a;
            }
        }
        return null;
    }

    @Test
    @DisplayName("TU-03 : redescente R1d sans temps d'attente (H16)")
    void tu03Redescente() {
        Arc r1d = arc(JeuxDeDonnees.d1(), "R1d");
        assertNotNull(r1d);
        double d = r1d.duree(NiveauPiste.BLEUE);
        obtenu("TU-03", String.format("%.2f min", d));
        assertEquals(8.0, d, 0.0);
    }

    @Test
    @DisplayName("TU-04 : fermer R1 ferme aussi R1d")
    void tu04FermerR1() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        d.getLiaison("R1").setEtat(Etat.FERME);
        boolean r1 = arc(d, "R1").estOuvert();
        boolean r1d = arc(d, "R1d").estOuvert();
        obtenu("TU-04", "R1 ouvert = " + r1 + " ; R1d ouvert = " + r1d);
        assertFalse(r1);
        assertFalse(r1d);
    }

    @Test
    @DisplayName("TU-09 : capacité de P1, R1, R1d (H24)")
    void tu09Capacite() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        int p1 = arc(d, "P1").capacite();
        int r1 = arc(d, "R1").capacite();
        int r1d = arc(d, "R1d").capacite();
        obtenu("TU-09", (p1 == Integer.MAX_VALUE ? "infini (Integer.MAX_VALUE)" : String.valueOf(p1)) + " ; " + r1 + " ; " + r1d);
        assertEquals(Integer.MAX_VALUE, p1);
        assertEquals(1800, r1);
        assertEquals(1800, r1d);
    }
}
