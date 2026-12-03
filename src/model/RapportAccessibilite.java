package model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Résultat de l'analyse d'accessibilité : indicateurs principaux, zones connexes
 * et liaisons en amont à fermer pour éviter les culs-de-sac.
 */
public class RapportAccessibilite {
    private final List<Liaison> liaisonsFermees;
    private final Set<Sommet> inatteignables;
    private final Set<Sommet> culsDeSac;
    private final Set<Sommet> bloquesDebutants;
    private final boolean fortementConnexe;
    private final List<Set<Sommet>> zones;
    private final List<Arc> arcsAFermer;

    /**
     * Crée le rapport.
     * @param liaisonsFermees liaisons fermées en simulation
     * @param inatteignables indicateur 1
     * @param culsDeSac sommets en cul-de-sac
     * @param bloquesDebutants indicateur 4
     * @param fortementConnexe vrai si le domaine est fortement connexe
     * @param zones composantes fortement connexes (vide si fortement connexe)
     * @param arcsAFermer arcs amont des culs-de-sac
     */
    public RapportAccessibilite(List<Liaison> liaisonsFermees, Set<Sommet> inatteignables, Set<Sommet> culsDeSac,
                                Set<Sommet> bloquesDebutants, boolean fortementConnexe,
                                List<Set<Sommet>> zones, List<Arc> arcsAFermer) {
        this.liaisonsFermees = liaisonsFermees;
        this.inatteignables = inatteignables;
        this.culsDeSac = culsDeSac;
        this.bloquesDebutants = bloquesDebutants;
        this.fortementConnexe = fortementConnexe;
        this.zones = zones;
        this.arcsAFermer = arcsAFermer;
    }

    /**
     * Sommets qui ont un problème ici et pas dans le rapport « avant ».
     * @param avant rapport sans la fermeture étudiée
     * @return les nouveaux sommets inatteignables, culs-de-sac ou bloquants
     */
    public Set<Sommet> nouveauxProblemes(RapportAccessibilite avant) {
        Set<Sommet> res = new LinkedHashSet<>();
        for (Sommet s : inatteignables) if (!avant.inatteignables.contains(s)) res.add(s);
        for (Sommet s : culsDeSac) if (!avant.culsDeSac.contains(s)) res.add(s);
        for (Sommet s : bloquesDebutants) if (!avant.bloquesDebutants.contains(s)) res.add(s);
        return res;
    }

    /**
     * Renvoie vrai si aucun des indicateurs ne signale de problème.
     * @return vrai si aucun des indicateurs ne signale de problème
     */
    public boolean estSansProbleme() {
        return inatteignables.isEmpty() && culsDeSac.isEmpty() && bloquesDebutants.isEmpty() && fortementConnexe;
    }

    /**
     * Renvoie les liaisons fermées en simulation.
     * @return les liaisons fermées en simulation
     */
    public List<Liaison> getLiaisonsFermees() { return liaisonsFermees; }
    /**
     * Renvoie les sommets inatteignables.
     * @return les sommets inatteignables
     */
    public Set<Sommet> getInatteignables() { return inatteignables; }
    /**
     * Renvoie les culs-de-sac.
     * @return les culs-de-sac
     */
    public Set<Sommet> getCulsDeSac() { return culsDeSac; }
    /**
     * Renvoie les sommets bloquants pour un débutant.
     * @return les sommets bloquants pour un débutant
     */
    public Set<Sommet> getBloquesDebutants() { return bloquesDebutants; }
    /**
     * Renvoie vrai si le graphe des liaisons ouvertes est fortement connexe.
     * @return vrai si le graphe des liaisons ouvertes est fortement connexe
     */
    public boolean isFortementConnexe() { return fortementConnexe; }
    /**
     * Renvoie les zones (composantes fortement connexes).
     * @return les zones (composantes fortement connexes)
     */
    public List<Set<Sommet>> getZones() { return zones; }
    /**
     * Renvoie les arcs amont à fermer.
     * @return les arcs amont à fermer
     */
    public List<Arc> getArcsAFermer() { return new ArrayList<>(arcsAFermer); }
}
