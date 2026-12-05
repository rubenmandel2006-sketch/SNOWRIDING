package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests unitaires de la classe Criteres. */
class CriteresTest {

    @Test
    @DisplayName("TU-07 : sansContrainte enlève le niveau max sans toucher l'original")
    void tu07SansContrainte() {
        Criteres c = Criteres.parDefaut();
        c.setNiveauMax(NiveauPiste.BLEUE);
        c.getTypesRemonteeExclus().add(TypeRemontee.TELESKI);
        Criteres copie = c.sansContrainte("niveau maximum BLEUE");
        obtenu("TU-07", "copie : niveau max " + copie.getNiveauMax() + ", exclus " + copie.getTypesRemonteeExclus()
                + " ; départ : niveau max " + c.getNiveauMax() + ", exclus " + c.getTypesRemonteeExclus());
        assertEquals(NiveauPiste.NOIRE, copie.getNiveauMax());
        assertTrue(copie.getTypesRemonteeExclus().contains(TypeRemontee.TELESKI));
        assertEquals(NiveauPiste.BLEUE, c.getNiveauMax());
        assertTrue(c.getTypesRemonteeExclus().contains(TypeRemontee.TELESKI));
    }
}
