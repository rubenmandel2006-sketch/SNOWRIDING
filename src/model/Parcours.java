package model;

/** Représente un parcours de glisse généré selon l'objectif choisi. */
public class Parcours extends Trajet {
    private final boolean avecRetour;
    private final TypeObjectif typeObjectif;
    private final double valeurObjectif;

    /**
     * Crée un parcours vide.
     * @param depart sommet de départ A
     * @param typeObjectif durée, distance ou nombre de descentes
     * @param valeurObjectif valeur à ne pas dépasser
     * @param avecRetour vrai si le parcours doit finir en A
     * @param criteres critères de l'usager
     */
    public Parcours(Sommet depart, TypeObjectif typeObjectif, double valeurObjectif, boolean avecRetour, Criteres criteres) {
        super(depart, criteres);
        this.typeObjectif = typeObjectif;
        this.valeurObjectif = valeurObjectif;
        this.avecRetour = avecRetour;
    }

    /**
     * Renvoie la valeur atteinte pour le type d'objectif demandé.
     * @return la valeur atteinte pour le type d'objectif demandé
     */
    public double valeurObtenue() {
        if (typeObjectif == TypeObjectif.DISTANCE) {
            return distanceTotale;
        }
        if (typeObjectif == TypeObjectif.NB_DESCENTES) {
            return nbDescentes;
        }
        return dureeTotale;
    }

    /**
     * Renvoie l'écart entre l'objectif et la valeur obtenue.
     * @return l'écart entre l'objectif et la valeur obtenue
     */
    public double ecartObjectif() {
        return valeurObjectif - valeurObtenue();
    }

    /**
     * Renvoie le sommet où finit le parcours.
     * @return le sommet où finit le parcours
     */
    public Sommet getFin() {
        if (arcs.isEmpty()) {
            return depart;
        }
        return arcs.get(arcs.size() - 1).getExtremite();
    }

    /**
     * Renvoie vrai si le retour en A est demandé.
     * @return vrai si le retour en A est demandé
     */
    public boolean isAvecRetour() { return avecRetour; }
    /**
     * Renvoie le type d'objectif.
     * @return le type d'objectif
     */
    public TypeObjectif getTypeObjectif() { return typeObjectif; }
    /**
     * Renvoie la valeur de l'objectif.
     * @return la valeur de l'objectif
     */
    public double getValeurObjectif() { return valeurObjectif; }
}
