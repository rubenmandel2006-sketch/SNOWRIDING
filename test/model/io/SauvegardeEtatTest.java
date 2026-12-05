package model.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import java.io.File;
import java.io.IOException;
import model.Arc;
import model.DomaineSkiable;
import model.Etat;
import model.Remontee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Test de l'export de l'état (TC-10). */
class SauvegardeEtatTest {

    @Test
    @DisplayName("TC-10 : export puis rechargement (H11, H28)")
    void tc10ExportRechargement() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d1();
        ((Remontee) d.getLiaison("R1")).setDebit(2000);
        d.getLiaison("P7").setEtat(Etat.FERME);
        File f = File.createTempFile("snowride_export", ".txt");
        f.deleteOnExit();
        SauvegardeEtat s = new SauvegardeEtat();
        s.exporter(d, f.getPath());
        // le fichier d'origine ne doit pas être écrasé
        assertThrows(IOException.class, () -> s.exporter(d, "donnees/domaine_fictif.txt"));
        DomaineSkiable r = new ChargeurDomaine().charger(f.getPath());
        boolean r1d = false;
        for (Arc a : r.getArcs()) {
            if (a.getIdentifiant().equals("R1d")) r1d = true;
        }
        int debit = ((Remontee) r.getLiaison("R1")).getDebit();
        obtenu("TC-10", "R1 = " + debit + ", P7 " + r.getLiaison("P7").getEtat() + ", R1d recréé = " + r1d
                + ", " + r.nbLiaisons() + " liaisons, " + r.nbArcs() + " arcs ; écrasement de l'original refusé");
        assertEquals(2000, debit);
        assertEquals(Etat.FERME, r.getLiaison("P7").getEtat());
        assertTrue(r1d);
        assertEquals(16, r.nbLiaisons());
        assertEquals(17, r.nbArcs());
    }
}
