package model;

/** Remontée mécanique : arc du bas vers le haut, avec un débit. */
public class Remontee extends Liaison {
    private final TypeRemontee type;
    private final double dureeMontee;
    private double tempsAttente;
    private final boolean descenteAutorisee;
    private int debit;

    /**
     * Crée une remontée.
     * @param identifiant identifiant unique
     * @param nom nom affiché
     * @param depart sommet du bas
     * @param arrivee sommet du haut
     * @param type type de remontée
     * @param longueur longueur en mètres
     * @param dureeMontee durée du trajet en minutes
     * @param tempsAttente temps d'attente moyen en minutes
     * @param descenteAutorisee vrai si on peut redescendre avec
     * @param etat état initial
     * @param debit débit en skieurs par heure (entier strictement positif)
     */
    public Remontee(String identifiant, String nom, Sommet depart, Sommet arrivee, TypeRemontee type,
                    double longueur, double dureeMontee, double tempsAttente, boolean descenteAutorisee,
                    Etat etat, int debit) {
        super(identifiant, nom, depart, arrivee, longueur, etat);
        this.type = type;
        this.dureeMontee = dureeMontee;
        this.tempsAttente = tempsAttente;
        this.descenteAutorisee = descenteAutorisee;
        setDebit(debit);
    }

    /**
     * Durée = durée de montée + temps d'attente.
     * @param niveauUsager non utilisé pour une remontée
     * @return la durée en minutes
     */
    @Override
    public double duree(NiveauPiste niveauUsager) {
        return dureeMontee + tempsAttente;
    }

    /**
     * Modifie le temps d'attente.
     * @param t nouveau temps d'attente en minutes (&gt;= 0)
     */
    public void setTempsAttente(double t) {
        if (t < 0) {
            throw new IllegalArgumentException("Le temps d'attente doit être positif ou nul (" + t + ")");
        }
        this.tempsAttente = t;
    }

    /**
     * Modifie le débit ; une valeur &lt;= 0 est refusée et l'ancien débit est gardé.
     * @param d nouveau débit en skieurs par heure
     */
    public void setDebit(int d) {
        if (d <= 0) {
            throw new IllegalArgumentException("Le débit doit être un entier strictement positif (" + d + ")");
        }
        this.debit = d;
    }

    /**
     * Renvoie le débit en skieurs par heure.
     * @return le débit en skieurs par heure
     */
    public int getDebit() {
        return debit;
    }

    /**
     * Renvoie le type de remontée.
     * @return le type de remontée
     */
    public TypeRemontee getType() {
        return type;
    }

    /**
     * Renvoie la durée de montée seule (utilisée pour la redescente).
     * @return la durée de montée seule (utilisée pour la redescente)
     */
    public double getDureeMontee() {
        return dureeMontee;
    }

    /**
     * Renvoie le temps d'attente.
     * @return le temps d'attente
     */
    public double getTempsAttente() {
        return tempsAttente;
    }

    /**
     * Renvoie vrai si la descente en remontée est autorisée.
     * @return vrai si la descente en remontée est autorisée
     */
    public boolean isDescenteAutorisee() {
        return descenteAutorisee;
    }
}
