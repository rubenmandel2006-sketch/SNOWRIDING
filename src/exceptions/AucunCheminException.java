package exceptions;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.Sommet;
import model.Trajet;

/**
 * Aucun chemin ou parcours trouvé.
 * Elle garde les critères bloquants, les sommets accessibles et un éventuel chemin de secours.
 */
public class AucunCheminException extends Exception {
    /** Cas d'erreur. */
    private final String code;
    /** Critères qui bloquent seuls. */
    private final List<String> criteresBloquants;
    /** Sommets atteignables depuis le départ. */
    private final Set<Sommet> sommetsAccessibles;
    /** Chemin de secours, ou null. */
    private final Trajet cheminAlternatif;

    /**
     * Crée l'exception.
     * @param code code indiquant la raison de l'absence de chemin
     * @param message explication pour l'usager
     * @param criteresBloquants critères qui bloquent seuls, peut être vide
     * @param sommetsAccessibles sommets atteignables depuis le départ, peut être vide
     * @param cheminAlternatif chemin de secours, ou null
     */
    public AucunCheminException(String code, String message, List<String> criteresBloquants,
                                Set<Sommet> sommetsAccessibles, Trajet cheminAlternatif) {
        super(message);
        this.code = code;
        this.criteresBloquants = criteresBloquants == null ? new ArrayList<>() : criteresBloquants;
        this.sommetsAccessibles = sommetsAccessibles == null ? new LinkedHashSet<>() : sommetsAccessibles;
        this.cheminAlternatif = cheminAlternatif;
    }

    /**
     * Renvoie le code d'erreur (type d'erreur).
     * @return le code d'erreur (type d'erreur)
     */
    public String getCode() { return code; }
    /**
     * Renvoie les critères bloquants.
     * @return les critères bloquants
     */
    public List<String> getCriteresBloquants() { return criteresBloquants; }
    /**
     * Renvoie les sommets accessibles depuis le départ.
     * @return les sommets accessibles depuis le départ
     */
    public Set<Sommet> getSommetsAccessibles() { return sommetsAccessibles; }
    /**
     * Renvoie le chemin de secours, ou null.
     * @return le chemin de secours, ou null
     */
    public Trajet getCheminAlternatif() { return cheminAlternatif; }
}
