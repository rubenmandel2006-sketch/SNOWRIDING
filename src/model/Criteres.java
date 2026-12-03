package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Choix de l'usager pour une recherche :
 * contraintes qui retirent des arcs, préférences qui ajoutent un malus,
 * et critère à optimiser qui choisit le poids.
 */
public class Criteres {
    private NiveauPiste niveauMax = NiveauPiste.NOIRE;
    private NiveauPiste niveauUsager = NiveauPiste.BLEUE;
    private NiveauPiste niveauPrefere = null;
    private Set<TypePiste> typesPisteExclus = new HashSet<>();
    private Set<TypeRemontee> typesRemonteeExclus = new HashSet<>();
    private Set<TypePiste> typesPisteEvites = new HashSet<>();
    private Set<TypeRemontee> typesRemonteeEvites = new HashSet<>();
    private CritereOptimisation critereOptimisation = CritereOptimisation.DUREE;
    private double malus = 1.5;

    /** Crée des critères par défaut (voir {@link #parDefaut()}). */
    public Criteres() {
    }

    /**
     * Critères par défaut : tous niveaux, skieur bleu, critère durée, aucune exclusion.
     * @return de nouveaux critères par défaut
     */
    public static Criteres parDefaut() {
        return new Criteres();
    }

    /**
     * Critères pour un skieur débutant : pistes vertes et bleues, toutes les remontées.
     * @return de nouveaux critères débutant
     */
    public static Criteres debutant() {
        Criteres c = new Criteres();
        c.niveauMax = NiveauPiste.BLEUE;
        return c;
    }

    /**
     * Liste des contraintes actives, sous forme de texte (ex. « niveau maximum BLEUE », « TELESKI exclu »).
     * @return les contraintes, une par élément
     */
    public List<String> contraintes() {
        List<String> res = new ArrayList<>();
        if (niveauMax != NiveauPiste.NOIRE) {
            res.add("niveau maximum " + niveauMax);
        }
        for (TypePiste t : TypePiste.values()) {
            if (typesPisteExclus.contains(t)) {
                res.add(t + " exclu");
            }
        }
        for (TypeRemontee t : TypeRemontee.values()) {
            if (typesRemonteeExclus.contains(t)) {
                res.add(t + " exclu");
            }
        }
        return res;
    }

    /**
     * Copie des critères sans une contrainte. Les critères de départ ne changent pas.
     * @param c une contrainte rendue par {@link #contraintes()}
     * @return une copie sans cette contrainte
     */
    public Criteres sansContrainte(String c) {
        Criteres copie = copier();
        if (c.startsWith("niveau maximum")) {
            copie.niveauMax = NiveauPiste.NOIRE;
        } else if (c.endsWith(" exclu")) {
            String nomType = c.substring(0, c.length() - " exclu".length());
            for (TypePiste t : TypePiste.values()) {
                if (t.name().equals(nomType)) {
                    copie.typesPisteExclus.remove(t);
                }
            }
            for (TypeRemontee t : TypeRemontee.values()) {
                if (t.name().equals(nomType)) {
                    copie.typesRemonteeExclus.remove(t);
                }
            }
        }
        return copie;
    }

    /**
     * Copie des critères sans aucune contrainte (pour savoir si le blocage vient des critères ou d'une fermeture).
     * @return une copie sans niveau maximum ni type exclu
     */
    public Criteres sansContraintes() {
        Criteres copie = copier();
        copie.niveauMax = NiveauPiste.NOIRE;
        copie.typesPisteExclus.clear();
        copie.typesRemonteeExclus.clear();
        return copie;
    }

    /**
     * Renvoie une copie indépendante de ces critères.
     * @return une copie indépendante de ces critères
     */
    public Criteres copier() {
        Criteres c = new Criteres();
        c.niveauMax = niveauMax;
        c.niveauUsager = niveauUsager;
        c.niveauPrefere = niveauPrefere;
        c.typesPisteExclus = new HashSet<>(typesPisteExclus);
        c.typesRemonteeExclus = new HashSet<>(typesRemonteeExclus);
        c.typesPisteEvites = new HashSet<>(typesPisteEvites);
        c.typesRemonteeEvites = new HashSet<>(typesRemonteeEvites);
        c.critereOptimisation = critereOptimisation;
        c.malus = malus;
        return c;
    }

    /**
     * Renvoie un résumé lisible des critères.
     * @return un résumé lisible des critères
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Usager ").append(niveauUsager).append(" | Niveau max ").append(niveauMax);
        if (niveauPrefere != null) {
            sb.append(" | Préféré ").append(niveauPrefere);
        }
        if (!typesPisteExclus.isEmpty() || !typesRemonteeExclus.isEmpty()) {
            sb.append(" | Exclus ");
            List<String> l = new ArrayList<>();
            for (TypePiste t : typesPisteExclus) l.add(t.name());
            for (TypeRemontee t : typesRemonteeExclus) l.add(t.name());
            sb.append(String.join(",", l));
        }
        if (!typesPisteEvites.isEmpty() || !typesRemonteeEvites.isEmpty()) {
            sb.append(" | Évités ");
            List<String> l = new ArrayList<>();
            for (TypePiste t : typesPisteEvites) l.add(t.name());
            for (TypeRemontee t : typesRemonteeEvites) l.add(t.name());
            sb.append(String.join(",", l));
        }
        sb.append(" | Critère ").append(critereOptimisation);
        return sb.toString();
    }

    /**
     * Renvoie le niveau maximum autorisé.
     * @return le niveau maximum autorisé
     */
    public NiveauPiste getNiveauMax() { return niveauMax; }
    /**
     * Modifie : niveau maximum autorisé (contrainte).
     * @param n niveau maximum autorisé (contrainte)
     */
    public void setNiveauMax(NiveauPiste n) { this.niveauMax = n; }
    /**
     * Renvoie le niveau de l'usager.
     * @return le niveau de l'usager
     */
    public NiveauPiste getNiveauUsager() { return niveauUsager; }
    /**
     * Modifie : niveau de l'usager (pour adapter les durées).
     * @param n niveau de l'usager (pour adapter les durées)
     */
    public void setNiveauUsager(NiveauPiste n) { this.niveauUsager = n; }
    /**
     * Renvoie le niveau préféré, ou null.
     * @return le niveau préféré, ou null
     */
    public NiveauPiste getNiveauPrefere() { return niveauPrefere; }
    /**
     * Modifie : niveau préféré (préférence), ou null.
     * @param n niveau préféré (préférence), ou null
     */
    public void setNiveauPrefere(NiveauPiste n) { this.niveauPrefere = n; }
    /**
     * Renvoie les types de piste exclus.
     * @return les types de piste exclus
     */
    public Set<TypePiste> getTypesPisteExclus() { return typesPisteExclus; }
    /**
     * Renvoie les types de remontée exclus.
     * @return les types de remontée exclus
     */
    public Set<TypeRemontee> getTypesRemonteeExclus() { return typesRemonteeExclus; }
    /**
     * Renvoie les types de piste évités.
     * @return les types de piste évités
     */
    public Set<TypePiste> getTypesPisteEvites() { return typesPisteEvites; }
    /**
     * Renvoie les types de remontée évités.
     * @return les types de remontée évités
     */
    public Set<TypeRemontee> getTypesRemonteeEvites() { return typesRemonteeEvites; }
    /**
     * Renvoie le critère optimisé.
     * @return le critère optimisé
     */
    public CritereOptimisation getCritereOptimisation() { return critereOptimisation; }
    /**
     * Modifie : critère optimisé.
     * @param c critère optimisé
     */
    public void setCritereOptimisation(CritereOptimisation c) { this.critereOptimisation = c; }
    /**
     * Renvoie le malus des préférences (1,5 par défaut).
     * @return le malus des préférences (1,5 par défaut)
     */
    public double getMalus() { return malus; }
}
