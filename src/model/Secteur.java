package model;

import java.util.ArrayList;
import java.util.List;

/** Regroupe les sommets d'une même zone de la station. */
public class Secteur {
    private final String nom;
    private final List<Sommet> sommets = new ArrayList<>();

    /**
     * Crée un secteur vide.
     * @param nom nom du secteur, unique dans le domaine
     */
    public Secteur(String nom) {
        this.nom = nom;
    }

    /**
     * Ajoute un sommet au secteur.
     * @param s le sommet à ajouter
     */
    public void ajouterSommet(Sommet s) {
        sommets.add(s);
    }

    /**
     * Renvoie le nom du secteur.
     * @return le nom du secteur
     */
    public String getNom() {
        return nom;
    }

    /**
     * Renvoie les sommets du secteur, dans l'ordre du fichier.
     * @return les sommets du secteur, dans l'ordre du fichier
     */
    public List<Sommet> getSommets() {
        return sommets;
    }

    @Override
    public String toString() {
        return nom;
    }
}
