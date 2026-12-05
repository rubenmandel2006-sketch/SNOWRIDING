package outils;

import exceptions.InvalidDomainFormatException;
import java.io.IOException;
import model.DomaineSkiable;
import model.io.ChargeurDomaine;

/** Outils communs aux tests : chargement des jeux de données et trace du résultat obtenu. */
public class JeuxDeDonnees {
    /** Dossier des jeux de données. */
    public static final String DOSSIER = "donnees/";

    /**
     * Charge un jeu de données valide.
     * @param fichier nom du fichier dans donnees/
     * @return le domaine
     */
    public static DomaineSkiable charger(String fichier) {
        try {
            return new ChargeurDomaine().charger(DOSSIER + fichier);
        } catch (IOException | InvalidDomainFormatException e) {
            throw new IllegalStateException("Jeu de données illisible : " + e.getMessage(), e);
        }
    }

    /** @return le domaine D1 */
    public static DomaineSkiable d1() { return charger("domaine_fictif.txt"); }
    /** @return le domaine D2 */
    public static DomaineSkiable d2() { return charger("domaine_limites.txt"); }
    /** @return le domaine D3 */
    public static DomaineSkiable d3() { return charger("domaine_2alpes.txt"); }

    /**
     * Écrit le résultat obtenu d'un test, repris dans tests/resultats/synthese.md.
     * @param id identifiant du test (ex. TU-01)
     * @param obtenu résultat obtenu
     */
    public static void obtenu(String id, String obtenu) {
        System.out.println("OBTENU|" + id + "|" + obtenu);
    }
}
