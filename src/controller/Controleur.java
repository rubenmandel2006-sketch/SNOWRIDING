package controller;

import exceptions.AucunCheminException;
import exceptions.InvalidDomainFormatException;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Criteres;
import model.DomaineSkiable;
import model.Etat;
import model.Itineraire;
import model.Liaison;
import model.NiveauPiste;
import model.Parcours;
import model.RapportAccessibilite;
import model.RapportSaturation;
import model.Remontee;
import model.Secteur;
import model.Service;
import model.Sommet;
import model.TypeObjectif;
import model.TypeService;
import model.algo.AnalyseAccessibilite;
import model.algo.AnalyseSaturation;
import model.algo.FiltreArcs;
import model.algo.RechercheItineraire;
import model.algo.RechercheParcours;
import model.io.ChargeurDomaine;
import model.io.SauvegardeEtat;
import view.Vue;

/**
 * Contrôleur MVC : reçoit les demandes de la vue, appelle le modèle et renvoie les résultats
 * à la vue. Il garde les domaines chargés, le domaine actif, la borne de l'usager et le mode
 * gestionnaire. Il ne connaît la vue qu'à travers l'interface {@link Vue}.
 */
public class Controleur {
    /** Mot de passe de la session gestionnaire. */
    public static final String MOT_DE_PASSE = "snowride";

    private Vue vue;
    private final Map<String, DomaineSkiable> domaines = new LinkedHashMap<>();
    private DomaineSkiable domaineActif;
    private Sommet positionBorne;
    private boolean modeGestionnaire;
    private Criteres criteres = Criteres.parDefaut();
    private boolean alerteBorneFaite = false;

    /**
     * Crée le contrôleur.
     * @param vue l'interface utilisée (console, graphique ou fausse vue de test)
     */
    public Controleur(Vue vue) {
        this.vue = vue;
    }

    // --- boucle des menus ---

    /** Lance le menu principal ; s'arrête quand l'utilisateur choisit « Quitter ». */
    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            List<String> options = new ArrayList<>();
            options.add("1. Charger un domaine skiable (fichier)");
            options.add("2. Changer de domaine actif");
            options.add("3. Session USAGER (borne interactive)");
            options.add("4. Session GESTIONNAIRE (mot de passe)");
            options.add("0. Quitter l'application");
            vue.afficherMenu(entete("MENU PRINCIPAL"), options);
            int choix = vue.lireChoix();
            try {
                switch (choix) {
                    case 1:
                        chargerDomaine(vue.lireTexte("Chemin du fichier (ex. donnees/domaine_fictif.txt) : "));
                        break;
                    case 2:
                        choisirDomaine();
                        break;
                    case 3:
                        if (verifierDomaine()) {
                            menuSession(false);
                        }
                        break;
                    case 4:
                        if (verifierDomaine() && connecterGestionnaire(vue.lireTexte("Mot de passe gestionnaire : "))) {
                            menuSession(true);
                            deconnecter();
                        }
                        break;
                    case 0:
                        continuer = false;
                        vue.afficherMessage("Au revoir.");
                        break;
                    default:
                        vue.afficherErreur("Choix " + choix + " hors menu (ERR11).");
                }
            } catch (RuntimeException e) {
                // On attrape les erreurs pour éviter que le programme ne plante
                vue.afficherErreur("Erreur inattendue : " + e.getMessage());
            }
        }
    }

    /** Menu de la session usager (gestionnaire = false) ou gestionnaire (true). */
    private void menuSession(boolean gestionnaire) {
        boolean continuer = true;
        alerteBorneFaite = false;
        while (continuer) {
            verifierBorne(); // ERR7 : alerte affichée en premier
            List<String> options = new ArrayList<>();
            options.add("1. Consulter l'état des pistes, remontées et services");
            options.add("2. Rechercher un itinéraire (A -> B)");
            options.add("3. Rechercher le service ouvert le plus proche");
            options.add("4. Rechercher un parcours de glisse");
            options.add("5. Paramétrer mes critères [" + criteres + "]");
            options.add("6. Changer de borne usager");
            if (gestionnaire) {
                options.add("------------------------------------------------------------");
                options.add("7. Ouvrir / fermer une piste ou une remontée");
                options.add("8. Ouvrir / fermer un service");
                options.add("9. Modifier un temps d'attente");
                options.add("10. Modifier le débit d'une remontée");
                options.add("11. Simuler une fermeture (étude d'accessibilité)");
                options.add("12. Analyser la saturation d'un sommet ou d'un secteur");
                options.add("13. Exporter l'état du domaine");
                options.add("14. Réinitialiser le domaine (recharger le fichier)");
                options.add("0. Déconnexion");
            } else {
                options.add("0. Retour au menu principal");
            }
            String profil = gestionnaire ? "POSTE GESTIONNAIRE" : "BORNE USAGER";
            vue.afficherMenu(entete("PROFIL : " + profil + " - Position : " + decrire(positionBorne)), options);
            int choix = vue.lireChoix();
            try {
                if (choix == 0) {
                    continuer = false;
                } else if (choix >= 1 && choix <= 6) {
                    actionUsager(choix);
                } else if (gestionnaire && choix >= 7 && choix <= 14) {
                    actionGestionnaire(choix);
                } else {
                    vue.afficherErreur("Choix " + choix + " hors menu (ERR11).");
                }
            } catch (RuntimeException e) {
                vue.afficherErreur("Erreur inattendue : " + e.getMessage());
            }
        }
    }

    private void actionUsager(int choix) {
        switch (choix) {
            case 1:
                demanderConsultation();
                break;
            case 2: {
                String a = lireSommetOuBorne("Départ");
                String b = vue.lireTexte("Arrivée (identifiant) : ");
                if (a.equals(b) && !a.isEmpty()) {
                    vue.afficherErreur("Le départ et l'arrivée sont identiques (ERR4). "
                            + "Pour tourner depuis " + a + ", utilisez la recherche de parcours (UC2).");
                    String rep = vue.lireTexte("Lancer une recherche de parcours depuis " + a + " ? (O/N) : ");
                    if (rep.equalsIgnoreCase("O")) {
                        demanderParcours(a);
                    }
                } else {
                    rechercherItineraire(a, b, criteres);
                }
                break;
            }
            case 3: {
                String a = lireSommetOuBorne("Départ");
                String t = vue.lireTexte("Service [1 SANITAIRES, 2 SALLE_HORS_SAC, 3 POSTE_DE_SECOURS] : ");
                TypeService ts = lireTypeService(t);
                if (ts != null) {
                    rechercherService(a, ts, criteres);
                }
                break;
            }
            case 4:
                demanderParcours(lireSommetOuBorne("Départ"));
                break;
            case 5: {
                Criteres c = vue.saisirCriteres();
                if (c != null) {
                    setCriteres(c);
                    vue.afficherMessage("Critères enregistrés : " + criteres);
                }
                break;
            }
            default:
                choisirBorne(vue.lireTexte("Nouvelle borne (identifiant du sommet) : "));
        }
    }

    private void actionGestionnaire(int choix) {
        switch (choix) {
            case 7: {
                String id = vue.lireTexte("Identifiant de la piste ou de la remontée : ");
                String e = vue.lireTexte("Nouvel état [O = ouvrir, F = fermer] : ");
                Etat etat = lireEtat(e);
                if (etat != null) {
                    changerEtat(id, etat);
                }
                break;
            }
            case 8:
                demanderEtatService();
                break;
            case 9: {
                String id = vue.lireTexte("Identifiant de la remontée : ");
                String t = vue.lireTexte("Nouveau temps d'attente (minutes) : ");
                try {
                    modifierTempsAttente(id, Double.parseDouble(t.replace(',', '.')));
                } catch (NumberFormatException ex) {
                    vue.afficherErreur("Saisie invalide « " + t + " » : un nombre est attendu (ERR11).");
                }
                break;
            }
            case 10: {
                String id = vue.lireTexte("Identifiant de la remontée : ");
                Liaison l = domaineActif.getLiaison(id);
                if (!(l instanceof Remontee)) {
                    vue.afficherErreur("Remontée « " + id + " » inconnue (ERR11).");
                    break;
                }
                String d = vue.lireTexte("Nouveau débit (skieurs par heure, entier > 0) [actuel "
                        + ((Remontee) l).getDebit() + "] : ");
                try {
                    modifierDebit(id, Integer.parseInt(d));
                } catch (NumberFormatException ex) {
                    vue.afficherErreur("Saisie invalide « " + d + " » : un entier est attendu (ERR11). Débit inchangé : "
                            + ((Remontee) l).getDebit() + " skieurs/h.");
                }
                break;
            }
            case 11: {
                List<String> ids = lireListe(vue.lireTexte("Liaisons à fermer en simulation (ex. R3 ou P5,P6) : "));
                if (simulerFermeture(ids) != null) {
                    String rep = vue.lireTexte("Valider la fermeture ? (O = valider, N = annuler) : ");
                    if (rep.equalsIgnoreCase("O")) {
                        validerFermeture(ids);
                    } else {
                        vue.afficherMessage("Simulation annulée : l'état réel du domaine n'a pas changé.");
                    }
                }
                break;
            }
            case 12: {
                String zone = vue.lireTexte("Zone à étudier (identifiant de sommet ou nom de secteur) : ");
                List<String> ids = lireListe(vue.lireTexte(
                        "Fermetures à simuler pour comparer avant / après (vide = aucune) : "));
                analyserSaturation(zone, ids);
                break;
            }
            case 13:
                exporterEtat(vue.lireTexte("Fichier d'export (ex. export_etat.txt) : "));
                break;
            default:
                reinitialiser();
        }
    }

    // --- actions ---

    /**
     * Charge un fichier et en fait le domaine actif. En cas d'erreur, le domaine précédent est gardé.
     * @param chemin chemin du fichier
     * @return vrai si le chargement a réussi
     */
    public boolean chargerDomaine(String chemin) {
        ChargeurDomaine ch = new ChargeurDomaine();
        try {
            DomaineSkiable d = ch.charger(chemin);
            domaines.put(d.getNom(), d);
            activer(d);
            vue.afficherMessage("Domaine « " + d.getNom() + " » chargé : " + d.nbSommets() + " sommets, "
                    + d.nbLiaisons() + " liaisons (" + d.nbArcs() + " arcs), " + d.getServices().size() + " services.");
            for (String a : ch.getAvertissements()) {
                vue.afficherErreur("Avertissement : " + a);
            }
            return true;
        } catch (NoSuchFileException e) {
            vue.afficherErreur("Fichier introuvable : " + chemin + " (ERR1)." + domaineGarde());
        } catch (IOException e) {
            vue.afficherErreur("Fichier illisible : " + chemin + " (ERR1) - " + e.getMessage() + domaineGarde());
        } catch (InvalidDomainFormatException e) {
            vue.afficherErreur("Chargement annulé (ERR2) - " + e.getMessage() + "." + domaineGarde());
        }
        return false;
    }

    private String domaineGarde() {
        return domaineActif == null ? "" : " Le domaine « " + domaineActif.getNom() + " » reste actif.";
    }

    private void activer(DomaineSkiable d) {
        domaineActif = d;
        positionBorne = d.getBasStation().get(0);
    }

    /**
     * Change le domaine actif.
     * @param nom nom d'un domaine déjà chargé
     * @return vrai si le domaine existe
     */
    public boolean changerDomaine(String nom) {
        DomaineSkiable d = domaines.get(nom);
        if (d == null) {
            vue.afficherErreur("Domaine « " + nom + " » non chargé.");
            return false;
        }
        activer(d);
        vue.afficherMessage("Domaine actif : " + d.getNom());
        return true;
    }

    private void choisirDomaine() {
        if (domaines.isEmpty()) {
            vue.afficherErreur("Aucun domaine chargé.");
            return;
        }
        List<String> noms = new ArrayList<>(domaines.keySet());
        List<String> options = new ArrayList<>();
        for (int i = 0; i < noms.size(); i++) {
            options.add((i + 1) + ". " + noms.get(i) + (domaines.get(noms.get(i)) == domaineActif ? " (actif)" : ""));
        }
        options.add("0. Annuler");
        List<String> titre = new ArrayList<>();
        titre.add("Domaines chargés");
        vue.afficherMenu(titre, options);
        int c = vue.lireChoix();
        if (c >= 1 && c <= noms.size()) {
            changerDomaine(noms.get(c - 1));
        } else if (c != 0) {
            vue.afficherErreur("Choix " + c + " hors menu (ERR11).");
        }
    }

    /**
     * Consultation filtrée. Un filtre null n'est pas appliqué.
     * @param secteur nom du secteur ou null
     * @param niveau niveau ou null
     * @param type type de piste ou de remontée ou null
     * @param etat état ou null
     */
    public void consulter(String secteur, NiveauPiste niveau, String type, Etat etat) {
        if (!verifierDomaine()) {
            return;
        }
        vue.afficherConsultation(domaineActif, domaineActif.consulter(secteur, niveau, type, etat),
                domaineActif.consulterServices(secteur, etat));
    }

    private void demanderConsultation() {
        String s = vue.lireTexte("Filtre secteur (vide = tous) : ");
        if (!s.isEmpty() && domaineActif.getSecteur(s) == null) {
            boolean trouve = false;
            for (Secteur sec : domaineActif.getSecteurs()) {
                if (sec.getNom().equalsIgnoreCase(s)) trouve = true;
            }
            if (!trouve) {
                vue.afficherErreur("Secteur « " + s + " » inconnu (ERR11).");
                return;
            }
        }
        String n = vue.lireTexte("Filtre niveau [VERTE, BLEUE, ROUGE, NOIRE] (vide = tous) : ");
        NiveauPiste niveau = null;
        if (!n.isEmpty()) {
            try {
                niveau = NiveauPiste.valueOf(n.toUpperCase());
            } catch (IllegalArgumentException e) {
                vue.afficherErreur("Niveau « " + n + " » inconnu (ERR11).");
                return;
            }
        }
        String t = vue.lireTexte("Filtre type (ex. DAMEE, TELESKI ; vide = tous) : ");
        String e = vue.lireTexte("Filtre état [OUVERT, FERME] (vide = tous) : ");
        Etat etat = null;
        if (!e.isEmpty()) {
            try {
                etat = Etat.valueOf(e.toUpperCase());
            } catch (IllegalArgumentException ex) {
                vue.afficherErreur("État « " + e + " » inconnu (ERR11).");
                return;
            }
        }
        String secteur = null;
        if (!s.isEmpty()) {
            secteur = s;
        }
        String type = null;
        if (!t.isEmpty()) {
            type = t.toUpperCase();
        }
        consulter(secteur, niveau, type, etat);
    }

    /**
     * Itinéraire de A vers B. Affiche la feuille de route ou l'erreur.
     * @param idA identifiant du départ
     * @param idB identifiant de l'arrivée
     * @param c critères de l'usager
     */
    public void rechercherItineraire(String idA, String idB, Criteres c) {
        if (!verifierDomaine()) {
            return;
        }
        Sommet a = sommet(idA);
        Sommet b = sommet(idB);
        if (a == null || b == null) {
            return;
        }
        if (a == b) {
            vue.afficherErreur("Le départ et l'arrivée sont identiques (ERR4) : utilisez la recherche de parcours (UC2).");
            return;
        }
        try {
            vue.afficherItineraire(new RechercheItineraire(domaineActif, new FiltreArcs()).calculerItineraire(a, b, c));
        } catch (AucunCheminException e) {
            afficherAucunChemin(e);
            verifierBorne();
        }
    }

    /**
     * Service ouvert le plus proche.
     * @param idA identifiant du départ
     * @param t type de service
     * @param c critères de l'usager
     */
    public void rechercherService(String idA, TypeService t, Criteres c) {
        if (!verifierDomaine()) {
            return;
        }
        Sommet a = sommet(idA);
        if (a == null) {
            return;
        }
        try {
            Itineraire it = new RechercheItineraire(domaineActif, new FiltreArcs()).serviceLePlusProche(a, t, c);
            String noms = "";
            for (Service s : it.getArrivee().getServices()) {
                if (s.getType() == t && s.estOuvert()) noms = s.getNom();
            }
            vue.afficherMessage("Service " + t + " ouvert le plus proche : " + noms + " en " + decrire(it.getArrivee()) + ".");
            vue.afficherItineraire(it);
        } catch (AucunCheminException e) {
            afficherAucunChemin(e);
        }
    }

    /**
     * Parcours de glisse.
     * @param idA identifiant du départ
     * @param t type d'objectif
     * @param v valeur de l'objectif
     * @param r vrai si retour au départ
     * @param c critères de l'usager
     */
    public void rechercherParcours(String idA, TypeObjectif t, double v, boolean r, Criteres c) {
        if (!verifierDomaine()) {
            return;
        }
        Sommet a = sommet(idA);
        if (a == null) {
            return;
        }
        try {
            vue.afficherParcours(new RechercheParcours(domaineActif, new FiltreArcs()).calculerParcours(a, t, v, r, c));
        } catch (AucunCheminException e) {
            afficherAucunChemin(e);
        }
    }

    private void demanderParcours(String a) {
        String t = vue.lireTexte("Objectif [1 DUREE (min), 2 DISTANCE (m), 3 NB_DESCENTES] : ");
        TypeObjectif type;
        switch (t) {
            case "1": type = TypeObjectif.DUREE; break;
            case "2": type = TypeObjectif.DISTANCE; break;
            case "3": type = TypeObjectif.NB_DESCENTES; break;
            default:
                vue.afficherErreur("Objectif « " + t + " » invalide (ERR11).");
                return;
        }
        String v = vue.lireTexte("Valeur de l'objectif : ");
        double valeur;
        try {
            valeur = Double.parseDouble(v.replace(',', '.'));
        } catch (NumberFormatException e) {
            vue.afficherErreur("Saisie invalide « " + v + " » : un nombre est attendu (ERR11).");
            return;
        }
        if (valeur <= 0) {
            vue.afficherErreur("L'objectif doit être positif (ERR11).");
            return;
        }
        String r = vue.lireTexte("Retour au point de départ ? (O/N) : ");
        rechercherParcours(a, type, valeur, r.equalsIgnoreCase("O"), criteres);
    }
}
