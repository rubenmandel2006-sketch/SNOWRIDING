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

    private void afficherAucunChemin(AucunCheminException e) {
        StringBuilder sb = new StringBuilder(e.getCode() + " : " + e.getMessage());
        if (!e.getSommetsAccessibles().isEmpty() && e.getCode().equals("ERR5")) {
            List<String> ids = new ArrayList<>();
            for (Sommet s : e.getSommetsAccessibles()) ids.add(s.getIdentifiant());
            sb.append(" Points accessibles depuis le départ : ").append(String.join(", ", ids)).append(".");
        }
        vue.afficherErreur(sb.toString());
        if (e.getCheminAlternatif() != null) {
            if (e.getCode().equals("ERR8")) {
                vue.afficherMessage("Parcours de repli vers le bas de station le plus proche (H22) :");
            } else {
                vue.afficherMessage("Chemin de secours proposé, à vos risques (voir avertissements) :");
            }
            vue.afficherItineraire((Itineraire) e.getCheminAlternatif());
        } else if (e.getCode().equals("ERR8")) {
            vue.afficherMessage("Aucun bas de station n'est atteignable depuis ce point : contactez le poste de secours.");
        }
    }

    /**
     * Ouvre la session gestionnaire si le mot de passe est bon.
     * @param motDePasse mot de passe saisi
     * @return vrai si la connexion réussit
     */
    public boolean connecterGestionnaire(String motDePasse) {
        if (MOT_DE_PASSE.equals(motDePasse)) {
            modeGestionnaire = true;
            vue.afficherMessage("Connexion gestionnaire réussie.");
            return true;
        }
        vue.afficherErreur("Mot de passe incorrect : accès gestionnaire refusé (ERR11).");
        return false;
    }

    /** Ferme la session gestionnaire. */
    public void deconnecter() {
        modeGestionnaire = false;
    }

    private boolean verifierGestionnaire() {
        if (!modeGestionnaire) {
            vue.afficherErreur("Action réservée au gestionnaire : connectez-vous d'abord.");
            return false;
        }
        return verifierDomaine();
    }

    /**
     * Ouvre ou ferme une liaison, puis affiche l'étude d'accessibilité.
     * @param id identifiant de la piste ou de la remontée
     * @param e nouvel état
     * @return vrai si l'état a changé
     */
    public boolean changerEtat(String id, Etat e) {
        if (!verifierGestionnaire()) {
            return false;
        }
        Liaison l = domaineActif.getLiaison(id);
        if (l == null) {
            vue.afficherErreur("Liaison « " + id + " » inconnue (ERR11).");
            return false;
        }
        AnalyseAccessibilite acc = new AnalyseAccessibilite(domaineActif);
        RapportAccessibilite avant = acc.analyser(new HashSet<>());
        l.setEtat(e);
        vue.afficherMessage(id + " (" + l.getNom() + ") est maintenant " + (e == Etat.OUVERT ? "OUVERTE" : "FERMÉE") + ".");
        vue.afficherRapport(acc.analyser(new HashSet<>()), avant);
        alerteBorneFaite = false;
        verifierBorne();
        return true;
    }

    /**
     * Ouvre ou ferme un service.
     * @param idSommet sommet du service
     * @param t type de service
     * @param e nouvel état
     * @return vrai si un service a été trouvé
     */
    public boolean changerEtatService(String idSommet, TypeService t, Etat e) {
        if (!verifierGestionnaire()) {
            return false;
        }
        Sommet s = sommet(idSommet);
        if (s == null) {
            return false;
        }
        for (Service sv : s.getServices()) {
            if (sv.getType() == t) {
                sv.setEtat(e);
                vue.afficherMessage(sv.getNom() + " : " + e + ".");
                return true;
            }
        }
        vue.afficherErreur("Pas de service " + t + " en " + idSommet + ".");
        return false;
    }

    private void demanderEtatService() {
        String id = vue.lireTexte("Sommet du service : ");
        String t = vue.lireTexte("Service [1 SANITAIRES, 2 SALLE_HORS_SAC, 3 POSTE_DE_SECOURS] : ");
        TypeService ts = lireTypeService(t);
        if (ts == null) {
            return;
        }
        Etat e = lireEtat(vue.lireTexte("Nouvel état [O = ouvrir, F = fermer] : "));
        if (e != null) {
            changerEtatService(id, ts, e);
        }
    }

    /**
     * Modifie le temps d'attente d'une remontée.
     * @param id identifiant de la remontée
     * @param t nouveau temps en minutes
     */
    public void modifierTempsAttente(String id, double t) {
        if (!verifierGestionnaire()) {
            return;
        }
        Liaison l = domaineActif.getLiaison(id);
        if (!(l instanceof Remontee)) {
            vue.afficherErreur("Remontée « " + id + " » inconnue (ERR11).");
            return;
        }
        try {
            ((Remontee) l).setTempsAttente(t);
            vue.afficherMessage(String.format(Locale.FRANCE, "Temps d'attente de %s : %.1f min.", id, t));
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage() + " (ERR11).");
        }
    }

    /**
     * Modifie le débit d'une remontée. Une valeur &lt;= 0 est refusée.
     * @param id identifiant de la remontée
     * @param d nouveau débit
     */
    public void modifierDebit(String id, int d) {
        if (!verifierGestionnaire()) {
            return;
        }
        Liaison l = domaineActif.getLiaison(id);
        if (!(l instanceof Remontee)) {
            vue.afficherErreur("Remontée « " + id + " » inconnue (ERR11).");
            return;
        }
        Remontee r = (Remontee) l;
        try {
            r.setDebit(d);
            vue.afficherMessage("Débit de " + id + " : " + d + " skieurs/h.");
        } catch (IllegalArgumentException e) {
            vue.afficherErreur("ERR12 : " + e.getMessage() + ". Débit inchangé : " + r.getDebit() + " skieurs/h.");
        }
    }

    /**
     * Simule la fermeture de liaisons et affiche le rapport avant / après.
     * L'état réel ne change pas.
     * @param ids identifiants des liaisons
     * @return le rapport après fermeture, ou null si un identifiant est inconnu
     */
    public RapportAccessibilite simulerFermeture(List<String> ids) {
        if (!verifierGestionnaire()) {
            return null;
        }
        Set<Liaison> aFermer = liaisons(ids);
        if (aFermer == null) {
            return null;
        }
        AnalyseAccessibilite acc = new AnalyseAccessibilite(domaineActif);
        RapportAccessibilite avant = acc.analyser(new HashSet<>());
        RapportAccessibilite apres = acc.analyser(aFermer);
        vue.afficherRapport(apres, avant);
        return apres;
    }

    /**
     * Valide une simulation : ferme réellement les liaisons.
     * @param ids identifiants des liaisons
     */
    public void validerFermeture(List<String> ids) {
        if (!verifierGestionnaire()) {
            return;
        }
        Set<Liaison> aFermer = liaisons(ids);
        if (aFermer == null) {
            return;
        }
        for (Liaison l : aFermer) {
            l.setEtat(Etat.FERME);
        }
        vue.afficherMessage("Fermeture validée : " + String.join(", ", ids) + ".");
    }

    /**
     * Analyse de saturation d'une zone sans simulation.
     * @param idCible identifiant de sommet ou nom de secteur
     */
    public void analyserSaturation(String idCible) {
        analyserSaturation(idCible, new ArrayList<>());
    }

    /**
     * Analyse de saturation d'une zone, avec comparaison avant / après si des fermetures sont simulées.
     * @param idCible identifiant de sommet ou nom de secteur
     * @param aFermer identifiants des liaisons à fermer en simulation (vide = aucune)
     */
    public void analyserSaturation(String idCible, List<String> aFermer) {
        if (!verifierGestionnaire()) {
            return;
        }
        Set<Sommet> zone = zone(idCible);
        if (zone == null) {
            return;
        }
        for (Sommet s : zone) {
            if (s.isBasStation()) {
                vue.afficherErreur("La zone « " + idCible + " » contient un bas de station (" + s.getIdentifiant()
                        + ") : le flux depuis les bas de station n'a pas de sens, pas de calcul.");
                return;
            }
        }
        Set<Liaison> fermees = liaisons(aFermer);
        if (fermees == null) {
            return;
        }
        RapportSaturation avant = construireRapport(idCible, zone, new FiltreArcs());
        if (fermees.isEmpty()) {
            vue.afficherRapportSaturation(avant);
            return;
        }
        avant.setTitre("AVANT la fermeture simulée");
        RapportSaturation apres = construireRapport(idCible, zone, new FiltreArcs(fermees));
        apres.setTitre("APRÈS la fermeture simulée de " + String.join(", ", aFermer) + " (état réel inchangé)");
        vue.afficherRapportSaturation(avant);
        vue.afficherRapportSaturation(apres);
    }

    private RapportSaturation construireRapport(String idCible, Set<Sommet> zone, FiltreArcs f) {
        AnalyseSaturation a = new AnalyseSaturation(domaineActif, f);
        int flux = a.fluxMax(domaineActif.getBasStation(), zone, f);
        List<Remontee> coupe = a.coupeMinimale();
        Map<Remontee, Double> is = a.indicesSaturation(f);
        Set<Remontee> critiques = a.remonteesCritiques();
        List<Remontee> ordre = new ArrayList<>(a.getPassages().keySet());
        String nomZone = idCible;
        if (domaineActif.getSommet(idCible) != null) {
            nomZone = decrire(domaineActif.getSommet(idCible));
        } else {
            nomZone = "secteur " + idCible;
        }
        RapportSaturation r = new RapportSaturation(nomZone, flux, coupe, is, a.getPassages(), a.getTotalPassages(),
                a.getDebitTotal(), critiques, ordre);
        if (ordre.isEmpty()) {
            r.ajouterMessage("Aucune remontée ouverte dans le domaine : pas d'indice de saturation.");
        } else if (a.getTotalPassages() == 0) {
            r.ajouterMessage("Aucun trajet n'utilise de remontée (N = 0) : pas d'indice de saturation.");
        }
        if (flux == 0) {
            r.ajouterMessage("Flux nul : la zone est inatteignable depuis les bas de station.");
        }
        return r;
    }

    /**
     * Exporte l'état courant. Le fichier d'origine ne peut pas être écrasé.
     * @param chemin fichier de destination
     */
    public void exporterEtat(String chemin) {
        if (!verifierGestionnaire()) {
            return;
        }
        if (chemin.isEmpty()) {
            vue.afficherErreur("Nom de fichier vide (ERR11).");
            return;
        }
        try {
            new SauvegardeEtat().exporter(domaineActif, chemin);
            vue.afficherMessage("État exporté dans " + chemin + ".");
        } catch (IOException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** Recharge le fichier d'origine du domaine actif. */
    public void reinitialiser() {
        if (!verifierGestionnaire()) {
            return;
        }
        String nom = domaineActif.getNom();
        DomaineSkiable ancien = domaineActif;
        if (chargerDomaine(domaineActif.getCheminFichier())) {
            vue.afficherMessage("Domaine « " + nom + " » réinitialisé depuis " + ancien.getCheminFichier() + ".");
        }
    }

    /**
     * Change la borne de l'usager.
     * @param id identifiant du sommet
     */
    public void choisirBorne(String id) {
        Sommet s = sommet(id);
        if (s != null) {
            positionBorne = s;
            vue.afficherMessage("Borne usager placée en " + decrire(s) + ".");
            alerteBorneFaite = false;
            verifierBorne();
        }
    }

    /** Affiche une alerte une seule fois tant que la borne reste isolée. */
    private void verifierBorne() {
        if (positionBorne != null && new AnalyseAccessibilite(domaineActif).estIsole(positionBorne)) {
            if (!alerteBorneFaite) {
                alerteBorneIsolee();
                alerteBorneFaite = true;
            }
        } else {
            alerteBorneFaite = false;
        }
    }

    /** Affiche une alerte prioritaire en indiquant le poste de secours le plus proche. */
    private void alerteBorneIsolee() {
        StringBuilder sb = new StringBuilder("ALERTE BORNE ISOLÉE (ERR7) : aucun arc sortant ouvert depuis "
                + decrire(positionBorne) + ".");
        List<String> postes = new ArrayList<>();
        for (Service s : positionBorne.getServices()) {
            if (s.getType() == TypeService.POSTE_DE_SECOURS && s.estOuvert()) postes.add(s.getNom() + " (ici, " + positionBorne + ")");
        }
        if (postes.isEmpty()) {
            for (Service s : domaineActif.getServices()) {
                if (s.getType() == TypeService.POSTE_DE_SECOURS && s.estOuvert()) {
                    postes.add(s.getNom() + " (" + s.getSommet() + ")");
                }
            }
        }
        sb.append(" Poste de secours : ").append(postes.isEmpty() ? "aucun ouvert" : String.join(", ", postes)).append(".");
        vue.afficherErreur(sb.toString());
    }

    // --- outils ---

    private boolean verifierDomaine() {
        if (domaineActif == null) {
            vue.afficherErreur("Aucun domaine chargé : chargez d'abord un fichier.");
            return false;
        }
        return true;
    }

    private Sommet sommet(String id) {
        Sommet s = domaineActif.getSommet(id);
        if (s == null) {
            vue.afficherErreur("Sommet « " + id + " » inconnu dans le domaine « " + domaineActif.getNom() + " » (ERR11).");
        }
        return s;
    }

    private String lireSommetOuBorne(String quoi) {
        String s = vue.lireTexte(quoi + " (identifiant, vide = borne " + (positionBorne == null ? "-" : positionBorne) + ") : ");
        if (s.isEmpty() && positionBorne != null) {
            return positionBorne.getIdentifiant();
        }
        return s;
    }

    private Set<Liaison> liaisons(List<String> ids) {
        Set<Liaison> res = new LinkedHashSet<>();
        for (String id : ids) {
            Liaison l = domaineActif.getLiaison(id);
            if (l == null) {
                vue.afficherErreur("Liaison « " + id + " » inconnue (ERR11).");
                return null;
            }
            res.add(l);
        }
        return res;
    }

    private Set<Sommet> zone(String id) {
        if (domaineActif.getSommet(id) != null) {
            Set<Sommet> z = new LinkedHashSet<>();
            z.add(domaineActif.getSommet(id));
            return z;
        }
        for (Secteur s : domaineActif.getSecteurs()) {
            if (s.getNom().equalsIgnoreCase(id)) {
                return new LinkedHashSet<>(s.getSommets());
            }
        }
        vue.afficherErreur("Zone « " + id + " » inconnue : ni sommet ni secteur (ERR11).");
        return null;
    }

    private List<String> lireListe(String texte) {
        List<String> res = new ArrayList<>();
        String t = texte.replace(";", ",").replace(" ", ",");
        for (String s : t.split(",")) {
            if (!s.trim().isEmpty()) {
                res.add(s.trim());
            }
        }
        return res;
    }

    private TypeService lireTypeService(String t) {
        switch (t) {
            case "1": return TypeService.SANITAIRES;
            case "2": return TypeService.SALLE_HORS_SAC;
            case "3": return TypeService.POSTE_DE_SECOURS;
            default:
                vue.afficherErreur("Type de service « " + t + " » invalide (ERR11).");
                return null;
        }
    }

    private Etat lireEtat(String e) {
        if (e.equalsIgnoreCase("O")) return Etat.OUVERT;
        if (e.equalsIgnoreCase("F")) return Etat.FERME;
        vue.afficherErreur("État « " + e + " » invalide : O ou F attendu (ERR11).");
        return null;
    }

    private String decrire(Sommet s) {
        return s == null ? "-" : s.getIdentifiant() + " " + s.getNom() + " (" + s.getAltitude() + " m)";
    }

    private List<String> entete(String profil) {
        List<String> l = new ArrayList<>();
        l.add("SNOWRIDE - SYSTÈME DE GESTION & NAVIGATION SKI");
        if (domaineActif == null) {
            l.add("Domaine actif : aucun");
        } else {
            l.add("Domaine actif : " + domaineActif.getNom() + " (" + domaineActif.nbSommets() + " sommets | "
                    + domaineActif.getPistes().size() + " pistes | " + domaineActif.getRemontees().size() + " remontées)");
            l.add("État temps réel : " + domaineActif.nbPistesOuvertes() + "/" + domaineActif.getPistes().size()
                    + " pistes ouvertes | " + domaineActif.nbRemonteesOuvertes() + "/" + domaineActif.getRemontees().size()
                    + " remontées | débit ouvert " + domaineActif.debitTotalOuvert() + " skieurs/h");
        }
        l.add("[" + profil + "]");
        return l;
    }

    // --- accesseurs ---

    /**
     * Renvoie le domaine actif, ou null.
     * @return le domaine actif, ou null
     */
    public DomaineSkiable getDomaineActif() { return domaineActif; }
    /**
     * Renvoie les domaines chargés, par nom.
     * @return les domaines chargés, par nom
     */
    public Map<String, DomaineSkiable> getDomaines() { return domaines; }
    /**
     * Renvoie la position de la borne de l'usager.
     * @return la position de la borne de l'usager
     */
    public Sommet getPositionBorne() { return positionBorne; }
    /**
     * Renvoie vrai si la session gestionnaire est ouverte.
     * @return vrai si la session gestionnaire est ouverte
     */
    public boolean isModeGestionnaire() { return modeGestionnaire; }
    /**
     * Renvoie les critères courants de l'usager.
     * @return les critères courants de l'usager
     */
    public Criteres getCriteres() { return criteres; }
    /**
     * Modifie : nouveaux critères de l'usager.
     * @param c nouveaux critères de l'usager
     */
    public void setCriteres(Criteres c) { this.criteres = c; }
    /**
     * Modifie : nouvelle vue.
     * @param v nouvelle vue
     */
    public void setVue(Vue v) { this.vue = v; }
}
