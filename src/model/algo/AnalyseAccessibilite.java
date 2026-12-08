package model.algo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.Arc;
import model.Criteres;
import model.DomaineSkiable;
import model.Liaison;
import model.RapportAccessibilite;
import model.Sommet;

public class AnalyseAccessibilite {
    private final DomaineSkiable domaine;

    public AnalyseAccessibilite(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    public RapportAccessibilite analyser(Set<Liaison> aFermer) {
        FiltreArcs filtre = new FiltreArcs(aFermer);
        List<Sommet> bas = domaine.getBasStation(); // H13, H22 : on part de tous les bas de station
        Criteres tous = Criteres.parDefaut();
        Criteres deb = Criteres.debutant();
        Set<Sommet> atteints = bfs(bas, false, filtre, tous);
        Set<Sommet> retours = bfs(bas, true, filtre, tous);
        // Indicateur 1 : sommets inatteignables
        Set<Sommet> inatteignables = new LinkedHashSet<>();
        for (Sommet s : domaine.getSommets()) {
            if (!atteints.contains(s)) inatteignables.add(s);
        }
        // Détection des culs-de-sac
        Set<Sommet> culsDeSac = new LinkedHashSet<>();
        for (Sommet s : domaine.getSommets()) {
            if (atteints.contains(s) && !retours.contains(s)) culsDeSac.add(s);
        }
        // Vérification de la forte connexité du domaine
        boolean fortementConnexe = true;
        if (domaine.nbSommets() > 0) {
            List<Sommet> un = new ArrayList<>();
            un.add(domaine.getSommets().get(0));
            fortementConnexe = bfs(un, false, filtre, tous).size() == domaine.nbSommets()
                    && bfs(un, true, filtre, tous).size() == domaine.nbSommets();
        }
        // Indicateur 4 : sommets bloquants pour un débutant
        Set<Sommet> debAtteints = bfs(bas, false, filtre, deb);
        Set<Sommet> debRetours = bfs(bas, true, filtre, deb);
        Set<Sommet> bloques = new LinkedHashSet<>();
        for (Sommet s : domaine.getSommets()) {
            if (debAtteints.contains(s) && !debRetours.contains(s)) bloques.add(s);
        }
        List<Set<Sommet>> zones = new ArrayList<>();
        if (!fortementConnexe) {
            zones = kosaraju(filtre);
        }
        // Liaisons amont à fermer : arcs ouverts qui entrent dans un cul-de-sac depuis un autre sommet
        List<Arc> aFermerAmont = new ArrayList<>();
        for (Arc a : domaine.getArcs()) {
            if (filtre.estUtilisable(a, tous) && culsDeSac.contains(a.getExtremite())
                    && !culsDeSac.contains(a.getOrigine())) {
                aFermerAmont.add(a);
            }
        }
        return new RapportAccessibilite(new ArrayList<>(aFermer), inatteignables, culsDeSac, bloques,
                fortementConnexe, zones, aFermerAmont);
    }

    Set<Sommet> bfs(List<Sommet> sources, boolean inverse, FiltreArcs filtre, Criteres c) {
        Set<Sommet> vus = new LinkedHashSet<>(sources);
        ArrayDeque<Sommet> file = new ArrayDeque<>(sources);
        while (!file.isEmpty()) {
            Sommet u = file.poll();
            List<Arc> arcs = inverse ? u.getArcsEntrants() : u.getArcsSortants();
            for (Arc a : arcs) {
                if (filtre.estUtilisable(a, c)) {
                    Sommet v = inverse ? a.getOrigine() : a.getExtremite();
                    if (!vus.contains(v)) {
                        vus.add(v);
                        file.add(v);
                    }
                }
            }
        }
        return vus;
    }

    List<Set<Sommet>> kosaraju(FiltreArcs filtre) {
        Criteres tous = Criteres.parDefaut();
        Set<Sommet> vus = new HashSet<>();
        ArrayDeque<Sommet> ordre = new ArrayDeque<>(); // pile des sommets terminés
        for (Sommet s : domaine.getSommets()) {
            if (!vus.contains(s)) dfs1(s, vus, ordre, filtre, tous);
        }
        List<Set<Sommet>> zones = new ArrayList<>();
        Set<Sommet> affectes = new HashSet<>();
        while (!ordre.isEmpty()) {
            Sommet s = ordre.pop();
            if (!affectes.contains(s)) {
                Set<Sommet> zone = new LinkedHashSet<>();
                dfs2(s, zone, affectes, filtre, tous);
                zones.add(zone);
            }
        }
        return zones;
    }

    private void dfs1(Sommet u, Set<Sommet> vus, ArrayDeque<Sommet> ordre, FiltreArcs f, Criteres c) {
        vus.add(u);
        for (Arc a : u.getArcsSortants()) {
            if (f.estUtilisable(a, c) && !vus.contains(a.getExtremite())) {
                dfs1(a.getExtremite(), vus, ordre, f, c);
            }
        }
        ordre.push(u); // u est terminé
    }

    private void dfs2(Sommet u, Set<Sommet> zone, Set<Sommet> affectes, FiltreArcs f, Criteres c) {
        affectes.add(u);
        zone.add(u);
        for (Arc a : u.getArcsEntrants()) {
            if (f.estUtilisable(a, c) && !affectes.contains(a.getOrigine())) {
                dfs2(a.getOrigine(), zone, affectes, f, c);
            }
        }
    }

    public boolean estIsole(Sommet s) {
        FiltreArcs f = new FiltreArcs();
        for (Arc a : s.getArcsSortants()) {
            if (f.estUtilisable(a, null)) {
                return false;
            }
        }
        return true;
    }

    Set<Sommet> atteignablesDepuisBas(FiltreArcs filtre) {
        return bfs(domaine.getBasStation(), false, filtre, Criteres.parDefaut());
    }
}
