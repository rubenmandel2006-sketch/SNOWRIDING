package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static outils.JeuxDeDonnees.obtenu;

import java.util.List;
import model.Criteres;
import model.Etat;
import model.NiveauPiste;
import model.RapportSaturation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests d'intégration vue - contrôleur - modèle (TI-01 à TI-05) avec la FausseVue. */
class ControleurTest {

    static Criteres skieur(NiveauPiste n) {
        Criteres c = Criteres.parDefaut();
        c.setNiveauUsager(n);
        c.setNiveauMax(n);
        return c;
    }

    @Test
    @DisplayName("TI-01 : chaîne complète de l'UC1 depuis les menus")
    void ti01Uc1() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        v.criteres.add(skieur(NiveauPiste.BLEUE));
        // session usager, critères (skieur bleu), itinéraire S1 -> S8, retour, quitter
        v.saisir("3", "5", "2", "S1", "S8", "0", "0");
        c.demarrer();
        obtenu("TI-01", "afficherItineraire appelé " + v.nbAppels("afficherItineraire") + " fois : "
                + v.itineraires.get(0).cheminTexte() + String.format(" (%.0f min)", v.itineraires.get(0).getDureeTotale()));
        assertEquals(1, v.nbAppels("afficherItineraire"));
        assertEquals("R1, P1, P7", v.itineraires.get(0).cheminTexte());
        assertEquals(24.0, v.itineraires.get(0).getDureeTotale(), 0.01);
    }

    @Test
    @DisplayName("TI-02 : une erreur remonte jusqu'à la vue (arrivée S10)")
    void ti02Erreur() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        v.saisir("3", "2", "S1", "S10", "0", "0");
        c.demarrer();
        int menusApres = 0;
        boolean vu = false;
        for (String a : v.appels) {
            if (a.equals("afficherErreur")) vu = true;
            else if (vu && a.equals("afficherMenu")) menusApres++;
        }
        String err = v.erreurs.get(0);
        obtenu("TI-02", "afficherErreur(\"" + err + "\") puis menu réaffiché " + menusApres + " fois, pas de plantage");
        assertTrue(err.contains("S10") && err.contains("inconnu"));
        assertTrue(menusApres >= 1);
    }

    @Test
    @DisplayName("TI-03 : changement de domaine actif (D1 puis D2)")
    void ti03ChangerDomaine() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        c.chargerDomaine("donnees/domaine_limites.txt");
        c.changerDomaine("Domaine des cas limites");
        c.rechercherItineraire("B1", "B2", skieur(NiveauPiste.ROUGE));
        int nbErreurs = v.erreurs.size();
        c.rechercherItineraire("S1", "S8", skieur(NiveauPiste.ROUGE));
        String err = v.erreurs.get(nbErreurs);
        obtenu("TI-03", "actif = " + c.getDomaineActif().getNom() + " ; B1 -> B2 : " + v.itineraires.get(0).cheminTexte()
                + String.format(" en %.1f min", v.itineraires.get(0).getDureeTotale()) + " ; " + err);
        assertEquals("Domaine des cas limites", c.getDomaineActif().getNom());
        assertEquals("T1, P2, P3", v.itineraires.get(0).cheminTexte());
        assertEquals(16.0, v.itineraires.get(0).getDureeTotale(), 0.01);
        assertTrue(err.contains("S1") && err.contains("inconnu"));
    }

    @Test
    @DisplayName("TI-04 : actions du gestionnaire protégées par mot de passe")
    void ti04ModeGestionnaire() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        boolean sansConnexion = c.changerEtat("R3", Etat.FERME);
        boolean fauxMdp = c.connecterGestionnaire("motdepasse");
        boolean apresFaux = c.changerEtat("R3", Etat.FERME);
        boolean bonMdp = c.connecterGestionnaire(Controleur.MOT_DE_PASSE);
        boolean apresBon = c.changerEtat("R3", Etat.FERME);
        Etat r3 = c.getDomaineActif().getLiaison("R3").getEtat();
        obtenu("TI-04", "sans connexion : refus (" + !sansConnexion + ") ; faux mot de passe : refus (" + (!fauxMdp && !apresFaux)
                + ") ; bon mot de passe : R3 " + r3);
        assertFalse(sansConnexion);
        assertFalse(fauxMdp);
        assertFalse(apresFaux);
        assertTrue(bonMdp);
        assertTrue(apresBon);
        assertEquals(Etat.FERME, r3);
    }

    @Test
    @DisplayName("TI-05 : chaîne complète de l'UC7 (analyse de saturation de S7)")
    void ti05Uc7() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        c.connecterGestionnaire(Controleur.MOT_DE_PASSE);
        c.analyserSaturation("S7");
        c.analyserSaturation("S7", List.of("R3"));
        List<RapportSaturation> r = v.rapportsSaturation;
        obtenu("TI-05", "rapport 1 : flux " + r.get(0).getFluxMax() + ", coupe " + r.get(0).getCoupeMinimale()
                + " ; simulation : avant " + r.get(1).getFluxMax() + ", après " + r.get(2).getFluxMax()
                + " ; R3 " + c.getDomaineActif().getLiaison("R3").getEtat());
        assertEquals(3, r.size());
        assertEquals(900, r.get(0).getFluxMax());
        assertEquals("[R3]", r.get(0).getCoupeMinimale().toString());
        assertEquals(900, r.get(1).getFluxMax());
        assertEquals(0, r.get(2).getFluxMax());
        assertEquals(Etat.OUVERT, c.getDomaineActif().getLiaison("R3").getEtat());
    }

    @Test
    @DisplayName("Contrôle ERR1/ERR2 : le domaine précédent reste actif (TC-05, TC-06, TC-08)")
    void domainePrecedentGarde() {
        FausseVue v = new FausseVue();
        Controleur c = new Controleur(v);
        c.chargerDomaine("donnees/domaine_fictif.txt");
        boolean a = c.chargerDomaine("donnees/absent.txt");
        boolean e = c.chargerDomaine("donnees/E2e_sommet_inconnu.txt");
        boolean g = c.chargerDomaine("donnees/E2g_debit_manquant.txt");
        obtenu("CTRL-ERR", String.join(" / ", v.erreurs) + " ; actif = " + c.getDomaineActif().getNom());
        assertFalse(a || e || g);
        assertEquals("Domaine fictif SnowRide", c.getDomaineActif().getNom());
        assertEquals(1, c.getDomaines().size());
    }
}
