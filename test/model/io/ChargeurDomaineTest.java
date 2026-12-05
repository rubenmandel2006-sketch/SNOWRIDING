package model.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import exceptions.InvalidDomainFormatException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.DomaineSkiable;
import model.Remontee;
import model.Sommet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests de chargement et de validation des fichiers (TC-01 à TC-09). */
class ChargeurDomaineTest {

    private static String bas(DomaineSkiable d) {
        List<String> ids = new ArrayList<>();
        for (Sommet s : d.getBasStation()) ids.add(s.getIdentifiant());
        return "{" + String.join(", ", ids) + "}";
    }

    private static String resume(DomaineSkiable d) {
        return d.nbSommets() + " sommets, " + d.nbLiaisons() + " liaisons, " + d.nbArcs() + " arcs, "
                + d.getServices().size() + " services, bas " + bas(d);
    }

    @Test
    @DisplayName("TC-01 : chargement de D1")
    void tc01D1() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger("donnees/domaine_fictif.txt");
        int debit = ((Remontee) d.getLiaison("R1")).getDebit();
        obtenu("TC-01", resume(d) + ", débit R1 = " + debit);
        assertEquals(9, d.nbSommets());
        assertEquals(16, d.nbLiaisons());
        assertEquals(17, d.nbArcs());
        assertEquals(6, d.getServices().size());
        assertEquals("{S1}", bas(d));
        assertEquals(1800, debit);
        assertTrue(ch.getAvertissements().isEmpty());
    }

    @Test
    @DisplayName("TC-02 : chargement de D2")
    void tc02D2() throws Exception {
        DomaineSkiable d = new ChargeurDomaine().charger("donnees/domaine_limites.txt");
        obtenu("TC-02", resume(d));
        assertEquals(5, d.nbSommets());
        assertEquals(6, d.nbLiaisons());
        assertEquals(6, d.nbArcs());
        assertEquals(3, d.getServices().size());
        assertEquals("{B1, B2}", bas(d));
    }

    @Test
    @DisplayName("TC-03 : chargement de D3 (2 Alpes simplifié)")
    void tc03D3() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger("donnees/domaine_2alpes.txt");
        obtenu("TC-03", resume(d) + ", " + ch.getAvertissements().size() + " avertissement");
        assertEquals(18, d.nbSommets());
        assertEquals(40, d.nbLiaisons());
        assertEquals(43, d.nbArcs());
        assertEquals(9, d.getServices().size());
        assertEquals("{V1, V2}", bas(d));
        assertTrue(ch.getAvertissements().isEmpty());
    }

    @Test
    @DisplayName("TC-04 : section #REMONTEES vide (D0)")
    void tc04D0() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger("donnees/domaine_sans_remontee.txt");
        obtenu("TC-04", d.nbSommets() + " sommets, " + d.nbArcs() + " arcs, avertissement : " + ch.getAvertissements());
        assertEquals(3, d.nbSommets());
        assertEquals(2, d.nbArcs());
        assertEquals(1, ch.getAvertissements().size());
        assertTrue(ch.getAvertissements().get(0).toLowerCase().contains("aucune remontée"));
    }

    @Test
    @DisplayName("TC-05 : fichier absent (ERR1)")
    void tc05Absent() {
        IOException e = assertThrows(IOException.class, () -> new ChargeurDomaine().charger("donnees/absent.txt"));
        obtenu("TC-05", e.getClass().getSimpleName() + " : " + e.getMessage());
    }

    private static String erreur(String fichier) {
        InvalidDomainFormatException e = assertThrows(InvalidDomainFormatException.class,
                () -> new ChargeurDomaine().charger("donnees/" + fichier));
        return e.getMessage();
    }

    @Test
    @DisplayName("TC-06 : erreurs de syntaxe E2a à E2f (ERR2, cas 6)")
    void tc06Syntaxe() {
        String a = erreur("E2a_champ_manquant.txt");
        String b = erreur("E2b_enum_inconnue.txt");
        String c = erreur("E2c_nombre_negatif.txt");
        String d = erreur("E2d_doublon.txt");
        String e = erreur("E2e_sommet_inconnu.txt");
        String f = erreur("E2f_sans_bas.txt");
        obtenu("TC-06", String.join(" / ", a, b, c, d, e, f));
        assertEquals("Ligne 23 : 9 champs trouvés, 10 attendus pour une piste", a);
        assertTrue(b.startsWith("Ligne 23 : niveau ORANGE inconnu"));
        assertTrue(c.startsWith("Ligne 23 : la longueur doit être un nombre positif"));
        assertEquals("Ligne 24 : l'identifiant P1 est déjà utilisé", d);
        assertEquals("Ligne 29 : le sommet S10 n'est pas déclaré", e);
        assertTrue(f.contains("aucun sommet n'est marqué bas de station"));
    }

    @Test
    @DisplayName("TC-07 : anomalies topologiques E3a à E3c (ERR3)")
    void tc07Topologie() throws Exception {
        List<String> res = new ArrayList<>();
        for (String f : new String[]{"E3a_boucle.txt", "E3b_piste_montante.txt", "E3c_remontee_descendante.txt"}) {
            ChargeurDomaine ch = new ChargeurDomaine();
            DomaineSkiable d = ch.charger("donnees/" + f);
            res.add(d.nbLiaisons() + " liaisons, " + ch.getAvertissements());
            assertEquals(16, d.nbLiaisons());
            assertEquals(1, ch.getAvertissements().size());
            assertTrue(ch.getAvertissements().get(0).contains("ignorée"));
        }
        obtenu("TC-07", String.join(" / ", res));
    }

    @Test
    @DisplayName("TC-08 : débit manquant, ancien format (E2g, ERR12)")
    void tc08DebitManquant() {
        String m = erreur("E2g_debit_manquant.txt");
        obtenu("TC-08", m);
        assertEquals("Ligne 36 : débit manquant (10 champs trouvés, 11 attendus pour une remontée)", m);
    }

    @Test
    @DisplayName("TC-09 : débit négatif et non numérique (E2h, E2i, ERR12)")
    void tc09DebitFaux() {
        String h = erreur("E2h_debit_negatif.txt");
        String i = erreur("E2i_debit_texte.txt");
        obtenu("TC-09", h + " / " + i);
        assertEquals("Ligne 36 : le débit doit être un entier strictement positif (-500)", h);
        assertEquals("Ligne 36 : débit « mille » non numérique (entier attendu)", i);
    }
}
