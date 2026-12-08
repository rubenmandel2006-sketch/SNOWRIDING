package model.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Arc;
import model.DomaineSkiable;
import model.Etat;
import model.Liaison;
import model.RapportAccessibilite;
import model.Sommet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de l'analyse d'accessibilité. */
class AnalyseAccessibiliteTest {

    static String ids(Set<Sommet> s) {
        List<String> l = new ArrayList<>();
        for (Sommet x : s) l.add(x.getIdentifiant());
        Collections.sort(l);
        return "{" + String.join(", ", l) + "}";
    }

    static String zones(List<Set<Sommet>> zones) {
        List<String> l = new ArrayList<>();
        for (Set<Sommet> z : zones) l.add(ids(z));
        Collections.sort(l);
        return String.join(" ", l);
    }

    static Set<Liaison> fermer(DomaineSkiable d, String... ids) {
        Set<Liaison> s = new HashSet<>();
        for (String id : ids) s.add(d.getLiaison(id));
        return s;
    }

    @Test
    @DisplayName("TA-06 : P5, simulation de la fermeture de R3 (cas 4)")
    void ta06FermetureR3() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        RapportAccessibilite r = new AnalyseAccessibilite(d).analyser(fermer(d, "R3"));
        obtenu("TA-06", "inatteignables " + ids(r.getInatteignables()) + " ; culs-de-sac " + ids(r.getCulsDeSac())
                + " ; fortement connexe " + r.isFortementConnexe() + " ; zones " + zones(r.getZones())
                + " ; bloquants débutant " + ids(r.getBloquesDebutants()) + " ; R3 " + d.getLiaison("R3").getEtat());
        assertEquals("{S7}", ids(r.getInatteignables()));
        assertTrue(r.getCulsDeSac().isEmpty());
        assertFalse(r.isFortementConnexe());
        assertEquals("{S1, S2, S3, S4, S5, S6, S8, S9} {S7}", zones(r.getZones()));
        assertTrue(r.getBloquesDebutants().isEmpty());
        assertEquals(Etat.OUVERT, d.getLiaison("R3").getEtat());
    }

    @Test
    @DisplayName("TA-07 : P5, cul-de-sac après fermeture de P5 et P6 (ERR10)")
    void ta07CulDeSac() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        RapportAccessibilite r = new AnalyseAccessibilite(d).analyser(fermer(d, "P5", "P6"));
        List<String> amont = new ArrayList<>();
        for (Arc a : r.getArcsAFermer()) amont.add(a.getIdentifiant());
        obtenu("TA-07", "culs-de-sac " + ids(r.getCulsDeSac()) + " ; liaisons à fermer " + amont);
        assertEquals("{S7}", ids(r.getCulsDeSac()));
        assertEquals(List.of("R3"), amont);
    }

    @Test
    @DisplayName("TA-08 : Kosaraju avec deux bas de station (D2)")
    void ta08Kosaraju() {
        DomaineSkiable d = JeuxDeDonnees.d2();
        RapportAccessibilite r = new AnalyseAccessibilite(d).analyser(new HashSet<>());
        obtenu("TA-08", "zones " + zones(r.getZones()) + " ; culs-de-sac " + ids(r.getCulsDeSac())
                + " ; bloquants débutant " + ids(r.getBloquesDebutants()));
        assertEquals("{B1, H1} {B2, H2} {C1}", zones(r.getZones()));
        assertEquals("{C1}", ids(r.getCulsDeSac()));
    }
}
