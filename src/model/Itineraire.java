package model;

/** Représente un itinéraire calculé entre deux sommets. */
public class Itineraire extends Trajet {
    private final Sommet arrivee;

    /**
     * Crée un itinéraire vide.
     * @param depart sommet de départ
     * @param arrivee sommet d'arrivée
     * @param criteres critères du calcul
     */
    public Itineraire(Sommet depart, Sommet arrivee, Criteres criteres) {
        super(depart, criteres);
        this.arrivee = arrivee;
    }

    /**
     * Renvoie le sommet d'arrivée.
     * @return le sommet d'arrivée
     */
    public Sommet getArrivee() {
        return arrivee;
    }
}
