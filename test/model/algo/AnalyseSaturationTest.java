package model.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.DomaineSkiable;
import model.Itineraire;
import model.Remontee;
import model.Sommet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de l'analyse de saturation. */
class AnalyseSaturationTest {

    static Set<Sommet> zone(DomaineSkiable d, String... ids) {
        Set<Sommet> s = new LinkedHashSet<>();
        for (String id : ids) {
            if (d.getSommet(id) != null) s.add(d.getSommet(id));
            else s.addAll(d.getSecteur(id).getSommets());
        }
        return s;
    }

    static String ids(java.util.Collection<Remontee> rs) {
        List<String> l = new ArrayList<>();
        for (Remontee r : rs) l.add(r.getIdentifiant());
        return "{" + String.join(", ", l) + "}";
    }

    static String fluxEtCoupe(DomaineSkiable d, String... cible) {
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        int f = a.fluxMax(d.getBasStation(), zone(d, cible), new FiltreArcs());
        return f + " " + ids(a.coupeMinimale());
    }

    @Test
    @DisplayName("TA-09 : P7, flux maximal de S1 vers S7 (D1)")
    void ta09FluxS7() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        int f = a.fluxMax(d.getBasStation(), zone(d, "S7"), new FiltreArcs());
        List<Remontee> coupe = a.coupeMinimale();
        obtenu("TA-09", "infini = " + a.getInfini() + " ; chaînes " + a.getChainesTrouvees() + " ; flux " + f + " ; coupe " + ids(coupe));
        assertEquals(9201, a.getInfini());
        assertEquals(1, a.getChainesTrouvees().size());
        assertTrue(a.getChainesTrouvees().get(0).startsWith("R1, P1, R2, P3, R3"));
        assertEquals(900, f);
        assertEquals("{R3}", ids(coupe));
    }

    @Test
    @DisplayName("TA-10 : P7, autres cibles de D1 (S9 et S2 à S8 sauf S7, secteur Altitude)")
    void ta10AutresCibles() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        List<String> res = new ArrayList<>();
        String s9 = fluxEtCoupe(d, "S9");
        res.add("S9 : " + s9);
        assertEquals("1200 {R4}", s9);
        for (String s : new String[]{"S2", "S3", "S4", "S5", "S6", "S8", "Altitude"}) {
            String r = fluxEtCoupe(d, s);
            res.add(s + " : " + r);
            assertEquals("1800 {R1}", r, s);
        }
        obtenu("TA-10", String.join(" ; ", res));
    }

    @Test
    @DisplayName("TA-11 : P7 avec super-source et IS sur D2")
    void ta11D2() {
        DomaineSkiable d = JeuxDeDonnees.d2();
        String h2 = fluxEtCoupe(d, "H2");
        String c1 = fluxEtCoupe(d, "C1");
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        Map<Remontee, Double> is = a.indicesSaturation(new FiltreArcs());
        double t1 = is.get((Remontee) d.getLiaison("T1"));
        double t2 = is.get((Remontee) d.getLiaison("T2"));
        obtenu("TA-11", "H2 : " + h2 + " ; C1 : " + c1 + String.format(Locale.FRANCE, " ; IS(T1) = %.2f, IS(T2) = %.2f", t1, t2)
                + " ; nR " + a.getPassages().values() + ", N = " + a.getTotalPassages());
        assertEquals("2700 {T1, T2}", h2);
        assertEquals("900 {T1}", c1);
        assertEquals(2.40, t1, 0.01);
        assertEquals(0.30, t2, 0.01);
    }

    @Test
    @DisplayName("TA-12 : indices de saturation sur D1 (H26)")
    void ta12Indices() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        Map<Remontee, Double> is = a.indicesSaturation(new FiltreArcs());
        StringBuilder sb = new StringBuilder();
        for (Remontee r : is.keySet()) {
            sb.append(String.format(Locale.FRANCE, "%s nR=%d IS=%.2f ; ", r.getIdentifiant(), a.getPassages().get(r), is.get(r)));
        }
        obtenu("TA-12", sb + "N = " + a.getTotalPassages() + ", D = " + a.getDebitTotal());
        int[] nR = {15, 20, 8, 8, 19};
        double[] attendu = {0.88, 1.06, 0.94, 0.70, 1.34};
        int i = 0;
        for (Remontee r : is.keySet()) {
            assertEquals(nR[i], a.getPassages().get(r), r.getIdentifiant());
            assertEquals(attendu[i], is.get(r), 0.01, r.getIdentifiant());
            i++;
        }
        assertEquals(70, a.getTotalPassages());
        assertEquals(7400, a.getDebitTotal());
    }

    @Test
    @DisplayName("TA-13 : remontées critiques de D1")
    void ta13Critiques() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Set<Remontee> c = new AnalyseSaturation(d, new FiltreArcs()).remonteesCritiques();
        obtenu("TA-13", ids(c));
        assertEquals("{R1, R2, R3, R4}", ids(c));
    }

    @Test
    @DisplayName("TA-14 : goulot sur un grand domaine, secteur Glacier de D3")
    void ta14Glacier() {
        DomaineSkiable d = JeuxDeDonnees.d3();
        String g = fluxEtCoupe(d, "Glacier");
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        double r11 = a.indicesSaturation(new FiltreArcs()).get((Remontee) d.getLiaison("R11"));
        boolean critique = a.remonteesCritiques().contains((Remontee) d.getLiaison("R11"));
        obtenu("TA-14", "Glacier : " + g + String.format(Locale.FRANCE, " ; IS(R11) = %.2f", r11) + " ; R11 critique = " + critique);
        assertEquals("1500 {R11}", g);
        assertEquals(3.73, r11, 0.01);
        assertTrue(critique);
    }

    @Test
    @DisplayName("Contrôle D3 : autres résultats attendus du L4 (VII.A)")
    void controleD3() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d3();
        String jandri = fluxEtCoupe(d, "Jandri");
        String moutet = fluxEtCoupe(d, "Pied Moutet");
        AnalyseSaturation a = new AnalyseSaturation(d, new FiltreArcs());
        Map<Remontee, Double> is = a.indicesSaturation(new FiltreArcs());
        List<String> goulotsIS = new ArrayList<>();
        for (Remontee r : is.keySet()) {
            if (is.get(r) >= 1.2) goulotsIS.add(String.format(Locale.FRANCE, "%s %.2f", r.getIdentifiant(), is.get(r)));
        }
        String critiques = ids(a.remonteesCritiques());
        model.RapportAccessibilite acc = new AnalyseAccessibilite(d).analyser(new HashSet<>());
        Itineraire it = new RechercheItineraire(d, new FiltreArcs())
                .calculerItineraire(d.getSommet("V1"), d.getSommet("G3"), model.Criteres.parDefaut());
        obtenu("D3", "Jandri : " + jandri + " ; Pied Moutet : " + moutet + " ; IS >= 1,2 : " + goulotsIS
                + " ; critiques " + critiques + " ; fortement connexe " + acc.isFortementConnexe()
                + " ; bloquants débutant " + acc.getBloquesDebutants()
                + String.format(Locale.FRANCE, " ; V1 -> G3 : %s en %.0f min", it.cheminTexte(), it.getDureeTotale()));
        assertEquals("4300 {R1, R8}", jandri);
        assertEquals("1800 {R5}", moutet);
        assertEquals("{R2, R5, R11, R13}", critiques);
        assertTrue(acc.isFortementConnexe());
        assertEquals("R1, R11, P19, R13", it.cheminTexte());
        assertEquals(51.0, it.getDureeTotale(), 0.01);
    }
}
