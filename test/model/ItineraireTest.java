package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la classe Itineraire (et de Trajet). */
class ItineraireTest {

    @Test
    @DisplayName("TU-11 : totaux d'un itinéraire R1, P1, P7")
    void tu11Totaux() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Criteres c = Criteres.parDefaut();
        Itineraire it = new Itineraire(d.getSommet("S1"), d.getSommet("S8"), c);
        for (String id : new String[]{"R1", "P1", "P7"}) {
            Arc a = ArcTest.arc(d, id);
            it.ajouter(a, a.duree(c.getNiveauUsager()));
        }
        obtenu("TU-11", String.format("%.0f min ; %.0f m ; %d remontée ; %d descentes",
                it.getDureeTotale(), it.getDistanceTotale(), it.getNbRemontees(), it.getNbDescentes()));
        assertEquals(24.0, it.getDureeTotale(), 0.01);
        assertEquals(5300.0, it.getDistanceTotale(), 0.01);
        assertEquals(1, it.getNbRemontees());
        assertEquals(2, it.getNbDescentes());
    }
}
