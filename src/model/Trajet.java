package model;

import java.util.ArrayList;
import java.util.List;

/** Résultat d'une recherche : suite ordonnée d'arcs et ses totaux. */
public abstract class Trajet {
    /** Sommet de départ. */
    protected Sommet depart;
    /** Arcs empruntés, dans l'ordre. */
    protected List<Arc> arcs = new ArrayList<>();
    /** Durée de chaque arc, dans l'ordre (pour la feuille de route). */
    protected List<Double> durees = new ArrayList<>();
    /** Durée totale en minutes. */
    protected double dureeTotale;
    /** Distance totale en mètres. */
    protected double distanceTotale;
    /** Nombre de remontées (redescentes comprises). */
    protected int nbRemontees;
    /** Nombre de descentes (pistes). */
    protected int nbDescentes;
    /** Critères utilisés pour le calcul. */
    protected Criteres criteres;
    /** Avertissements à afficher avec le trajet (ex. chemin de secours). */
    protected List<String> avertissements = new ArrayList<>();

    /**
     * Initialise un trajet vide.
     * @param depart sommet de départ
     * @param criteres critères du calcul
     */
    protected Trajet(Sommet depart, Criteres criteres) {
        this.depart = depart;
        this.criteres = criteres;
    }

    /**
     * Ajoute un arc à la fin du trajet et met à jour les totaux.
     * @param a l'arc
     * @param duree sa durée en minutes
     */
    public void ajouter(Arc a, double duree) {
        arcs.add(a);
        durees.add(duree);
        dureeTotale += duree;
        distanceTotale += a.longueur();
        if (a.compteCommeRemontee()) {
            nbRemontees++;
        } else {
            nbDescentes++;
        }
    }

    /**
     * Ajoute un avertissement.
     * @param m le texte
     */
    public void ajouterAvertissement(String m) {
        avertissements.add(m);
    }

    /**
     * Renvoie les arcs, dans l'ordre.
     * @return les arcs, dans l'ordre
     */
    public List<Arc> getArcs() { return arcs; }
    /**
     * Renvoie la durée de chaque arc.
     * @return la durée de chaque arc
     */
    public List<Double> getDurees() { return durees; }
    /**
     * Renvoie la durée totale.
     * @return la durée totale
     */
    public double getDureeTotale() { return dureeTotale; }
    /**
     * Renvoie la distance totale.
     * @return la distance totale
     */
    public double getDistanceTotale() { return distanceTotale; }
    /**
     * Renvoie le nombre de remontées.
     * @return le nombre de remontées
     */
    public int getNbRemontees() { return nbRemontees; }
    /**
     * Renvoie le nombre de descentes.
     * @return le nombre de descentes
     */
    public int getNbDescentes() { return nbDescentes; }
    /**
     * Renvoie le sommet de départ.
     * @return le sommet de départ
     */
    public Sommet getDepart() { return depart; }
    /**
     * Renvoie les critères.
     * @return les critères
     */
    public Criteres getCriteres() { return criteres; }
    /**
     * Renvoie les avertissements.
     * @return les avertissements
     */
    public List<String> getAvertissements() { return avertissements; }

    /**
     * Renvoie la suite des identifiants d'arcs, ex. « R1, P1, P7 ».
     * @return la suite des identifiants d'arcs, ex. « R1, P1, P7 »
     */
    public String cheminTexte() {
        List<String> ids = new ArrayList<>();
        for (Arc a : arcs) {
            ids.add(a.getIdentifiant());
        }
        return String.join(", ", ids);
    }
}
