package model;

/** Ce qui est commun aux pistes et aux remontées (une liaison donne un ou deux arcs). */
public abstract class Liaison {
    /** Identifiant unique de la liaison (ex. P1, R1). */
    protected String identifiant;
    /** Nom affiché. */
    protected String nom;
    /** Longueur en mètres. */
    protected double longueur;
    /** État ouvert ou fermé. */
    protected Etat etat;
    /** Sommet de départ. */
    protected Sommet depart;
    /** Sommet d'arrivée. */
    protected Sommet arrivee;

    /**
     * Initialise les champs communs.
     * @param identifiant identifiant unique
     * @param nom nom affiché
     * @param depart sommet de départ
     * @param arrivee sommet d'arrivée
     * @param longueur longueur en mètres
     * @param etat état initial
     */
    protected Liaison(String identifiant, String nom, Sommet depart, Sommet arrivee, double longueur, Etat etat) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.depart = depart;
        this.arrivee = arrivee;
        this.longueur = longueur;
        this.etat = etat;
    }

    /**
     * Renvoie vrai si la liaison est ouverte.
     * @return vrai si la liaison est ouverte
     */
    public boolean estOuverte() {
        return etat == Etat.OUVERT;
    }

    /**
     * Change l'état ; les arcs de la liaison (ex. R1 et R1d) changent ensemble.
     * @param e nouvel état
     */
    public void setEtat(Etat e) {
        this.etat = e;
    }

    /**
     * Renvoie le secteur du sommet de départ.
     * @return le secteur du sommet de départ
     */
    public Secteur getSecteur() {
        return depart.getSecteur();
    }

    /**
     * Durée de la liaison pour un usager de ce niveau.
     * @param niveauUsager niveau de l'usager
     * @return la durée en minutes
     */
    public abstract double duree(NiveauPiste niveauUsager);

    /**
     * Renvoie l'identifiant.
     * @return l'identifiant
     */
    public String getIdentifiant() {
        return identifiant;
    }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Renvoie la longueur en mètres.
     * @return la longueur en mètres
     */
    public double getLongueur() {
        return longueur;
    }

    /**
     * Renvoie l'état.
     * @return l'état
     */
    public Etat getEtat() {
        return etat;
    }

    /**
     * Renvoie le sommet de départ.
     * @return le sommet de départ
     */
    public Sommet getDepart() {
        return depart;
    }

    /**
     * Renvoie le sommet d'arrivée.
     * @return le sommet d'arrivée
     */
    public Sommet getArrivee() {
        return arrivee;
    }

    @Override
    public String toString() {
        return identifiant;
    }
}
