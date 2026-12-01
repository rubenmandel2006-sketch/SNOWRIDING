package model;

/** Piste : arc du haut vers le bas. */
public class Piste extends Liaison {
    private final NiveauPiste niveau;
    private final TypePiste type;
    private final double dureeNominale;
    private final boolean damee;

    /**
     * Crée une piste.
     * @param identifiant identifiant unique
     * @param nom nom affiché
     * @param depart sommet du haut
     * @param arrivee sommet du bas
     * @param niveau couleur
     * @param type nature technique
     * @param longueur longueur en mètres
     * @param dureeNominale durée pour un skieur bleu, en minutes
     * @param damee vrai si la piste est damée
     * @param etat état initial
     */
    public Piste(String identifiant, String nom, Sommet depart, Sommet arrivee, NiveauPiste niveau,
                 TypePiste type, double longueur, double dureeNominale, boolean damee, Etat etat) {
        super(identifiant, nom, depart, arrivee, longueur, etat);
        this.niveau = niveau;
        this.type = type;
        this.dureeNominale = dureeNominale;
        this.damee = damee;
    }

    /**
     * Durée = durée nominale x coefficient du niveau de l'usager.
     * @param niveauUsager niveau de l'usager
     * @return la durée en minutes
     */
    @Override
    public double duree(NiveauPiste niveauUsager) {
        return dureeNominale * niveauUsager.getCoefficientDuree();
    }

    /**
     * Renvoie le niveau de la piste.
     * @return le niveau de la piste
     */
    public NiveauPiste getNiveau() {
        return niveau;
    }

    /**
     * Renvoie le type de la piste.
     * @return le type de la piste
     */
    public TypePiste getType() {
        return type;
    }

    /**
     * Renvoie la durée nominale (skieur bleu).
     * @return la durée nominale (skieur bleu)
     */
    public double getDureeNominale() {
        return dureeNominale;
    }

    /**
     * Renvoie vrai si la piste est damée.
     * @return vrai si la piste est damée
     */
    public boolean isDamee() {
        return damee;
    }
}
