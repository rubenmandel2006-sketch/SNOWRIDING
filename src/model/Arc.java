package model;

/**
 * Arc du multigraphe : une piste, une remontée ou la redescente d'une remontée.
 * L'arc lit l'état de sa liaison : fermer R1 ferme aussi R1d.
 */
public class Arc {
    private final Liaison liaison;
    private final Sommet origine;
    private final Sommet extremite;
    private final boolean estRedescente;

    /**
     * Crée un arc.
     * @param liaison liaison représentée
     * @param origine sommet d'origine
     * @param extremite sommet d'extrémité
     * @param estRedescente vrai pour l'arc du haut vers le bas d'une remontée
     */
    public Arc(Liaison liaison, Sommet origine, Sommet extremite, boolean estRedescente) {
        this.liaison = liaison;
        this.origine = origine;
        this.extremite = extremite;
        this.estRedescente = estRedescente;
    }

    /**
     * Renvoie l'identifiant affiché (ex. R1d pour la redescente de R1).
     * @return l'identifiant affiché (ex. R1d pour la redescente de R1)
     */
    public String getIdentifiant() {
        return estRedescente ? liaison.getIdentifiant() + "d" : liaison.getIdentifiant();
    }

    /**
     * Renvoie vrai si la liaison est ouverte.
     * @return vrai si la liaison est ouverte
     */
    public boolean estOuvert() {
        return liaison.estOuverte();
    }

    /**
     * Durée de l'arc : celle de la liaison, sans attente pour une redescente.
     * @param n niveau de l'usager
     * @return la durée en minutes
     */
    public double duree(NiveauPiste n) {
        if (estRedescente) {
            return ((Remontee) liaison).getDureeMontee();
        }
        return liaison.duree(n);
    }

    /**
     * Renvoie la longueur en mètres.
     * @return la longueur en mètres
     */
    public double longueur() {
        return liaison.getLongueur();
    }

    /**
     * Renvoie vrai si l'arc est une piste.
     * @return vrai si l'arc est une piste
     */
    public boolean estPiste() {
        return liaison instanceof Piste;
    }

    /**
     * Renvoie vrai pour une remontée ou une redescente (utilisé pour compter le nombre de remontées).
     * @return vrai pour une remontée ou une redescente (utilisé pour compter le nombre de remontées)
     */
    public boolean compteCommeRemontee() {
        return !estPiste();
    }

    /**
     * Capacité de l'arc : le débit pour une remontée ou sa redescente,
     * Integer.MAX_VALUE pour une piste (remplacé par une grande valeur dans AnalyseSaturation).
     * @return la capacité en skieurs par heure
     */
    public int capacite() {
        if (estPiste()) {
            return Integer.MAX_VALUE;
        }
        return ((Remontee) liaison).getDebit();
    }

    /**
     * Renvoie la liaison représentée.
     * @return la liaison représentée
     */
    public Liaison getLiaison() {
        return liaison;
    }

    /**
     * Renvoie le sommet d'origine.
     * @return le sommet d'origine
     */
    public Sommet getOrigine() {
        return origine;
    }

    /**
     * Renvoie le sommet d'extrémité.
     * @return le sommet d'extrémité
     */
    public Sommet getExtremite() {
        return extremite;
    }

    /**
     * Renvoie vrai si c'est un arc de redescente.
     * @return vrai si c'est un arc de redescente
     */
    public boolean isRedescente() {
        return estRedescente;
    }

    @Override
    public String toString() {
        return getIdentifiant();
    }
}
