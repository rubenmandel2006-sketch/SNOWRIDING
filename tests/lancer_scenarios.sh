#!/bin/bash
# Rejoue les scénarios console (TF, TM, TL) puis vérifie les sorties.
# À lancer depuis la racine du projet, après ./build.sh compile et ./build.sh tests (classes de test compilées).
cd "$(dirname "$0")/.."
mkdir -p tests/resultats
for entree in tests/scenarios/*.in; do
    id=$(basename "$entree" .in)
    args=$(grep '^ARGS ' "tests/scenarios/$id.attendu" | cut -d' ' -f2-)
    env -u JAVA_TOOL_OPTIONS -u _JAVA_OPTIONS java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp out/classes Main $args < "$entree" > "tests/resultats/$id.txt" 2>&1
done
env -u JAVA_TOOL_OPTIONS -u _JAVA_OPTIONS java -Dstdout.encoding=UTF-8 -cp out/test-classes outils.VerifScenarios
