package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Résultat de l'analyse de saturation : débit max, coupe minimale, indices de saturation,
 * remontées critiques et liste des goulots d'étranglement.
 */
public class RapportSaturation {
    /** Seuil de l'IS à partir duquel une remontée est un goulot potentiel. */
    public static final double SEUIL_GOULOT = 1.2;

    private final String zone;
    private final int fluxMax;
    private final List<Remontee> coupeMinimale;
    private final Map<Remontee, Double> indices;
    private final Map<Remontee, Integer> passages;
    private final int totalPassages;
    private final int debitTotal;
    private final Set<Remontee> critiques;
    private final Set<Remontee> goulots = new LinkedHashSet<>();
    private String titre = "";
    private final List<String> messages = new ArrayList<>();

    /**
     * Crée le rapport et calcule la liste des goulots (au moins un des trois indicateurs).
     * @param zone description de la zone étudiée
     * @param fluxMax flux maximal en skieurs par heure
     * @param coupeMinimale remontées de la coupe minimale
     * @param indices IS de chaque remontée ouverte (vide si N = 0)
     * @param passages nR de chaque remontée ouverte
     * @param totalPassages N
     * @param debitTotal D
     * @param critiques remontées critiques
     * @param ordre remontées dans l'ordre du fichier (pour l'affichage)
     */
    public RapportSaturation(String zone, int fluxMax, List<Remontee> coupeMinimale, Map<Remontee, Double> indices,
                             Map<Remontee, Integer> passages, int totalPassages, int debitTotal,
                             Set<Remontee> critiques, List<Remontee> ordre) {
        this.zone = zone;
        this.fluxMax = fluxMax;
        this.coupeMinimale = coupeMinimale;
        this.indices = new LinkedHashMap<>(indices);
        this.passages = new LinkedHashMap<>(passages);
        this.totalPassages = totalPassages;
        this.debitTotal = debitTotal;
        this.critiques = critiques;
        for (Remontee r : ordre) {
            if (!raisons(r).isEmpty()) {
                goulots.add(r);
            }
        }
    }

    /**
     * Niveau d'une remontée selon son IS.
     * @param r la remontée
     * @return « normal », « à surveiller », « goulot potentiel », ou « - » sans indice
     */
    public String niveau(Remontee r) {
        Double is = indices.get(r);
        if (is == null) {
            return "-";
        }
        if (is < 1.0) {
            return "normal";
        }
        if (is < SEUIL_GOULOT) {
            return "à surveiller";
        }
        return "goulot potentiel";
    }

    /**
     * Raisons pour lesquelles une remontée est un goulot (vide si ce n'en est pas un).
     * @param r la remontée
     * @return la liste des indicateurs qui la signalent
     */
    public List<String> raisons(Remontee r) {
        List<String> res = new ArrayList<>();
        if (coupeMinimale.contains(r)) {
            res.add("dans la coupe minimale (limite le flux vers la zone)");
        }
        Double is = indices.get(r);
        if (is != null && is >= SEUIL_GOULOT) {
            res.add(String.format(Locale.FRANCE, "IS = %.2f >= 1,2", is));
        }
        if (critiques.contains(r)) {
            res.add("critique (sa fermeture seule rend des sommets inatteignables)");
        }
        return res;
    }

    /**
     * Ajoute un message à afficher avec le rapport (ex. « aucune remontée »).
     * @param m le message
     */
    public void ajouterMessage(String m) {
        messages.add(m);
    }

    /**
     * Modifie : titre du rapport (ex. « Avant fermeture »).
     * @param t titre du rapport (ex. « Avant fermeture »)
     */
    public void setTitre(String t) { this.titre = t; }
    /**
     * Renvoie le titre.
     * @return le titre
     */
    public String getTitre() { return titre; }
    /**
     * Renvoie les messages.
     * @return les messages
     */
    public List<String> getMessages() { return messages; }
    /**
     * Renvoie les goulots dans l'ordre du fichier.
     * @return les goulots dans l'ordre du fichier
     */
    public Set<Remontee> getGoulots() { return goulots; }
    /**
     * Renvoie la zone étudiée.
     * @return la zone étudiée
     */
    public String getZone() { return zone; }
    /**
     * Renvoie le flux maximal.
     * @return le flux maximal
     */
    public int getFluxMax() { return fluxMax; }
    /**
     * Renvoie la coupe minimale.
     * @return la coupe minimale
     */
    public List<Remontee> getCoupeMinimale() { return coupeMinimale; }
    /**
     * Renvoie les indices de saturation.
     * @return les indices de saturation
     */
    public Map<Remontee, Double> getIndices() { return indices; }
    /**
     * Renvoie les nR.
     * @return les nR
     */
    public Map<Remontee, Integer> getPassages() { return passages; }
    /**
     * Renvoie N.
     * @return N
     */
    public int getTotalPassages() { return totalPassages; }
    /**
     * Renvoie D.
     * @return D
     */
    public int getDebitTotal() { return debitTotal; }
    /**
     * Renvoie les remontées critiques.
     * @return les remontées critiques
     */
    public Set<Remontee> getCritiques() { return critiques; }
}
