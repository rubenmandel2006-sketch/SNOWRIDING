package view;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import model.Arc;
import model.CritereOptimisation;
import model.Criteres;
import model.DomaineSkiable;
import model.Itineraire;
import model.Liaison;
import model.NiveauPiste;
import model.Parcours;
import model.Piste;
import model.RapportAccessibilite;
import model.RapportSaturation;
import model.Remontee;
import model.Service;
import model.Sommet;
import model.Trajet;
import model.TypeObjectif;
import model.TypePiste;
import model.TypeRemontee;

/**
 * Interface console du programme. Toutes les saisies utilisateur sont sécurisées :
 * si une saisie est invalide, un message s'affiche et on redemande.
 */
public class VueConsole implements Vue {
    private static final String BARRE = "=".repeat(78);
    private final Scanner scanner;
    private final PrintStream out;
    private final boolean echo;
    private boolean finEntree = false;

    /** Crée la vue sur l'entrée et la sortie standard, en UTF-8. */
    public VueConsole() {
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        this.out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        // quand l'entrée est redirigée (scénarios de test), on réécrit la saisie pour que la sortie soit lisible
        this.echo = System.console() == null;
    }

    @Override
    public void afficherMenu(List<String> titre, List<String> options) {
        out.println();
        out.println(BARRE);
        for (String t : titre) {
            out.println("  " + t);
        }
        out.println(BARRE);
        for (String o : options) {
            out.println("  " + o);
        }
        out.println(BARRE);
    }

    @Override
    public int lireChoix() {
        while (true) {
            String s = lireTexte("Votre choix : ");
            if (finEntree) {
                return 0;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                afficherErreur("Choix invalide « " + s + " » : entrez le numéro d'une option (ERR11).");
            }
        }
    }

    @Override
    public String lireTexte(String invite) {
        out.print(invite);
        if (finEntree) {
            out.println();
            return "";
        }
        try {
            String s = scanner.nextLine().trim();
            if (echo) {
                out.println(s);
            }
            return s;
        } catch (NoSuchElementException | IllegalStateException e) {
            finEntree = true;
            out.println();
            out.println("[Fin des saisies]");
            return "";
        }
    }

    @Override
    public Criteres saisirCriteres() {
        out.println("--- Paramétrer mes critères (UC6) ---");
        Criteres c = Criteres.parDefaut();
        NiveauPiste n = lireNiveau("Votre niveau [1 VERTE, 2 BLEUE, 3 ROUGE, 4 NOIRE] : ", false);
        if (n == null) return null;
        c.setNiveauUsager(n);
        n = lireNiveau("Niveau maximum autorisé [1 VERTE, 2 BLEUE, 3 ROUGE, 4 NOIRE] : ", false);
        if (n == null) return null;
        c.setNiveauMax(n);
        if (!finEntree) {
            c.setNiveauPrefere(lireNiveau("Niveau préféré [0 aucun, 1 VERTE, 2 BLEUE, 3 ROUGE, 4 NOIRE] : ", true));
        }
        if (!lireTypesRemontee("Types de remontée à EXCLURE (ex. TELESKI,TAPIS ; vide = aucun) : ", c.getTypesRemonteeExclus())) return null;
        if (!lireTypesPiste("Types de piste à EXCLURE (ex. BOSSES ; vide = aucun) : ", c.getTypesPisteExclus())) return null;
        if (!lireTypesPiste("Types de piste à ÉVITER, malus x1,5 (vide = aucun) : ", c.getTypesPisteEvites())) return null;
        if (!lireTypesRemontee("Types de remontée à ÉVITER, malus x1,5 (vide = aucun) : ", c.getTypesRemonteeEvites())) return null;
        while (!finEntree) {
            String s = lireTexte("Critère à optimiser [1 DUREE, 2 DISTANCE, 3 NB_REMONTEES] : ");
            if (s.equals("1") || s.isEmpty()) { c.setCritereOptimisation(CritereOptimisation.DUREE); return c; }
            if (s.equals("2")) { c.setCritereOptimisation(CritereOptimisation.DISTANCE); return c; }
            if (s.equals("3")) { c.setCritereOptimisation(CritereOptimisation.NB_REMONTEES); return c; }
            afficherErreur("Saisie invalide « " + s + " » (ERR11).");
        }
        return null;
    }

    private NiveauPiste lireNiveau(String invite, boolean aucunPossible) {
        while (!finEntree) {
            String s = lireTexte(invite);
            switch (s) {
                case "0": if (aucunPossible) return null; break;
                case "1": return NiveauPiste.VERTE;
                case "2": return NiveauPiste.BLEUE;
                case "3": return NiveauPiste.ROUGE;
                case "4": return NiveauPiste.NOIRE;
                default:
                    if (s.isEmpty() && aucunPossible) return null;
            }
            afficherErreur("Saisie invalide « " + s + " » (ERR11).");
        }
        return null;
    }

    private boolean lireTypesPiste(String invite, Set<TypePiste> cible) {
        while (!finEntree) {
            String s = lireTexte(invite);
            cible.clear();
            boolean ok = true;
            for (String t : decouper(s)) {
                try {
                    cible.add(TypePiste.valueOf(t.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    afficherErreur("Type de piste « " + t + " » inconnu (ERR11).");
                    ok = false;
                }
            }
            if (ok) return true;
        }
        return false;
    }

    private boolean lireTypesRemontee(String invite, Set<TypeRemontee> cible) {
        while (!finEntree) {
            String s = lireTexte(invite);
            cible.clear();
            boolean ok = true;
            for (String t : decouper(s)) {
                try {
                    cible.add(TypeRemontee.valueOf(t.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    afficherErreur("Type de remontée « " + t + " » inconnu (ERR11).");
                    ok = false;
                }
            }
            if (ok) return true;
        }
        return false;
    }

    @Override
    public void afficherConsultation(DomaineSkiable d, List<Liaison> liaisons, List<Service> services) {
        List<Piste> pistes = new ArrayList<>();
        List<Remontee> remontees = new ArrayList<>();
        for (Liaison l : liaisons) {
            if (l instanceof Piste) pistes.add((Piste) l);
            else remontees.add((Remontee) l);
        }
        out.println();
        out.println("=== Consultation du domaine « " + d.getNom() + " » (UC4) ===");
        out.println("Pistes (" + pistes.size() + ") :");
        out.println(String.format("  %-5s %-22s %-8s %-8s %-14s %7s %6s %-6s %-7s", "Id", "Nom", "Secteur", "Niveau",
                "Type", "Long.", "Durée", "Damée", "État"));
        for (Piste p : pistes) {
            out.println(String.format(Locale.FRANCE, "  %-5s %-22s %-8s %-8s %-14s %5.0f m %6.1f %-6s %-7s",
                    p.getIdentifiant(), coupe(p.getNom(), 22), coupe(p.getSecteur().getNom(), 8), p.getNiveau(), p.getType(),
                    p.getLongueur(), p.getDureeNominale(), p.isDamee() ? "oui" : "non", p.getEtat()));
        }
        out.println("Remontées (" + remontees.size() + ") :");
        out.println(String.format("  %-5s %-24s %-8s %-12s %6s %7s %-9s %-7s %s", "Id", "Nom", "Secteur", "Type",
                "Montée", "Attente", "Descente", "État", "Débit"));
        for (Remontee r : remontees) {
            out.println(String.format(Locale.FRANCE, "  %-5s %-24s %-8s %-12s %6.1f %7.1f %-9s %-7s %d skieurs/h",
                    r.getIdentifiant(), coupe(r.getNom(), 24), coupe(r.getSecteur().getNom(), 8), r.getType(),
                    r.getDureeMontee(), r.getTempsAttente(), r.isDescenteAutorisee() ? "oui" : "non", r.getEtat(),
                    r.getDebit()));
        }
        out.println("Services (" + services.size() + ") :");
        for (Service s : services) {
            out.println("  " + s.getSommet().getIdentifiant() + "  " + s.getType() + "  " + s.getNom() + "  " + s.getEtat());
        }
        out.println(String.format("Statistiques : %d/%d pistes ouvertes | %d/%d remontées ouvertes | débit ouvert %d skieurs/h",
                d.nbPistesOuvertes(), d.getPistes().size(), d.nbRemonteesOuvertes(), d.getRemontees().size(),
                d.debitTotalOuvert()));
    }

    @Override
    public void afficherItineraire(Itineraire it) {
        out.println();
        out.println("=== Itinéraire " + nomSommet(it.getDepart()) + " -> " + nomSommet(it.getArrivee()) + " ===");
        out.println("Critères : " + it.getCriteres());
        afficherFeuilleDeRoute(it);
    }

    @Override
    public void afficherParcours(Parcours p) {
        out.println();
        out.println("=== Parcours de glisse depuis " + nomSommet(p.getDepart()) + " ===");
        out.println("Critères : " + p.getCriteres());
        afficherFeuilleDeRoute(p);
        String unite = p.getTypeObjectif() == TypeObjectif.DISTANCE ? "m"
                : (p.getTypeObjectif() == TypeObjectif.NB_DESCENTES ? "descente(s)" : "min");
        out.println(String.format(Locale.FRANCE, "Objectif : %.0f %s (%s) | obtenu %.1f %s | écart %.1f | fin en %s%s",
                p.getValeurObjectif(), unite, p.getTypeObjectif(), p.valeurObtenue(), unite, p.ecartObjectif(),
                p.getFin().getIdentifiant(), p.isAvecRetour() ? " (retour demandé)" : ""));
    }

    private void afficherFeuilleDeRoute(Trajet t) {
        if (t.getArcs().isEmpty()) {
            out.println("  Vous êtes déjà sur place (0 min).");
            return;
        }
        out.println(String.format("  %-3s %-5s %-24s %-22s %7s %7s", "N°", "Arc", "Nom", "Type", "Durée", "Cumul"));
        double cumul = 0;
        for (int i = 0; i < t.getArcs().size(); i++) {
            Arc a = t.getArcs().get(i);
            double du = t.getDurees().get(i);
            cumul += du;
            out.println(String.format(Locale.FRANCE, "  %-3d %-5s %-24s %-22s %7.1f %7.1f", i + 1, a.getIdentifiant(),
                    coupe(a.getLiaison().getNom(), 24), typeArc(a), du, cumul));
        }
        out.println(String.format(Locale.FRANCE, "  Total : %.1f min | %.0f m | %d remontée(s) | %d descente(s)",
                t.getDureeTotale(), t.getDistanceTotale(), t.getNbRemontees(), t.getNbDescentes()));
        for (String a : t.getAvertissements()) {
            out.println("  ! Avertissement : " + a);
        }
    }

    @Override
    public void afficherRapport(RapportAccessibilite r, RapportAccessibilite avant) {
        out.println();
        List<String> f = new ArrayList<>();
        for (Liaison l : r.getLiaisonsFermees()) f.add(l.getIdentifiant());
        out.println("=== Rapport d'accessibilité (P5)" + (f.isEmpty() ? " - état actuel" : " - fermeture simulée de " + String.join(", ", f)) + " ===");
        out.println("  1) Sommets inatteignables depuis les bas de station : " + liste(r.getInatteignables()));
        out.println("  2) Culs-de-sac (pas de retour au bas de station)    : " + liste(r.getCulsDeSac()));
        out.print("  3) Graphe fortement connexe                         : " + (r.isFortementConnexe() ? "OUI" : "NON"));
        if (!r.isFortementConnexe()) {
            List<String> zones = new ArrayList<>();
            for (Set<Sommet> z : r.getZones()) zones.add(ids(z));
            out.print(" - zones : " + String.join(" ", zones));
        }
        out.println();
        out.println("  4) Sommets bloquants pour un débutant               : " + liste(r.getBloquesDebutants()));
        if (!r.getArcsAFermer().isEmpty()) {
            List<String> a = new ArrayList<>();
            for (Arc arc : r.getArcsAFermer()) a.add(arc.getIdentifiant() + " (" + arc.getLiaison().getNom() + ")");
            out.println("  ! ERR10 : skieurs piégés possibles. Liaisons amont à fermer : " + String.join(", ", a));
        }
        if (avant != null) {
            Set<Sommet> nouveaux = r.nouveauxProblemes(avant);
            out.println("  Nouvelles anomalies par rapport à avant : " + liste(nouveaux));
        }
    }

    @Override
    public void afficherRapportSaturation(RapportSaturation r) {
        out.println();
        out.println("=== Rapport de saturation (UC7) - zone " + r.getZone() + " ===");
        if (!r.getTitre().isEmpty()) {
            out.println("--- " + r.getTitre() + " ---");
        }
        out.println("Flux maximal depuis les bas de station : " + r.getFluxMax() + " skieurs/h");
        List<String> c = new ArrayList<>();
        for (Remontee x : r.getCoupeMinimale()) c.add(x.getIdentifiant() + " (" + x.getNom() + ", " + x.getDebit() + " skieurs/h)");
        out.println("Coupe minimale : " + (c.isEmpty() ? "aucune" : String.join(", ", c)));
        if (!r.getIndices().isEmpty()) {
            out.println("Indices de saturation IS = (nR / N) / (dR / D), N = " + r.getTotalPassages()
                    + " passages, D = " + r.getDebitTotal() + " skieurs/h :");
            out.println(String.format("  %-7s %4s %10s %7s %9s %6s  %s", "Remont.", "nR", "nR/N", "Débit", "dR/D", "IS", "Niveau"));
            for (Remontee x : r.getIndices().keySet()) {
                int n = r.getPassages().get(x);
                out.println(String.format(Locale.FRANCE, "  %-7s %4d %8.1f %% %7d %8.1f %% %6.2f  %s", x.getIdentifiant(), n,
                        100.0 * n / r.getTotalPassages(), x.getDebit(), 100.0 * x.getDebit() / r.getDebitTotal(),
                        r.getIndices().get(x), r.niveau(x)));
            }
        }
        List<String> cr = new ArrayList<>();
        for (Remontee x : r.getCritiques()) cr.add(x.getIdentifiant());
        out.println("Remontées critiques : " + (cr.isEmpty() ? "aucune" : String.join(", ", cr)));
        out.println("Goulots d'étranglement (au moins un indicateur, H26) :");
        if (r.getGoulots().isEmpty()) {
            out.println("  aucun");
        }
        for (Remontee g : r.getGoulots()) {
            out.println("  - " + g.getIdentifiant() + " " + g.getNom() + " : " + String.join(" ; ", r.raisons(g)));
        }
        for (String m : r.getMessages()) {
            out.println("  ! " + m);
        }
    }

    @Override
    public void afficherMessage(String m) {
        out.println(m);
    }

    @Override
    public void afficherErreur(String m) {
        out.println("[!] " + m);
    }

    // --- outils d'affichage ---

    private String typeArc(Arc a) {
        if (a.estPiste()) {
            Piste p = (Piste) a.getLiaison();
            return "piste " + p.getNiveau() + " " + p.getType();
        }
        Remontee r = (Remontee) a.getLiaison();
        return (a.isRedescente() ? "redescente " : "") + r.getType();
    }

    private String nomSommet(Sommet s) {
        return s.getIdentifiant() + " (" + s.getNom() + ")";
    }

    private String liste(Collection<Sommet> s) {
        if (s.isEmpty()) return "aucun";
        List<String> l = new ArrayList<>();
        for (Sommet x : s) l.add(x.getIdentifiant() + " " + x.getNom());
        return String.join(", ", l);
    }

    private String ids(Collection<Sommet> s) {
        List<String> l = new ArrayList<>();
        for (Sommet x : s) l.add(x.getIdentifiant());
        return "{" + String.join(", ", l) + "}";
    }

    /** Découpe une saisie du type « TELESKI, TAPIS » en mots (séparateurs : virgule, point-virgule, espace). */
    private List<String> decouper(String s) {
        List<String> mots = new ArrayList<>();
        String texte = s.replace(";", ",").replace(" ", ",");
        for (String m : texte.split(",")) {
            if (!m.trim().isEmpty()) {
                mots.add(m.trim());
            }
        }
        return mots;
    }

    private String coupe(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + ".";
    }
}
