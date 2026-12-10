package view;

import controller.Controleur;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.Arc;
import model.Criteres;
import model.DomaineSkiable;
import model.Etat;
import model.Itineraire;
import model.Liaison;
import model.NiveauPiste;
import model.Parcours;
import model.Piste;
import model.RapportAccessibilite;
import model.RapportSaturation;
import model.Secteur;
import model.Service;
import model.Sommet;
import model.Trajet;
import model.TypeRemontee;

/**
 * Interface graphique en Swing découpée en trois zones : contrôles, carte et résultats.
 * Gauche : choix et boutons ; centre : carte du graphe ; bas : feuille de route et alertes.
 * Elle appelle le même {@link Controleur} que la console.
 */
public class VueGraphique implements Vue, ActionListener {
    private Controleur controleur;
    private final JFrame fenetre = new JFrame("SnowRide - interface graphique");
    private final JComboBox<String> choixDepart = new JComboBox<>();
    private final JComboBox<String> choixArrivee = new JComboBox<>();
    private final JComboBox<NiveauPiste> choixNiveauMax = new JComboBox<>(NiveauPiste.values());
    private final JComboBox<NiveauPiste> choixNiveauUsager = new JComboBox<>(NiveauPiste.values());
    private final JCheckBox sansTeleski = new JCheckBox("Exclure les TELESKI");
    private final JComboBox<String> choixDomaine = new JComboBox<>();
    private final JButton boutonItineraire = new JButton("Itinéraire");
    private final JButton boutonGestionnaire = new JButton("Connexion gestionnaire");
    private final JLabel etiquetteMode = new JLabel("Mode : usager");
    private final JTextArea zoneTexte = new JTextArea(11, 80);
    private final Carte carte = new Carte();

    private final Map<String, Point> positions = new HashMap<>();
    private final List<Arc> surligne = new ArrayList<>();
    private final Set<Sommet> inatteignables = new HashSet<>();
    private final Set<Sommet> culsDeSac = new HashSet<>();
    private boolean prochainClicDepart = true;
    private boolean majCombos = false;

    /** Construit la fenêtre (elle n'est montrée que par {@link #afficher()}). */
    public VueGraphique() {
        JPanel gauche = new JPanel();
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));
        gauche.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gauche.setPreferredSize(new Dimension(250, 600));
        ajouter(gauche, new JLabel("Domaine actif"), choixDomaine);
        ajouter(gauche, new JLabel("Départ"), choixDepart);
        ajouter(gauche, new JLabel("Arrivée"), choixArrivee);
        ajouter(gauche, new JLabel("Votre niveau"), choixNiveauUsager);
        ajouter(gauche, new JLabel("Niveau maximum"), choixNiveauMax);
        choixNiveauUsager.setSelectedItem(NiveauPiste.BLEUE);
        choixNiveauMax.setSelectedItem(NiveauPiste.NOIRE);
        ajouter(gauche, sansTeleski, boutonItineraire);
        gauche.add(Box.createVerticalStrut(20));
        ajouter(gauche, boutonGestionnaire, etiquetteMode);
        gauche.add(Box.createVerticalStrut(15));
        JLabel aide = new JLabel("<html><small>Clic sur un sommet : départ, puis arrivée (EF9).<br>"
                + "Gestionnaire : clic près d'un arc pour l'ouvrir / le fermer (EF10).<br>"
                + "Rouge : sommet inatteignable ; orange : cul-de-sac.</small></html>");
        aide.setAlignmentX(Component.LEFT_ALIGNMENT);
        gauche.add(aide);
        gauche.add(Box.createVerticalGlue());

        zoneTexte.setEditable(false);
        zoneTexte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        fenetre.setLayout(new BorderLayout());
        fenetre.add(gauche, BorderLayout.WEST);
        fenetre.add(carte, BorderLayout.CENTER);
        fenetre.add(new JScrollPane(zoneTexte), BorderLayout.SOUTH);
        fenetre.setSize(1280, 860);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        boutonItineraire.addActionListener(this);
        boutonGestionnaire.addActionListener(this);
        choixDomaine.addActionListener(this);
        carte.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                clicCarte(e.getX(), e.getY());
            }
        });
    }

    /**
     * Réagit aux boutons et à la liste des domaines.
     * @param e l'événement Swing
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == boutonItineraire) {
            lancerItineraire();
        } else if (e.getSource() == boutonGestionnaire) {
            basculerGestionnaire();
        } else if (e.getSource() == choixDomaine) {
            if (!majCombos && choixDomaine.getSelectedItem() != null) {
                controleur.changerDomaine((String) choixDomaine.getSelectedItem());
                rafraichirDomaine();
            }
        }
    }

    private void ajouter(JPanel p, Component a, Component b) {
        for (Component c : new Component[]{a, b}) {
            if (c instanceof JComponent) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            c.setMaximumSize(new Dimension(230, 30));
            p.add(c);
            p.add(Box.createVerticalStrut(4));
        }
    }

    /**
     * Relie la vue au contrôleur (la vue lui envoie les actions de l'utilisateur).
     * @param c le contrôleur
     */
    public void setControleur(Controleur c) {
        this.controleur = c;
    }

    /** Montre la fenêtre avec le domaine actif. */
    public void afficher() {
        rafraichirDomaine();
        fenetre.setVisible(true);
    }

    /** Remet à jour les listes, les positions et la carte après un changement de domaine. */
    public void rafraichirDomaine() {
        DomaineSkiable d = controleur.getDomaineActif();
        majCombos = true;
        choixDomaine.removeAllItems();
        for (String nom : controleur.getDomaines().keySet()) {
            choixDomaine.addItem(nom);
        }
        choixDepart.removeAllItems();
        choixArrivee.removeAllItems();
        if (d != null) {
            choixDomaine.setSelectedItem(d.getNom());
            for (Sommet s : d.getSommets()) {
                choixDepart.addItem(s.getIdentifiant() + " - " + s.getNom());
                choixArrivee.addItem(s.getIdentifiant() + " - " + s.getNom());
            }
            fenetre.setTitle("SnowRide - " + d.getNom());
            positions.clear();
            String pos = d.getCheminFichier();
            if (pos.endsWith(".txt")) {
                pos = pos.substring(0, pos.length() - 4);
            }
            pos = pos + ".pos";
            chargerPositions(pos);
            if (positions.size() < d.nbSommets()) {
                placerAutomatiquement(d);
            }
        }
        majCombos = false;
        surligne.clear();
        inatteignables.clear();
        culsDeSac.clear();
        carte.repaint();
    }

    /**
     * Lit le fichier optionnel des coordonnées des sommets (format « identifiant;x;y »).
     * @param chemin chemin du fichier.pos
     */
    public void chargerPositions(String chemin) {
        Path p = Paths.get(chemin);
        if (!Files.exists(p)) {
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String l;
            while ((l = br.readLine()) != null) {
                l = l.trim();
                if (l.isEmpty() || l.startsWith("//")) continue;
                String[] c = l.split(";");
                try {
                    positions.put(c[0].trim(), new Point(Integer.parseInt(c[1].trim()), Integer.parseInt(c[2].trim())));
                } catch (RuntimeException e) {
                    afficherErreur("Ligne ignorée dans " + chemin + " : " + l);
                }
            }
        } catch (IOException e) {
            afficherErreur("Positions illisibles (" + chemin + ") : placement automatique.");
        }
    }

    /** Placement automatique : une colonne par secteur, hauteur selon l'altitude. */
    private void placerAutomatiquement(DomaineSkiable d) {
        positions.clear();
        int col = 0;
        for (Secteur s : d.getSecteurs()) {
            int i = 0;
            for (Sommet x : s.getSommets()) {
                positions.put(x.getIdentifiant(), new Point(col * 200 + (i % 2) * 80, 4000 - x.getAltitude()));
                i++;
            }
            col++;
        }
    }

    // --- actions de l'utilisateur ---

    private String idChoisi(JComboBox<String> c) {
        Object o = c.getSelectedItem();
        return o == null ? "" : o.toString().split(" ")[0];
    }

    private void lancerItineraire() {
        surligne.clear();
        controleur.rechercherItineraire(idChoisi(choixDepart), idChoisi(choixArrivee), saisirCriteres());
        carte.repaint();
    }

    private void basculerGestionnaire() {
        if (controleur.isModeGestionnaire()) {
            controleur.deconnecter();
            inatteignables.clear();
            culsDeSac.clear();
        } else {
            JPasswordField champ = new JPasswordField();
            int r = JOptionPane.showConfirmDialog(fenetre, champ, "Mot de passe gestionnaire", JOptionPane.OK_CANCEL_OPTION);
            if (r == JOptionPane.OK_OPTION) {
                controleur.connecterGestionnaire(new String(champ.getPassword()));
            }
        }
        majMode();
    }

    /** Met à jour l'étiquette et le bouton du mode gestionnaire. */
    public void majMode() {
        boolean g = controleur.isModeGestionnaire();
        etiquetteMode.setText(g ? "Mode : GESTIONNAIRE" : "Mode : usager");
        boutonGestionnaire.setText(g ? "Déconnexion" : "Connexion gestionnaire");
        carte.repaint();
    }

    private void clicCarte(int x, int y) {
        DomaineSkiable d = controleur.getDomaineActif();
        if (d == null) return;
        Sommet s = sommetSous(x, y);
        if (s != null) {
            // Premier clic = départ, second clic = arrivée, puis lancement de la recherche
            JComboBox<String> cible = prochainClicDepart ? choixDepart : choixArrivee;
            for (int i = 0; i < cible.getItemCount(); i++) {
                if (cible.getItemAt(i).startsWith(s.getIdentifiant() + " ")) cible.setSelectedIndex(i);
            }
            if (!prochainClicDepart) {
                lancerItineraire();
            }
            prochainClicDepart = !prochainClicDepart;
            carte.repaint();
            return;
        }
        if (controleur.isModeGestionnaire()) {
            Arc a = arcSous(x, y);
            if (a != null) {
                // Clic sur une liaison = ouvrir ou fermer, puis mise à jour de la carte
                Liaison l = a.getLiaison();
                controleur.changerEtat(l.getIdentifiant(), l.estOuverte() ? Etat.FERME : Etat.OUVERT);
                carte.repaint();
            }
        }
    }

    // --- méthodes de Vue ---

    @Override
    public void afficherMenu(List<String> titre, List<String> options) {
        // pas de menu texte : les actions passent par les boutons et la carte
    }

    @Override
    public int lireChoix() {
        return 0;
    }

    @Override
    public String lireTexte(String invite) {
        String s = JOptionPane.showInputDialog(fenetre, invite);
        return s == null ? "" : s.trim();
    }

    @Override
    public Criteres saisirCriteres() {
        Criteres c = Criteres.parDefaut();
        c.setNiveauUsager((NiveauPiste) choixNiveauUsager.getSelectedItem());
        c.setNiveauMax((NiveauPiste) choixNiveauMax.getSelectedItem());
        if (sansTeleski.isSelected()) {
            c.getTypesRemonteeExclus().add(TypeRemontee.TELESKI);
        }
        return c;
    }

    @Override
    public void afficherConsultation(DomaineSkiable d, List<Liaison> liaisons, List<Service> services) {
        ecrire("Consultation : " + liaisons.size() + " liaisons, " + services.size() + " services.");
        for (Liaison l : liaisons) {
            ecrire("  " + l.getIdentifiant() + " " + l.getNom() + " " + l.getEtat());
        }
    }

    @Override
    public void afficherItineraire(Itineraire it) {
        surligne.clear();
        surligne.addAll(it.getArcs());
        ecrire("Itinéraire " + it.getDepart() + " -> " + it.getArrivee() + " (" + it.getCriteres() + ")");
        feuilleDeRoute(it);
        carte.repaint();
    }

    @Override
    public void afficherParcours(Parcours p) {
        surligne.clear();
        surligne.addAll(p.getArcs());
        ecrire("Parcours depuis " + p.getDepart());
        feuilleDeRoute(p);
        carte.repaint();
    }

    private void feuilleDeRoute(Trajet t) {
        double cumul = 0;
        for (int i = 0; i < t.getArcs().size(); i++) {
            Arc a = t.getArcs().get(i);
            cumul += t.getDurees().get(i);
            ecrire(String.format(Locale.FRANCE, "  %2d  %-5s %-24s %6.1f %7.1f", i + 1, a.getIdentifiant(),
                    a.getLiaison().getNom(), t.getDurees().get(i), cumul));
        }
        ecrire(String.format(Locale.FRANCE, "  Total : %.1f min | %.0f m | %d remontée(s) | %d descente(s)",
                t.getDureeTotale(), t.getDistanceTotale(), t.getNbRemontees(), t.getNbDescentes()));
        for (String a : t.getAvertissements()) {
            ecrire("  ! " + a);
        }
    }

    @Override
    public void afficherRapport(RapportAccessibilite r, RapportAccessibilite avant) {
        inatteignables.clear();
        inatteignables.addAll(r.getInatteignables());
        culsDeSac.clear();
        culsDeSac.addAll(r.getCulsDeSac());
        ecrire("Accessibilité : inatteignables " + r.getInatteignables() + " ; culs-de-sac " + r.getCulsDeSac()
                + " ; fortement connexe " + (r.isFortementConnexe() ? "oui" : "non")
                + " ; bloquants débutant " + r.getBloquesDebutants());
        if (avant != null && !r.nouveauxProblemes(avant).isEmpty()) {
            ecrire("[!] Nouvelles anomalies : " + r.nouveauxProblemes(avant));
        }
        carte.repaint();
    }

    @Override
    public void afficherRapportSaturation(RapportSaturation r) {
        ecrire("Saturation " + r.getZone() + " : flux " + r.getFluxMax() + " skieurs/h, coupe " + r.getCoupeMinimale()
                + ", goulots " + r.getGoulots());
    }

    @Override
    public void afficherMessage(String m) {
        ecrire(m);
    }

    @Override
    public void afficherErreur(String m) {
        ecrire("[!] " + m);
    }

    private void ecrire(String m) {
        zoneTexte.append(m + "\n");
        zoneTexte.setCaretPosition(zoneTexte.getDocument().getLength());
    }

    // --- outils utilisés aussi par la démonstration automatique ---

    /**
     * Renvoie la fenêtre.
     * @return la fenêtre
     */
    public JFrame getFenetre() { return fenetre; }
    /**
     * Renvoie le texte du panneau du bas.
     * @return le texte du panneau du bas
     */
    public String getTexte() { return zoneTexte.getText(); }
    /**
     * Renvoie le panneau de la carte.
     * @return le panneau de la carte
     */
    public JPanel getCarte() { return carte; }

    /**
     * Choisit le départ, l'arrivée et le niveau dans le panneau de gauche, puis lance la recherche.
     * @param a identifiant du départ
     * @param b identifiant de l'arrivée
     * @param niveau niveau de l'usager
     * @param niveauMax niveau maximum autorisé
     */
    public void rechercher(String a, String b, NiveauPiste niveau, NiveauPiste niveauMax) {
        for (int i = 0; i < choixDepart.getItemCount(); i++) {
            if (choixDepart.getItemAt(i).startsWith(a + " ")) choixDepart.setSelectedIndex(i);
            if (choixArrivee.getItemAt(i).startsWith(b + " ")) choixArrivee.setSelectedIndex(i);
        }
        choixNiveauUsager.setSelectedItem(niveau);
        choixNiveauMax.setSelectedItem(niveauMax);
        boutonItineraire.doClick();
    }

    /**
     * Point de l'écran au milieu du dessin d'un arc (pour simuler un clic).
     * @param id identifiant de l'arc
     * @return le point, ou null
     */
    public Point pointDeArc(String id) {
        for (Arc a : controleur.getDomaineActif().getArcs()) {
            if (a.getIdentifiant().equals(id)) {
                int[] seg = segment(a);
                return new Point((seg[0] + seg[2]) / 2, (seg[1] + seg[3]) / 2);
            }
        }
        return null;
    }

    // --- dessin ---

    /** Position d'un sommet sur l'écran : les positions du fichier sont mises à l'échelle du panneau. */
    private Point ecran(Sommet s) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (Point p : positions.values()) {
            minX = Math.min(minX, p.x);
            maxX = Math.max(maxX, p.x);
            minY = Math.min(minY, p.y);
            maxY = Math.max(maxY, p.y);
        }
        Point p = positions.get(s.getIdentifiant());
        if (p == null) {
            p = new Point(minX, minY);
        }
        int marge = 45;
        double largeur = Math.max(1, carte.getWidth() - 2 * marge);
        double hauteur = Math.max(1, carte.getHeight() - 2 * marge - 30);
        double echelle = Math.min(largeur / Math.max(1, maxX - minX), hauteur / Math.max(1, maxY - minY));
        int x = marge + (int) ((p.x - minX) * echelle);
        int y = marge + 30 + (int) ((p.y - minY) * echelle);
        return new Point(x, y);
    }

    /**
     * Segment dessiné pour un arc : {x1, y1, x2, y2}.
     * Les arcs entre deux mêmes sommets (P1 et P2, R1 et R1d) sont décalés pour rester visibles.
     */
    private int[] segment(Arc a) {
        Point o = ecran(a.getOrigine());
        Point e = ecran(a.getExtremite());
        // rang de l'arc parmi les arcs qui relient les deux mêmes sommets
        int rang = 0;
        int nombre = 0;
        for (Arc b : controleur.getDomaineActif().getArcs()) {
            boolean meme = (b.getOrigine() == a.getOrigine() && b.getExtremite() == a.getExtremite())
                    || (b.getOrigine() == a.getExtremite() && b.getExtremite() == a.getOrigine());
            if (meme) {
                if (b == a) {
                    rang = nombre;
                }
                nombre++;
            }
        }
        // direction de référence : du plus petit identifiant vers le plus grand (même décalage dans les deux sens)
        Point p1 = o;
        Point p2 = e;
        if (a.getOrigine().getIdentifiant().compareTo(a.getExtremite().getIdentifiant()) > 0) {
            p1 = e;
            p2 = o;
        }
        double dx = p2.x - p1.x;
        double dy = p2.y - p1.y;
        double longueur = Math.max(1, Math.sqrt(dx * dx + dy * dy));
        double decalage = (rang - (nombre - 1) / 2.0) * 14; // en pixels
        int ox = (int) (-dy / longueur * decalage);
        int oy = (int) (dx / longueur * decalage);
        return new int[]{o.x + ox, o.y + oy, e.x + ox, e.y + oy};
    }

    private Sommet sommetSous(int x, int y) {
        for (Sommet s : controleur.getDomaineActif().getSommets()) {
            if (ecran(s).distance(x, y) <= 18) {
                return s;
            }
        }
        return null;
    }

    /** Arc le plus proche du clic : on teste 20 points le long de chaque segment. */
    private Arc arcSous(int x, int y) {
        Arc meilleur = null;
        double dmin = 8;
        for (Arc a : controleur.getDomaineActif().getArcs()) {
            int[] seg = segment(a);
            for (int i = 1; i < 20; i++) {
                double px = seg[0] + (seg[2] - seg[0]) * i / 20.0;
                double py = seg[1] + (seg[3] - seg[1]) * i / 20.0;
                double d = Math.sqrt((px - x) * (px - x) + (py - y) * (py - y));
                if (d < dmin) {
                    dmin = d;
                    meilleur = a;
                }
            }
        }
        return meilleur;
    }

    private Color couleur(Arc a) {
        if (!a.estOuvert()) {
            return new Color(205, 205, 205);
        }
        if (!a.estPiste()) {
            return new Color(110, 110, 110);
        }
        switch (((Piste) a.getLiaison()).getNiveau()) {
            case VERTE:
                return new Color(0, 150, 60);
            case BLEUE:
                return new Color(30, 90, 220);
            case ROUGE:
                return new Color(215, 30, 30);
            default:
                return Color.BLACK;
        }
    }

    /** Panneau central : dessin du graphe avec Graphics2D. */
    private class Carte extends JPanel {
        Carte() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(900, 600));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (controleur == null || controleur.getDomaineActif() == null || positions.isEmpty()) {
                return;
            }
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            DomaineSkiable d = controleur.getDomaineActif();
            legende(g);
            // 1) itinéraire surligné en épais, sous les arcs
            g.setStroke(new BasicStroke(11, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255, 200, 0, 170));
            for (Arc a : surligne) {
                int[] seg = segment(a);
                g.drawLine(seg[0], seg[1], seg[2], seg[3]);
            }
            // 2) arcs : pistes en trait plein de leur couleur, remontées en pointillés gris
            float[] pointilles = {8, 6};
            for (Arc a : d.getArcs()) {
                int[] seg = segment(a);
                g.setColor(couleur(a));
                if (a.estPiste()) {
                    g.setStroke(new BasicStroke(2.5f));
                } else {
                    g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, pointilles, 0));
                }
                g.drawLine(seg[0], seg[1], seg[2], seg[3]);
                fleche(g, seg);
                int mx = (seg[0] + seg[2]) / 2;
                int my = (seg[1] + seg[3]) / 2;
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
                g.drawString(a.getIdentifiant(), mx + 4, my - 4);
            }
            // 3) sommets
            for (Sommet s : d.getSommets()) {
                Point p = ecran(s);
                Color fond = Color.WHITE;
                if (s.isBasStation()) {
                    fond = new Color(200, 230, 255);
                }
                if (culsDeSac.contains(s)) {
                    fond = new Color(255, 165, 0);
                }
                if (inatteignables.contains(s)) {
                    fond = new Color(240, 60, 60);
                }
                int r = 17;
                g.setColor(fond);
                g.fillOval(p.x - r, p.y - r, 2 * r, 2 * r);
                g.setStroke(new BasicStroke(2));
                g.setColor(Color.DARK_GRAY);
                if (idChoisi(choixDepart).equals(s.getIdentifiant())) {
                    g.setColor(new Color(0, 160, 0));
                }
                if (idChoisi(choixArrivee).equals(s.getIdentifiant())) {
                    g.setColor(new Color(150, 0, 170));
                }
                g.drawOval(p.x - r, p.y - r, 2 * r, 2 * r);
                g.setColor(Color.BLACK);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(s.getIdentifiant(), p.x - fm.stringWidth(s.getIdentifiant()) / 2, p.y + 5);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
                g.setColor(Color.GRAY);
                g.drawString(s.getAltitude() + " m", p.x - 18, p.y + r + 12);
            }
        }

        /** Petite flèche aux trois quarts du segment, dans le sens de l'arc. */
        private void fleche(Graphics2D g, int[] seg) {
            double bx = seg[0] + (seg[2] - seg[0]) * 0.72;
            double by = seg[1] + (seg[3] - seg[1]) * 0.72;
            double angle = Math.atan2(seg[3] - seg[1], seg[2] - seg[0]);
            int[] xs = {(int) bx, (int) (bx - 11 * Math.cos(angle - 0.4)), (int) (bx - 11 * Math.cos(angle + 0.4))};
            int[] ys = {(int) by, (int) (by - 11 * Math.sin(angle - 0.4)), (int) (by - 11 * Math.sin(angle + 0.4))};
            g.setStroke(new BasicStroke(1));
            g.fillPolygon(xs, ys, 3);
        }

        private void legende(Graphics2D g) {
            Map<String, Color> l = new LinkedHashMap<>();
            l.put("verte", new Color(0, 150, 60));
            l.put("bleue", new Color(30, 90, 220));
            l.put("rouge", new Color(215, 30, 30));
            l.put("noire", Color.BLACK);
            l.put("remontée", new Color(110, 110, 110));
            l.put("fermée", new Color(205, 205, 205));
            int x = 10;
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            for (Map.Entry<String, Color> e : l.entrySet()) {
                g.setColor(e.getValue());
                g.fillRect(x, 10, 18, 6);
                g.setColor(Color.DARK_GRAY);
                g.drawString(e.getKey(), x + 22, 17);
                x += 90;
            }
            g.drawString(controleur.isModeGestionnaire() ? "Mode GESTIONNAIRE" : "Mode usager", x + 10, 17);
        }
    }

    /**
     * Liaisons ouvertes ou fermées : utile pour vérifier l'état réel après un clic (TF-09).
     * @param id identifiant de la liaison
     * @return son état
     */
    public Etat etatDe(String id) {
        Liaison l = controleur.getDomaineActif().getLiaison(id);
        return l == null ? null : l.getEtat();
    }

    /**
     * Couleur affichée d'un sommet : « rouge », « orange » ou « normale » (pour TF-09).
     * @param id identifiant du sommet
     * @return la couleur
     */
    public String couleurSommet(String id) {
        Sommet s = controleur.getDomaineActif().getSommet(id);
        if (inatteignables.contains(s)) return "rouge";
        if (culsDeSac.contains(s)) return "orange";
        return "normale";
    }

    /**
     * Renvoie le nombre d'arcs surlignés.
     * @return le nombre d'arcs surlignés
     */
    public int nbArcsSurlignes() {
        return surligne.size();
    }
}
