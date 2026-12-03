package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le graphe G = (S, A) d'un domaine chargé depuis un fichier.
 * Chaque sommet stocke directement ses listes d'arcs entrants et sortants.
 */
public class DomaineSkiable {
    private final String nom;
    private String cheminFichier;
    private final Map<String, Secteur> secteurs = new LinkedHashMap<>();
    private final Map<String, Sommet> sommets = new LinkedHashMap<>();
    private final Map<String, Liaison> liaisons = new LinkedHashMap<>();
    private final List<Arc> arcs = new ArrayList<>();

    /**
     * Crée un domaine vide.
     * @param nom nom du domaine
     */
    public DomaineSkiable(String nom) {
        this.nom = nom;
    }

    /**
     * Ajoute un secteur.
     * @param s le secteur
     */
    public void ajouterSecteur(Secteur s) {
        secteurs.put(s.getNom(), s);
    }

    /**
     * Ajoute un sommet et le range dans son secteur.
     * @param s le sommet
     */
    public void ajouterSommet(Sommet s) {
        sommets.put(s.getIdentifiant(), s);
        if (s.getSecteur() != null) {
            s.getSecteur().ajouterSommet(s);
        }
    }

    /**
     * Ajoute une liaison et crée son arc principal dans les listes d'adjacence.
     * L'arc de redescente est créé par {@link #creerArcsRedescente()} pour garder l'ordre
     * d'abord les pistes, puis les remontées, puis les redescentes.
     * @param l la piste ou la remontée
     */
    public void ajouterLiaison(Liaison l) {
        liaisons.put(l.getIdentifiant(), l);
        ajouterArc(new Arc(l, l.getDepart(), l.getArrivee(), false));
    }

    /**
     * Crée l'arc de redescente de chaque remontée à descente autorisée.
     * Appelée une fois, à la fin du chargement.
     */
    public void creerArcsRedescente() {
        for (Liaison l : liaisons.values()) {
            if (l instanceof Remontee && ((Remontee) l).isDescenteAutorisee()) {
                ajouterArc(new Arc(l, l.getArrivee(), l.getDepart(), true));
            }
        }
    }

    private void ajouterArc(Arc a) {
        arcs.add(a);
        a.getOrigine().ajouterArcSortant(a);
        a.getExtremite().ajouterArcEntrant(a);
    }

    /**
     * Cherche un sommet par son identifiant.
     * @param id identifiant (ex. S1)
     * @return le sommet, ou null s'il n'existe pas
     */
    public Sommet getSommet(String id) {
        return sommets.get(id);
    }

    /**
     * Cherche une liaison par son identifiant.
     * @param id identifiant (ex. P7, R1)
     * @return la liaison, ou null
     */
    public Liaison getLiaison(String id) {
        return liaisons.get(id);
    }

    /**
     * Cherche un secteur par son nom.
     * @param nomSecteur nom du secteur
     * @return le secteur, ou null
     */
    public Secteur getSecteur(String nomSecteur) {
        return secteurs.get(nomSecteur);
    }

    /**
     * Renvoie les sommets marqués bas de station.
     * @return les sommets marqués bas de station
     */
    public List<Sommet> getBasStation() {
        List<Sommet> res = new ArrayList<>();
        for (Sommet s : sommets.values()) {
            if (s.isBasStation()) {
                res.add(s);
            }
        }
        return res;
    }

    /**
     * Renvoie les pistes, dans l'ordre du fichier.
     * @return les pistes, dans l'ordre du fichier
     */
    public List<Piste> getPistes() {
        List<Piste> res = new ArrayList<>();
        for (Liaison l : liaisons.values()) {
            if (l instanceof Piste) {
                res.add((Piste) l);
            }
        }
        return res;
    }

    /**
     * Renvoie les remontées, dans l'ordre du fichier.
     * @return les remontées, dans l'ordre du fichier
     */
    public List<Remontee> getRemontees() {
        List<Remontee> res = new ArrayList<>();
        for (Liaison l : liaisons.values()) {
            if (l instanceof Remontee) {
                res.add((Remontee) l);
            }
        }
        return res;
    }

    /**
     * Renvoie tous les services du domaine.
     * @return tous les services du domaine
     */
    public List<Service> getServices() {
        List<Service> res = new ArrayList<>();
        for (Sommet s : sommets.values()) {
            res.addAll(s.getServices());
        }
        return res;
    }

    /**
     * Consultation filtrée des liaisons. Un filtre null n'est pas appliqué.
     * @param secteur nom du secteur, ou null
     * @param niveau niveau des pistes, ou null (les remontées sont alors exclues)
     * @param type nom d'un TypePiste ou d'un TypeRemontee, ou null
     * @param etat état, ou null
     * @return les liaisons qui passent tous les filtres
     */
    public List<Liaison> consulter(String secteur, NiveauPiste niveau, String type, Etat etat) {
        List<Liaison> res = new ArrayList<>();
        for (Liaison l : liaisons.values()) {
            if (secteur != null && !l.getSecteur().getNom().equalsIgnoreCase(secteur)) {
                continue;
            }
            if (etat != null && l.getEtat() != etat) {
                continue;
            }
            if (niveau != null && (!(l instanceof Piste) || ((Piste) l).getNiveau() != niveau)) {
                continue;
            }
            if (type != null) {
                String t = (l instanceof Piste) ? ((Piste) l).getType().name() : ((Remontee) l).getType().name();
                if (!t.equalsIgnoreCase(type)) {
                    continue;
                }
            }
            res.add(l);
        }
        return res;
    }

    /**
     * Services filtrés par secteur et par état.
     * @param secteur nom du secteur, ou null
     * @param etat état, ou null
     * @return les services retenus
     */
    public List<Service> consulterServices(String secteur, Etat etat) {
        List<Service> res = new ArrayList<>();
        for (Service s : getServices()) {
            if (secteur != null && !s.getSommet().getSecteur().getNom().equalsIgnoreCase(secteur)) {
                continue;
            }
            if (etat != null && s.getEtat() != etat) {
                continue;
            }
            res.add(s);
        }
        return res;
    }

    /**
     * Renvoie le nombre de pistes ouvertes.
     * @return le nombre de pistes ouvertes
     */
    public int nbPistesOuvertes() {
        int n = 0;
        for (Piste p : getPistes()) {
            if (p.estOuverte()) {
                n++;
            }
        }
        return n;
    }

    /**
     * Renvoie le nombre de remontées ouvertes.
     * @return le nombre de remontées ouvertes
     */
    public int nbRemonteesOuvertes() {
        int n = 0;
        for (Remontee r : getRemontees()) {
            if (r.estOuverte()) {
                n++;
            }
        }
        return n;
    }

    /**
     * Renvoie la somme des débits des remontées ouvertes (skieurs par heure).
     * @return la somme des débits des remontées ouvertes (skieurs par heure)
     */
    public int debitTotalOuvert() {
        int d = 0;
        for (Remontee r : getRemontees()) {
            if (r.estOuverte()) {
                d += r.getDebit();
            }
        }
        return d;
    }

    /**
     * Renvoie le nombre de sommets n.
     * @return le nombre de sommets n
     */
    public int nbSommets() {
        return sommets.size();
    }

    /**
     * Renvoie le nombre d'arcs m (redescentes comprises).
     * @return le nombre d'arcs m (redescentes comprises)
     */
    public int nbArcs() {
        return arcs.size();
    }

    /**
     * Renvoie le nombre de liaisons (pistes et remontées).
     * @return le nombre de liaisons (pistes et remontées)
     */
    public int nbLiaisons() {
        return liaisons.size();
    }

    /**
     * Renvoie le nom du domaine.
     * @return le nom du domaine
     */
    public String getNom() {
        return nom;
    }

    /**
     * Renvoie le chemin du fichier d'origine.
     * @return le chemin du fichier d'origine
     */
    public String getCheminFichier() {
        return cheminFichier;
    }

    /**
     * Mémorise le fichier d'origine (utile pour la réinitialisation).
     * @param cheminFichier chemin du fichier
     */
    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    /**
     * Renvoie les secteurs dans l'ordre du fichier.
     * @return les secteurs dans l'ordre du fichier
     */
    public List<Secteur> getSecteurs() {
        return new ArrayList<>(secteurs.values());
    }

    /**
     * Renvoie les sommets dans l'ordre du fichier.
     * @return les sommets dans l'ordre du fichier
     */
    public List<Sommet> getSommets() {
        return new ArrayList<>(sommets.values());
    }

    /**
     * Renvoie les liaisons dans l'ordre du fichier.
     * @return les liaisons dans l'ordre du fichier
     */
    public List<Liaison> getLiaisons() {
        return new ArrayList<>(liaisons.values());
    }

    /**
     * Renvoie tous les arcs : pistes, remontées, puis redescentes.
     * @return tous les arcs : pistes, remontées, puis redescentes
     */
    public List<Arc> getArcs() {
        return arcs;
    }
}
