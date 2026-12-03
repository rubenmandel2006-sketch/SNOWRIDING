package model.io;

import exceptions.InvalidDomainFormatException;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.DomaineSkiable;
import model.Etat;
import model.Liaison;
import model.NiveauPiste;
import model.Piste;
import model.Remontee;
import model.Secteur;
import model.Service;
import model.Sommet;
import model.TypePiste;
import model.TypeRemontee;
import model.TypeService;

/**
 * Lit et vérifie un fichier texte décrivant un domaine skiable.
 * En cas d'erreur de format, le chargement s'arrête en indiquant la ligne concernée.
 * Si une liaison est incohérente (ex. boucle ou piste montante), elle est ignorée avec un avertissement.
 */
public class ChargeurDomaine {

    /** Crée un chargeur. */
    public ChargeurDomaine() {
    }
    private static final String[] SECTIONS = {"#DOMAINE", "#SECTEURS", "#SOMMETS", "#PISTES", "#REMONTEES", "#SERVICES"};

    private List<String> avertissements = new ArrayList<>();
    private int numeroLigne;
    private DomaineSkiable domaine;
    private Set<String> identifiantsLiaisons;
    private int nbLignesDomaine;

    /**
     * Charge un fichier de domaine.
     * @param chemin chemin du fichier texte (UTF-8)
     * @return le domaine chargé
     * @throws IOException si le fichier est absent ou illisible
     * @throws InvalidDomainFormatException si une ligne est fausse
     */
    public DomaineSkiable charger(String chemin) throws IOException, InvalidDomainFormatException {
        avertissements = new ArrayList<>();
        domaine = null;
        identifiantsLiaisons = new HashSet<>();
        nbLignesDomaine = 0;
        numeroLigne = 0;
        Path p = Paths.get(chemin);
        if (!Files.exists(p)) {
            throw new NoSuchFileException(chemin);
        }
        int indexSection = -1;
        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                ligne = ligne.replace("﻿", "").trim();
                if (ligne.isEmpty() || ligne.startsWith("//")) {
                    continue; // commentaire ou ligne vide (H20)
                }
                if (ligne.startsWith("#")) {
                    int i = indiceSection(ligne);
                    if (i < 0) {
                        throw erreur("section " + ligne + " inconnue");
                    }
                    if (i <= indexSection) {
                        throw erreur("section " + ligne + " hors de l'ordre attendu "
                                + "(#DOMAINE, #SECTEURS, #SOMMETS, #PISTES, #REMONTEES, #SERVICES)");
                    }
                    indexSection = i;
                    continue;
                }
                if (indexSection < 0) {
                    throw erreur("ligne en dehors d'une section");
                }
                String[] champs = ligne.split(";", -1);
                for (int k = 0; k < champs.length; k++) {
                    champs[k] = champs[k].trim();
                }
                lireLigne(SECTIONS[indexSection], champs);
            }
        }
        if (domaine == null) {
            throw new InvalidDomainFormatException(0, "la section #DOMAINE est absente ou vide");
        }
        verifierBasStation(domaine);
        if (domaine.getRemontees().isEmpty()) {
            avertissements.add("Aucune remontée dans la section #REMONTEES : domaine chargé sans remontée.");
        }
        domaine.creerArcsRedescente();
        domaine.setCheminFichier(chemin);
        return domaine;
    }

    /**
     * Renvoie les avertissements du dernier chargement (liaisons ignorées ou section vide).
     * @return les avertissements du dernier chargement (liaisons ignorées ou section vide)
     */
    public List<String> getAvertissements() {
        return avertissements;
    }

    private int indiceSection(String ligne) {
        for (int i = 0; i < SECTIONS.length; i++) {
            if (SECTIONS[i].equals(ligne)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Traite une ligne selon la section courante.
     * @param section nom de la section
     * @param champs champs de la ligne, séparés par « ; »
     * @throws InvalidDomainFormatException si la ligne est fausse
     */
    private void lireLigne(String section, String[] champs) throws InvalidDomainFormatException {
        switch (section) {
            case "#DOMAINE":
                nbLignesDomaine++;
                if (nbLignesDomaine > 1) {
                    throw erreur("la section #DOMAINE ne doit contenir qu'une ligne");
                }
                domaine = new DomaineSkiable(champs[0]);
                break;
            case "#SECTEURS":
                verifierDomaine();
                if (domaine.getSecteur(champs[0]) != null) {
                    throw erreur("le secteur " + champs[0] + " est déjà déclaré");
                }
                domaine.ajouterSecteur(new Secteur(champs[0]));
                break;
            case "#SOMMETS":
                lireSommet(champs);
                break;
            case "#PISTES":
                lirePiste(champs);
                break;
            case "#REMONTEES":
                lireRemontee(champs);
                break;
            default:
                lireService(champs);
        }
    }

    private void verifierDomaine() throws InvalidDomainFormatException {
        if (domaine == null) {
            throw erreur("la section #DOMAINE doit être remplie en premier");
        }
    }

    private void lireSommet(String[] c) throws InvalidDomainFormatException {
        verifierDomaine();
        verifierNombreChamps(c, 5, "un sommet");
        if (domaine.getSommet(c[0]) != null) {
            throw erreur("l'identifiant " + c[0] + " est déjà utilisé");
        }
        int altitude;
        try {
            altitude = Integer.parseInt(c[2]);
        } catch (NumberFormatException e) {
            throw erreur("l'altitude doit être un entier positif (" + c[2] + ")");
        }
        if (altitude <= 0) {
            throw erreur("l'altitude doit être un entier positif (" + c[2] + ")");
        }
        Secteur s = domaine.getSecteur(c[3]);
        if (s == null) {
            throw erreur("le secteur " + c[3] + " n'est pas déclaré");
        }
        boolean bas = lireBooleen(c[4], "basStation");
        domaine.ajouterSommet(new Sommet(c[0], c[1], altitude, bas, s));
    }

    private void lirePiste(String[] c) throws InvalidDomainFormatException {
        verifierDomaine();
        verifierNombreChamps(c, 10, "une piste");
        verifierIdentifiantLibre(c[0]);
        Sommet dep = lireSommetDeclare(c[2]);
        Sommet arr = lireSommetDeclare(c[3]);
        NiveauPiste niveau;
        try {
            niveau = NiveauPiste.valueOf(c[4]);
        } catch (IllegalArgumentException e) {
            throw erreur("niveau " + c[4] + " inconnu (VERTE, BLEUE, ROUGE, NOIRE)");
        }
        TypePiste type;
        try {
            type = TypePiste.valueOf(c[5]);
        } catch (IllegalArgumentException e) {
            throw erreur("type de piste " + c[5] + " inconnu (DAMEE, LIAISON_PLATE, SNOWPARK, BOARDERCROSS, BOSSES)");
        }
        double longueur = lirePositif(c[6], "la longueur");
        double duree = lirePositif(c[7], "la durée nominale");
        boolean damee = lireBooleen(c[8], "damée");
        Etat etat = lireEtat(c[9]);
        identifiantsLiaisons.add(c[0]);
        // Si la piste a une incohérence (boucle ou montée), on l'ignore
        if (dep == arr) {
            avertissements.add("Ligne " + numeroLigne + " : " + c[0] + " ignorée, départ et arrivée identiques.");
            return;
        }
        if (dep.getAltitude() <= arr.getAltitude()) {
            avertissements.add("Ligne " + numeroLigne + " : " + c[0] + " ignorée, elle ne descend pas.");
            return;
        }
        domaine.ajouterLiaison(new Piste(c[0], c[1], dep, arr, niveau, type, longueur, duree, damee, etat));
    }

    private void lireRemontee(String[] c) throws InvalidDomainFormatException {
        verifierDomaine();
        if (c.length == 10) {
            throw erreur("débit manquant (10 champs trouvés, 11 attendus pour une remontée)");
        }
        verifierNombreChamps(c, 11, "une remontée");
        verifierIdentifiantLibre(c[0]);
        Sommet dep = lireSommetDeclare(c[2]);
        Sommet arr = lireSommetDeclare(c[3]);
        TypeRemontee type;
        try {
            type = TypeRemontee.valueOf(c[4]);
        } catch (IllegalArgumentException e) {
            throw erreur("type de remontée " + c[4] + " inconnu (TELESKI, TELESIEGE, TELECABINE, TELEPHERIQUE, TAPIS)");
        }
        double longueur = lirePositif(c[5], "la longueur");
        double dureeMontee = lirePositif(c[6], "la durée de montée");
        double attente;
        try {
            attente = Double.parseDouble(c[7]);
        } catch (NumberFormatException e) {
            throw erreur("le temps d'attente doit être un nombre positif ou nul (" + c[7] + ")");
        }
        if (attente < 0) {
            throw erreur("le temps d'attente doit être un nombre positif ou nul (" + c[7] + ")");
        }
        boolean descente = lireBooleen(c[8], "descenteAutorisée");
        Etat etat = lireEtat(c[9]);
        int debit = lireDebit(c[10]);
        identifiantsLiaisons.add(c[0]);
        // Si la remontée a une incohérence (boucle ou descente), on l'ignore
        if (dep == arr) {
            avertissements.add("Ligne " + numeroLigne + " : " + c[0] + " ignorée, départ et arrivée identiques.");
            return;
        }
        if (arr.getAltitude() <= dep.getAltitude()) {
            avertissements.add("Ligne " + numeroLigne + " : " + c[0] + " ignorée, elle ne monte pas.");
            return;
        }
        domaine.ajouterLiaison(new Remontee(c[0], c[1], dep, arr, type, longueur, dureeMontee, attente,
                descente, etat, debit));
    }

    /**
     * Lit le débit d'une remontée : entier strictement positif.
     * @param champ texte du champ
     * @return le débit
     * @throws InvalidDomainFormatException si le débit est faux
     */
    private int lireDebit(String champ) throws InvalidDomainFormatException {
        if (champ.isEmpty()) {
            throw erreur("débit manquant (champ vide)");
        }
        int d;
        try {
            d = Integer.parseInt(champ);
        } catch (NumberFormatException e) {
            throw erreur("débit « " + champ + " » non numérique (entier attendu)");
        }
        if (d <= 0) {
            throw erreur("le débit doit être un entier strictement positif (" + champ + ")");
        }
        return d;
    }

    private void lireService(String[] c) throws InvalidDomainFormatException {
        verifierDomaine();
        verifierNombreChamps(c, 4, "un service");
        Sommet s = lireSommetDeclare(c[0]);
        TypeService type;
        try {
            type = TypeService.valueOf(c[1]);
        } catch (IllegalArgumentException e) {
            throw erreur("type de service " + c[1] + " inconnu (SANITAIRES, SALLE_HORS_SAC, POSTE_DE_SECOURS)");
        }
        s.ajouterService(new Service(s, type, c[2], lireEtat(c[3])));
    }

    /**
     * Vérifie qu'au moins un sommet est un bas de station.
     * @param d le domaine lu
     * @throws InvalidDomainFormatException sinon
     */
    private void verifierBasStation(DomaineSkiable d) throws InvalidDomainFormatException {
        if (d.getBasStation().isEmpty()) {
            throw new InvalidDomainFormatException(0, "aucun sommet n'est marqué bas de station");
        }
    }

    private void verifierNombreChamps(String[] c, int attendu, String quoi) throws InvalidDomainFormatException {
        if (c.length != attendu) {
            throw erreur(c.length + " champs trouvés, " + attendu + " attendus pour " + quoi);
        }
    }

    private void verifierIdentifiantLibre(String id) throws InvalidDomainFormatException {
        if (id.isEmpty()) {
            throw erreur("identifiant vide");
        }
        if (identifiantsLiaisons.contains(id) || domaine.getLiaison(id) != null) {
            throw erreur("l'identifiant " + id + " est déjà utilisé");
        }
    }

    private Sommet lireSommetDeclare(String id) throws InvalidDomainFormatException {
        Sommet s = domaine.getSommet(id);
        if (s == null) {
            throw erreur("le sommet " + id + " n'est pas déclaré");
        }
        return s;
    }

    private double lirePositif(String champ, String quoi) throws InvalidDomainFormatException {
        double v;
        try {
            v = Double.parseDouble(champ);
        } catch (NumberFormatException e) {
            throw erreur(quoi + " doit être un nombre positif (" + champ + ")");
        }
        if (v <= 0) {
            throw erreur(quoi + " doit être un nombre positif (" + champ + ")");
        }
        return v;
    }

    private boolean lireBooleen(String champ, String quoi) throws InvalidDomainFormatException {
        if (champ.equals("OUI")) {
            return true;
        }
        if (champ.equals("NON")) {
            return false;
        }
        throw erreur("valeur « " + champ + " » invalide pour " + quoi + " (OUI ou NON attendu)");
    }

    private Etat lireEtat(String champ) throws InvalidDomainFormatException {
        try {
            return Etat.valueOf(champ);
        } catch (IllegalArgumentException e) {
            throw erreur("état " + champ + " inconnu (OUVERT, FERME)");
        }
    }

    private InvalidDomainFormatException erreur(String message) {
        return new InvalidDomainFormatException(numeroLigne, message);
    }
}
