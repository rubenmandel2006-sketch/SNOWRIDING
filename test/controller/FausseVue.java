package controller;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.Liaison;
import model.Parcours;
import model.RapportAccessibilite;
import model.RapportSaturation;
import model.Service;
import view.Vue;

/**
 * Fausse vue utilisée par les tests unitaires : elle simule les saisies et enregistre les
 * méthodes appelées, pour tester le contrôleur sans clavier.
 */
public class FausseVue implements Vue {
    /** Saisies à renvoyer, dans l'ordre (texte ou choix). */
    public final Deque<String> saisies = new ArrayDeque<>();
    /** Critères renvoyés par saisirCriteres, dans l'ordre. */
    public final Deque<Criteres> criteres = new ArrayDeque<>();
    /** Noms des méthodes appelées, dans l'ordre. */
    public final List<String> appels = new ArrayList<>();
    /** Itinéraires reçus. */
    public final List<Itineraire> itineraires = new ArrayList<>();
    /** Rapports d'accessibilité reçus. */
    public final List<RapportAccessibilite> rapports = new ArrayList<>();
    /** Rapports de saturation reçus. */
    public final List<RapportSaturation> rapportsSaturation = new ArrayList<>();
    /** Messages et erreurs reçus. */
    public final List<String> messages = new ArrayList<>();
    /** Erreurs reçues. */
    public final List<String> erreurs = new ArrayList<>();

    /**
     * Ajoute des saisies.
     * @param s les saisies, dans l'ordre
     * @return cette vue
     */
    public FausseVue saisir(String... s) {
        for (String x : s) saisies.add(x);
        return this;
    }

    /**
     * Compte les appels d'une méthode.
     * @param nom nom de la méthode
     * @return le nombre d'appels
     */
    public int nbAppels(String nom) {
        int n = 0;
        for (String a : appels) if (a.equals(nom)) n++;
        return n;
    }

    @Override public void afficherMenu(List<String> titre, List<String> options) { appels.add("afficherMenu"); }
    @Override public int lireChoix() {
        appels.add("lireChoix");
        String s = saisies.isEmpty() ? "0" : saisies.poll();
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }
    @Override public String lireTexte(String invite) { appels.add("lireTexte"); return saisies.isEmpty() ? "" : saisies.poll(); }
    @Override public Criteres saisirCriteres() { appels.add("saisirCriteres"); return criteres.poll(); }
    @Override public void afficherConsultation(DomaineSkiable d, List<Liaison> l, List<Service> s) { appels.add("afficherConsultation"); }
    @Override public void afficherItineraire(Itineraire it) { appels.add("afficherItineraire"); itineraires.add(it); }
    @Override public void afficherParcours(Parcours p) { appels.add("afficherParcours"); }
    @Override public void afficherRapport(RapportAccessibilite r, RapportAccessibilite avant) { appels.add("afficherRapport"); rapports.add(r); }
    @Override public void afficherRapportSaturation(RapportSaturation r) { appels.add("afficherRapportSaturation"); rapportsSaturation.add(r); }
    @Override public void afficherMessage(String m) { appels.add("afficherMessage"); messages.add(m); }
    @Override public void afficherErreur(String m) { appels.add("afficherErreur"); messages.add(m); erreurs.add(m); }
}
