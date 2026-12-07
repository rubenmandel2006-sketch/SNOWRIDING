package model.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static outils.JeuxDeDonnees.obtenu;

import exceptions.AucunCheminException;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.NiveauPiste;
import model.TypeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outils.JeuxDeDonnees;

/** Tests unitaires de la recherche d'itinéraire et de Dijkstra. */
class RechercheItineraireTest {

    static Criteres skieur(NiveauPiste niveau) {
        Criteres c = Criteres.parDefaut();
        c.setNiveauUsager(niveau);
        c.setNiveauMax(niveau);
        return c;
    }

    @Test
    @DisplayName("TA-01 : P1, itinéraire S1 -> S8 pour un skieur bleu (cas 1)")
    void ta01Dijkstra() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Itineraire it = new RechercheItineraire(d, new FiltreArcs())
                .calculerItineraire(d.getSommet("S1"), d.getSommet("S8"), skieur(NiveauPiste.BLEUE));
        obtenu("TA-01", String.format("%s ; %.1f min ; %.0f m ; %d remontée ; %d descentes", it.cheminTexte(),
                it.getDureeTotale(), it.getDistanceTotale(), it.getNbRemontees(), it.getNbDescentes()));
        assertEquals("R1, P1, P7", it.cheminTexte());
        assertEquals(24.0, it.getDureeTotale(), 0.01);
        assertEquals(5300.0, it.getDistanceTotale(), 0.01);
        assertEquals(1, it.getNbRemontees());
        assertEquals(2, it.getNbDescentes());
    }

    @Test
    @DisplayName("TA-02 : P1 avec coefficient de niveau, skieur noir")
    void ta02SkieurNoir() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d1();
        Itineraire it = new RechercheItineraire(d, new FiltreArcs())
                .calculerItineraire(d.getSommet("S1"), d.getSommet("S8"), skieur(NiveauPiste.NOIRE));
        obtenu("TA-02", String.format("%s ; %.1f min", it.cheminTexte(), it.getDureeTotale()));
        assertEquals("R1, P2, P7", it.cheminTexte());
        assertEquals(20.2, it.getDureeTotale(), 0.01);
    }

    @Test
    @DisplayName("TA-03 : P2, salle hors-sac la plus proche de S5 (cas 3)")
    void ta03Service() throws Exception {
        DomaineSkiable d = JeuxDeDonnees.d1();
        RechercheItineraire r = new RechercheItineraire(d, new FiltreArcs());
        Itineraire it1 = r.serviceLePlusProche(d.getSommet("S5"), TypeService.SALLE_HORS_SAC, skieur(NiveauPiste.BLEUE));
        // on ferme la salle de S8 et on recommence
        d.getSommet("S8").getServices().get(1).setEtat(model.Etat.FERME);
        Itineraire it2 = r.serviceLePlusProche(d.getSommet("S5"), TypeService.SALLE_HORS_SAC, skieur(NiveauPiste.BLEUE));
        obtenu("TA-03", String.format("%s en %.0f min (%s), puis %s en %.0f min (%s)", it1.getArrivee(),
                it1.getDureeTotale(), it1.cheminTexte(), it2.getArrivee(), it2.getDureeTotale(), it2.cheminTexte()));
        assertEquals("S8", it1.getArrivee().getIdentifiant());
        assertEquals(9.0, it1.getDureeTotale(), 0.01);
        assertEquals("P4, P7", it1.cheminTexte());
        assertEquals("S1", it2.getArrivee().getIdentifiant());
        assertEquals(16.0, it2.getDureeTotale(), 0.01);
        assertEquals("P4, P7, P9, P11", it2.cheminTexte());
    }

    @Test
    @DisplayName("TA-04 : P3, critère bloquant de S1 à S7 pour un skieur bleu (cas 2, ERR6)")
    void ta04CritereBloquant() {
        DomaineSkiable d = JeuxDeDonnees.d1();
        AucunCheminException e = assertThrows(AucunCheminException.class, () -> new RechercheItineraire(d, new FiltreArcs())
                .calculerItineraire(d.getSommet("S1"), d.getSommet("S7"), skieur(NiveauPiste.BLEUE)));
        assertNotNull(e.getCheminAlternatif());
        obtenu("TA-04", e.getCode() + " ; bloquant " + e.getCriteresBloquants() + " ; secours "
                + e.getCheminAlternatif().cheminTexte() + String.format(" (%.0f min)", e.getCheminAlternatif().getDureeTotale())
                + " ; avertissements " + e.getCheminAlternatif().getAvertissements().size());
        assertEquals("ERR6", e.getCode());
        assertEquals(java.util.List.of("niveau maximum BLEUE"), e.getCriteresBloquants());
        assertEquals("R1, P2, R2, P3, R3", e.getCheminAlternatif().cheminTexte());
        assertEquals(40.0, e.getCheminAlternatif().getDureeTotale(), 0.01);
        assertEquals(2, e.getCheminAlternatif().getAvertissements().size()); // P2 et P3
    }
}
