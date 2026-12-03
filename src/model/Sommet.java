package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Sommet du graphe : point du domaine où le skieur peut faire un choix.
 * Il garde ses listes d'adjacence (arcs sortants et entrants) et ses services.
 */
public class Sommet {
    private final String identifiant;
    private final String nom;
    private final int altitude;
    private final boolean estBasStation;
    private final Secteur secteur;
    private final List<Arc> arcsSortants = new ArrayList<>();
    private final List<Arc> arcsEntrants = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();

    /**
     * Crée un sommet.
     * @param identifiant identifiant unique (ex. S1)
     * @param nom nom affiché
     * @param altitude altitude en mètres
     * @param estBasStation vrai si c'est un bas de station
     * @param secteur secteur du sommet
     */
    public Sommet(String identifiant, String nom, int altitude, boolean estBasStation, Secteur secteur) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.altitude = altitude;
        this.estBasStation = estBasStation;
        this.secteur = secteur;
    }

    /**
     * Ajoute un arc à la liste d'adjacence sortante.
     * @param a arc dont ce sommet est l'origine
     */
    public void ajouterArcSortant(Arc a) {
        arcsSortants.add(a);
    }

    /**
     * Ajoute un arc à la liste des arcs entrants (utile pour le parcours inversé).
     * @param a arc dont ce sommet est l'extrémité
     */
    public void ajouterArcEntrant(Arc a) {
        arcsEntrants.add(a);
    }

    /**
     * Rattache un service à ce sommet.
     * @param s le service
     */
    public void ajouterService(Service s) {
        services.add(s);
    }

    /**
     * Indique si le sommet a un service ouvert du type demandé.
     * @param t type de service cherché
     * @return vrai si un tel service est ouvert ici
     */
    public boolean aServiceOuvert(TypeService t) {
        for (Service s : services) {
            if (s.getType() == t && s.estOuvert()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Renvoie les arcs sortants, dans l'ordre du fichier.
     * @return les arcs sortants, dans l'ordre du fichier
     */
    public List<Arc> getArcsSortants() {
        return arcsSortants;
    }

    /**
     * Renvoie les arcs entrants, dans l'ordre du fichier.
     * @return les arcs entrants, dans l'ordre du fichier
     */
    public List<Arc> getArcsEntrants() {
        return arcsEntrants;
    }

    /**
     * Renvoie les services du sommet.
     * @return les services du sommet
     */
    public List<Service> getServices() {
        return services;
    }

    /**
     * Renvoie l'identifiant du sommet.
     * @return l'identifiant du sommet
     */
    public String getIdentifiant() {
        return identifiant;
    }

    /**
     * Renvoie le nom du sommet.
     * @return le nom du sommet
     */
    public String getNom() {
        return nom;
    }

    /**
     * Renvoie l'altitude en mètres.
     * @return l'altitude en mètres
     */
    public int getAltitude() {
        return altitude;
    }

    /**
     * Renvoie vrai si le sommet est un bas de station.
     * @return vrai si le sommet est un bas de station
     */
    public boolean isBasStation() {
        return estBasStation;
    }

    /**
     * Renvoie le secteur du sommet.
     * @return le secteur du sommet
     */
    public Secteur getSecteur() {
        return secteur;
    }

    @Override
    public String toString() {
        return identifiant;
    }
}
