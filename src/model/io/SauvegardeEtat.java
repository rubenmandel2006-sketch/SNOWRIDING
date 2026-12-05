package model.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import model.DomaineSkiable;
import model.Piste;
import model.Remontee;
import model.Secteur;
import model.Service;
import model.Sommet;

/**
 * Exporte l'état courant d'un domaine dans le même format que les fichiers d'entrée.
 * Les arcs de redescente ne sont pas écrits : ils sont recréés au chargement.
 */
public class SauvegardeEtat {

    /** Crée un exporteur. */
    public SauvegardeEtat() {
    }

    /**
     * Écrit le domaine dans un fichier. Refuse d'écraser le fichier d'origine.
     * @param d le domaine
     * @param chemin fichier de destination
     * @throws IOException si l'écriture échoue ou si le chemin est le fichier d'origine
     */
    public void exporter(DomaineSkiable d, String chemin) throws IOException {
        if (d.getCheminFichier() != null
                && new File(chemin).getCanonicalPath().equals(new File(d.getCheminFichier()).getCanonicalPath())) {
            throw new IOException("Export refusé : le fichier d'origine " + chemin + " ne doit pas être écrasé (H11).");
        }
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(chemin), StandardCharsets.UTF_8)) {
            w.write("// SnowRide - état exporté du domaine " + d.getNom() + "\n");
            w.write("#DOMAINE\n" + d.getNom() + "\n");
            w.write("#SECTEURS\n");
            for (Secteur s : d.getSecteurs()) {
                w.write(s.getNom() + "\n");
            }
            w.write("#SOMMETS\n// identifiant;nom;altitude;secteur;basStation\n");
            for (Sommet s : d.getSommets()) {
                w.write(s.getIdentifiant() + ";" + s.getNom() + ";" + s.getAltitude() + ";"
                        + s.getSecteur().getNom() + ";" + ouiNon(s.isBasStation()) + "\n");
            }
            w.write("#PISTES\n// identifiant;nom;départ;arrivée;niveau;type;longueur;duréeNominale;damée;état\n");
            for (Piste p : d.getPistes()) {
                w.write(p.getIdentifiant() + ";" + p.getNom() + ";" + p.getDepart().getIdentifiant() + ";"
                        + p.getArrivee().getIdentifiant() + ";" + p.getNiveau() + ";" + p.getType() + ";"
                        + nombre(p.getLongueur()) + ";" + nombre(p.getDureeNominale()) + ";"
                        + ouiNon(p.isDamee()) + ";" + p.getEtat() + "\n");
            }
            w.write("#REMONTEES\n// identifiant;nom;départ;arrivée;type;longueur;duréeMontée;"
                    + "tempsAttente;descenteAutorisée;état;débit\n");
            for (Remontee r : d.getRemontees()) {
                w.write(r.getIdentifiant() + ";" + r.getNom() + ";" + r.getDepart().getIdentifiant() + ";"
                        + r.getArrivee().getIdentifiant() + ";" + r.getType() + ";" + nombre(r.getLongueur()) + ";"
                        + nombre(r.getDureeMontee()) + ";" + nombre(r.getTempsAttente()) + ";"
                        + ouiNon(r.isDescenteAutorisee()) + ";" + r.getEtat() + ";" + r.getDebit() + "\n");
            }
            w.write("#SERVICES\n// sommet;type;nom;état\n");
            for (Service s : d.getServices()) {
                w.write(s.getSommet().getIdentifiant() + ";" + s.getType() + ";" + s.getNom() + ";" + s.getEtat() + "\n");
            }
        }
    }

    private String ouiNon(boolean b) {
        return b ? "OUI" : "NON";
    }

    /** Écrit un nombre avec un point décimal, sans «.0 » pour un entier. */
    private String nombre(double v) {
        if (v == Math.floor(v)) {
            return String.valueOf((long) v);
        }
        return Double.toString(v);
    }
}
