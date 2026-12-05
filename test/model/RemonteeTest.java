package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la classe Remontee. */
class RemonteeTest {

    @Test
    @DisplayName("TU-02 : durée d'une remontée = montée + attente")
    void tu02DureeRemontee() {
        Remontee r1 = (Remontee) JeuxDeDonnees.d1().getLiaison("R1");
        double d = r1.duree(NiveauPiste.BLEUE);
        obtenu("TU-02", String.format("%.2f min", d));
        assertEquals(13.0, d, 0.0);
    }

    @Test
    @DisplayName("TU-10 : setDebit refuse 0 et -500, accepte 2000 (ERR12)")
    void tu10SetDebit() {
        Remontee r1 = (Remontee) JeuxDeDonnees.d1().getLiaison("R1");
        assertThrows(IllegalArgumentException.class, () -> r1.setDebit(0));
        assertThrows(IllegalArgumentException.class, () -> r1.setDebit(-500));
        int garde = r1.getDebit();
        r1.setDebit(2000);
        obtenu("TU-10", "exception pour 0 et -500, débit gardé " + garde + " ; puis " + r1.getDebit());
        assertEquals(1800, garde);
        assertEquals(2000, r1.getDebit());
    }
}
