package view;

import java.util.List;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.Liaison;
import model.Parcours;
import model.RapportAccessibilite;
import model.RapportSaturation;
import model.Service;

/**
 * Interface commune aux vues console et graphique (architecture MVC). Le contrôleur ne connaît que cette
 * interface : on peut brancher VueConsole ou VueGraphique sans le modifier.
 */
public interface Vue {
    /**
     * Affiche un menu.
     * @param titre lignes d'en-tête (domaine actif, borne...)
     * @param options lignes des choix
     */
    void afficherMenu(List<String> titre, List<String> options);

    /**
     * Renvoie le choix saisi (0 en fin de saisie) ; une saisie non numérique est redemandée.
     * @return le choix saisi (0 en fin de saisie) ; une saisie non numérique est redemandée
     */
    int lireChoix();

    /**
     * Lit une ligne de texte.
     * @param invite texte affiché avant la saisie
     * @return la saisie, sans espaces autour (chaîne vide si rien)
     */
    String lireTexte(String invite);

    /**
     * Renvoie les critères saisis par l'usager, ou null si la saisie est abandonnée.
     * @return les critères saisis par l'usager, ou null si la saisie est abandonnée
     */
    Criteres saisirCriteres();

    /**
     * Affiche une consultation filtrée du domaine.
     * @param d le domaine
     * @param liaisons liaisons retenues par les filtres
     * @param services services retenus par les filtres
     */
    void afficherConsultation(DomaineSkiable d, List<Liaison> liaisons, List<Service> services);

    /**
     * Affiche la feuille de route d'un itinéraire.
     * @param it l'itinéraire
     */
    void afficherItineraire(Itineraire it);

    /**
     * Affiche un parcours de glisse.
     * @param p le parcours
     */
    void afficherParcours(Parcours p);

    /**
     * Affiche un rapport d'accessibilité.
     * @param r le rapport après fermeture
     * @param avant le rapport sans la fermeture (pour les nouvelles anomalies), ou null
     */
    void afficherRapport(RapportAccessibilite r, RapportAccessibilite avant);

    /**
     * Affiche un rapport de saturation.
     * @param r le rapport
     */
    void afficherRapportSaturation(RapportSaturation r);

    /**
     * Affiche un message d'information.
     * @param m le message
     */
    void afficherMessage(String m);

    /**
     * Affiche une erreur ou une alerte.
     * @param m le message
     */
    void afficherErreur(String m);
}
