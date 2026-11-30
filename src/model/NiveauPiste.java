package model;

/**
 * Niveau (couleur) d'une piste, du plus facile au plus difficile.
 * Le coefficient multiplie la durée nominale d'une piste selon le niveau de l'usager.
 */
public enum NiveauPiste {
    /** Piste verte, coefficient 1,3. */
    VERTE(1.3),
    /** Piste bleue, coefficient 1,0 (durée nominale du fichier). */
    BLEUE(1.0),
    /** Piste rouge, coefficient 0,9. */
    ROUGE(0.9),
    /** Piste noire, coefficient 0,8. */
    NOIRE(0.8);

    private final double coefficientDuree;

    NiveauPiste(double coefficientDuree) {
        this.coefficientDuree = coefficientDuree;
    }

    /**
     * Renvoie le coefficient de vitesse selon le niveau du skieur (1,3 ; 1,0 ; 0,9 ; 0,8).
     * @return le coefficient appliqué à la durée nominale des pistes
     */
    public double getCoefficientDuree() {
        return coefficientDuree;
    }
}
