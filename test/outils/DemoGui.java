package outils;

import controller.Controleur;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import model.Etat;
import model.NiveauPiste;
import view.VueGraphique;

/**
 * Démonstration automatique de la GUI pour TF-09 (refaire TF-01 et TF-03 depuis la carte).
 * À lancer avec un écran (ou Xvfb) : elle écrit tests/resultats/TF-09.txt et des captures PNG.
 */
public class DemoGui {

    private static void capture(VueGraphique v, String fichier) throws Exception {
        v.getFenetre().repaint(); // redessine aussi les listes déroulantes avant la capture
        Thread.sleep(700);
        Rectangle r = v.getFenetre().getBounds();
        BufferedImage img = new Robot().createScreenCapture(r);
        new File(fichier).getParentFile().mkdirs();
        ImageIO.write(img, "png", new File(fichier));
    }

    private static void pause() throws Exception {
        Thread.sleep(400); // laisse le temps à la fenêtre de se redessiner
    }

    /**
     * Lance la démonstration.
     * @param args non utilisé
     * @throws Exception si l'écran n'est pas disponible
     */
    public static void main(String[] args) throws Exception {
        VueGraphique v = new VueGraphique();
        Controleur c = new Controleur(v);
        v.setControleur(c);
        c.chargerDomaine("donnees/domaine_2alpes.txt");
        c.chargerDomaine("donnees/domaine_fictif.txt");
        v.getFenetre().setLocation(0, 0);
        v.afficher();
        Thread.sleep(1500);
        List<String> bilan = new ArrayList<>();
        // Partie 1 = TF-01 depuis la carte : S1 -> S8, skieur bleu
        v.rechercher("S1", "S8", NiveauPiste.BLEUE, NiveauPiste.BLEUE);
        pause();
        boolean tf01 = v.getTexte().contains("Total : 24,0 min | 5300 m | 1 remontée(s) | 2 descente(s)")
                && v.nbArcsSurlignes() == 3;
        bilan.add("TF-01 depuis la carte : itinéraire surligné (" + v.nbArcsSurlignes() + " arcs), total 24,0 min -> " + (tf01 ? "OK" : "KO"));
        capture(v, "tests/resultats/captures/Figure_GUI_TF-09a_itineraire.png");
        // Partie 2 = TF-03 depuis la carte : connexion gestionnaire puis clic sur R3
        c.connecterGestionnaire(Controleur.MOT_DE_PASSE);
        v.majMode();
        pause();
        Point p = v.pointDeArc("R3");
        MouseEvent clic = new MouseEvent(v.getCarte(), MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, p.x, p.y, 1, false);
        v.getCarte().dispatchEvent(clic);
        pause();
        boolean r3 = v.etatDe("R3") == Etat.FERME && v.couleurSommet("S7").equals("rouge");
        bilan.add("Clic gestionnaire sur R3 : R3 " + v.etatDe("R3") + ", S7 " + v.couleurSommet("S7") + " -> " + (r3 ? "OK" : "KO"));
        v.rechercher("S1", "S7", NiveauPiste.BLEUE, NiveauPiste.NOIRE);
        pause();
        boolean err5 = v.getTexte().contains("ERR5");
        bilan.add("S1 -> S7 après fermeture : " + (err5 ? "ERR5 affiché -> OK" : "pas d'ERR5 -> KO"));
        capture(v, "tests/resultats/captures/Figure_GUI_TF-09b_fermeture_R3.png");
        // Démonstration sur D3 (soutenance)
        c.getDomaineActif().getLiaison("R3").setEtat(Etat.OUVERT);
        c.changerDomaine("Les 2 Alpes (simplifié)");
        v.rafraichirDomaine();
        v.rechercher("V1", "G3", NiveauPiste.BLEUE, NiveauPiste.NOIRE);
        pause();
        boolean d3 = v.getTexte().contains("Total : 51,0 min");
        bilan.add("D3 : V1 -> G3 en 51,0 min -> " + (d3 ? "OK" : "KO"));
        capture(v, "tests/resultats/captures/Figure_GUI_D3_itineraire.png");
        boolean ok = tf01 && r3 && err5;
        bilan.add(0, "TF-09|" + (ok ? "OK" : "KO") + "|GUI : TF-01 et TF-03 refaits depuis la carte");
        bilan.add("--- Texte du panneau du bas ---");
        bilan.add(v.getTexte());
        Files.write(Paths.get("tests/resultats/TF-09.txt"), bilan, StandardCharsets.UTF_8);
        System.out.println(String.join("\n", bilan.subList(0, 5)));
        System.exit(0);
    }
}
