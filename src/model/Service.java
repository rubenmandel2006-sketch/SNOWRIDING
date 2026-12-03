package model;

/** Sanitaires, salle hors-sac ou poste de secours rattaché à un sommet. */
public class Service {
    private final String nom;
    private final TypeService type;
    private Etat etat;
    private final Sommet sommet;

    /**
     * Crée un service.
     * @param sommet sommet où se trouve le service
     * @param type type du service
     * @param nom nom affiché
     * @param etat état initial
     */
    public Service(Sommet sommet, TypeService type, String nom, Etat etat) {
        this.sommet = sommet;
        this.type = type;
        this.nom = nom;
        this.etat = etat;
    }

    /**
     * Renvoie vrai si le service est ouvert.
     * @return vrai si le service est ouvert
     */
    public boolean estOuvert() {
        return etat == Etat.OUVERT;
    }

    /**
     * Change l'état du service.
     * @param e nouvel état
     */
    public void setEtat(Etat e) {
        this.etat = e;
    }

    /**
     * Renvoie l'état du service.
     * @return l'état du service
     */
    public Etat getEtat() {
        return etat;
    }

    /**
     * Renvoie le nom du service.
     * @return le nom du service
     */
    public String getNom() {
        return nom;
    }

    /**
     * Renvoie le type du service.
     * @return le type du service
     */
    public TypeService getType() {
        return type;
    }

    /**
     * Renvoie le sommet du service.
     * @return le sommet du service
     */
    public Sommet getSommet() {
        return sommet;
    }
}
