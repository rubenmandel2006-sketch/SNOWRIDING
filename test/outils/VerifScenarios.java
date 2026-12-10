package outils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Vérifie les sorties des scénarios console (TF, TM, TL).
 * Chaque ligne « ATTENDU texte » doit apparaître dans la sortie, dans l'ordre ;
 * une ligne « ATTENDU !texte » ne doit apparaître nulle part. Écrit tests/resultats/scenarios_bilan.txt.
 */
public class VerifScenarios {

    /**
     * Lance la vérification.
     * @param args non utilisé
     * @throws IOException si un fichier est illisible
     */
    public static void main(String[] args) throws IOException {
        List<Path> fichiers = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(Paths.get("tests/scenarios"), "*.attendu")) {
            for (Path p : ds) fichiers.add(p);
        }
        fichiers.sort(null);
        List<String> bilan = new ArrayList<>();
        int ok = 0;
        for (Path p : fichiers) {
            String id = p.getFileName().toString().replace(".attendu", "");
            Path sortie = Paths.get("tests/resultats/" + id + ".txt");
            String objectif = "";
            List<String> manquants = new ArrayList<>();
            if (!Files.exists(sortie)) {
                manquants.add("sortie absente");
            } else {
                String texte = new String(Files.readAllBytes(sortie), StandardCharsets.UTF_8);
                int pos = 0;
                for (String l : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                    if (l.startsWith("# ")) {
                        objectif = l.substring(l.indexOf(':') + 2);
                    } else if (l.startsWith("ATTENDU !")) {
                        String t = l.substring("ATTENDU !".length());
                        if (texte.contains(t)) manquants.add("ne devait pas apparaître : " + t);
                    } else if (l.startsWith("ATTENDU ")) {
                        String t = l.substring("ATTENDU ".length());
                        int i = texte.indexOf(t, pos);
                        if (i < 0) {
                            manquants.add("absent (dans l'ordre) : " + t);
                        } else {
                            pos = i + t.length();
                        }
                    }
                }
            }
            boolean reussi = manquants.isEmpty();
            if (reussi) ok++;
            bilan.add(id + "|" + (reussi ? "OK" : "KO") + "|" + objectif + "|" + String.join(" ; ", manquants));
            System.out.println(id + " : " + (reussi ? "OK" : "KO " + manquants));
        }
        bilan.add("TOTAL|" + ok + "/" + fichiers.size());
        System.out.println("Scénarios réussis : " + ok + "/" + fichiers.size());
        Files.write(Paths.get("tests/resultats/scenarios_bilan.txt"), bilan, StandardCharsets.UTF_8);
    }
}
