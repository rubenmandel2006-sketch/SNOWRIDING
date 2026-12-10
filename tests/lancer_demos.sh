#!/bin/bash
# Rejoue les démonstrations console utilisées pour les captures du rapport (tests/resultats/demos/).
cd "$(dirname "$0")/.."
mkdir -p tests/resultats/demos
for entree in tests/scenarios/demos/*.in; do
    id=$(basename "$entree" .in)
    args=$(grep '^ARGS ' "tests/scenarios/demos/$id.attendu" | cut -d' ' -f2-)
    env -u JAVA_TOOL_OPTIONS -u _JAVA_OPTIONS java -Dstdout.encoding=UTF-8 -cp out/classes Main $args < "$entree" > "tests/resultats/demos/$id.txt" 2>&1
done
echo "Démonstrations rejouées : $(ls tests/scenarios/demos/*.in | wc -l)"
