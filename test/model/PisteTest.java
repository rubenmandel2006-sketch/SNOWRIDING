package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la classe Piste. */
class PisteTest {

    @Test
    @DisplayName("TU-01 : durée d'une piste selon le niveau de l'usager (H19)")
    void tu01DureeSelonNiveau() {
        Piste p2 = (Piste) JeuxDeDonnees.d1().getLiaison("P2");
        double noir = p2.duree(NiveauPiste.NOIRE);
        double vert = p2.duree(NiveauPiste.VERTE);
        double bleu = p2.duree(NiveauPiste.BLEUE);
        obtenu("TU-01", String.format("noir %.2f ; vert %.2f ; bleu %.2f", noir, vert, bleu));
        assertEquals(3.2, noir, 0.01);
        assertEquals(5.2, vert, 0.01);
        assertEquals(4.0, bleu, 0.01);
    }
}
