import controller.Controleur;
import java.util.ArrayList;
import java.util.List;
import view.VueConsole;
import view.VueGraphique;

/**
 * Point d'entrée de SnowRide : crée la vue et le contrôleur, puis lance le programme.
 * Lancement en console : java Main [fichiers...]
 * Lancement en interface graphique : java Main --gui [fichiers...]
 */
public class Main {

    /** Constructeur par défaut. */
    public Main() {
    }
    /**
     * Lance SnowRide.
     * @param args « --gui » pour l'interface graphique, puis des fichiers de domaine à charger au démarrage
     */
    public static void main(String[] args) {
        boolean gui = false;
        List<String> fichiers = new ArrayList<>();
        for (String a : args) {
            if (a.equals("--gui")) gui = true;
            else fichiers.add(a);
        }
        if (gui) {
            VueGraphique vue = new VueGraphique();
            Controleur c = new Controleur(vue);
            vue.setControleur(c);
            if (fichiers.isEmpty()) fichiers.add("donnees/domaine_fictif.txt");
            for (String f : fichiers) c.chargerDomaine(f);
            vue.afficher();
        } else {
            VueConsole vue = new VueConsole();
            Controleur c = new Controleur(vue);
            for (String f : fichiers) c.chargerDomaine(f);
            c.demarrer();
        }
    }
}
