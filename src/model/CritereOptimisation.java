package model;

/** Critère à optimiser lors d'une recherche d'itinéraire (détermine le poids des arcs). */
public enum CritereOptimisation {
    /** Poids = durée. */
    DUREE,
    /** Poids = longueur. */
    DISTANCE,
    /** Poids = 1 par remontée, 0 par piste. */
    NB_REMONTEES
}
