package model;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests unitaires de l'énumération NiveauPiste. */
class NiveauPisteTest {

    @Test
    @DisplayName("TU-08 : ordre VERTE < BLEUE < ROUGE < NOIRE (compareTo)")
    void tu08Ordre() {
        boolean ordre = NiveauPiste.VERTE.compareTo(NiveauPiste.BLEUE) < 0
                && NiveauPiste.BLEUE.compareTo(NiveauPiste.ROUGE) < 0
                && NiveauPiste.ROUGE.compareTo(NiveauPiste.NOIRE) < 0;
        obtenu("TU-08", ordre ? "VERTE < BLEUE < ROUGE < NOIRE" : "ordre faux");
        assertTrue(ordre);
    }
}
