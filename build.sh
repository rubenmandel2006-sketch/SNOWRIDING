#!/bin/bash
# SnowRide - compilation et lancement sans Maven ni Gradle.
# Usage : ./build.sh compile | console [fichiers] | gui [fichiers] | tests | doc | demo-gui
cd "$(dirname "$0")"
JUNIT=lib/junit-platform-console-standalone-1.10.2.jar
JAVA="java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8"

compiler() {
    rm -rf out/classes && mkdir -p out/classes
    javac --release 17 -encoding UTF-8 -d out/classes $(find src -name '*.java') || exit 1
    echo "Compilation OK (out/classes)"
}

compiler_tests() {
    rm -rf out/test-classes && mkdir -p out/test-classes
    javac --release 17 -encoding UTF-8 -cp out/classes:$JUNIT -d out/test-classes $(find test -name '*.java') || exit 1
}

case "$1" in
    compile)
        compiler ;;
    console)
        shift
        [ -d out/classes ] || compiler
        if [ $# -eq 0 ]; then set -- donnees/domaine_fictif.txt donnees/domaine_limites.txt donnees/domaine_2alpes.txt; fi
        $JAVA -cp out/classes Main "$@" ;;
    gui)
        shift
        [ -d out/classes ] || compiler
        if [ $# -eq 0 ]; then set -- donnees/domaine_fictif.txt donnees/domaine_2alpes.txt; fi
        $JAVA -cp out/classes Main --gui "$@" ;;
    tests)
        compiler && compiler_tests
        mkdir -p tests/resultats
        $JAVA -jar $JUNIT execute -cp out/classes:out/test-classes --scan-classpath --disable-banner \
            --disable-ansi-colors --details=tree --reports-dir=out/junit-reports | tee tests/resultats/junit_sortie.txt
        bash tests/lancer_scenarios.sh ;;
    doc)
        rm -rf doc && javadoc -quiet -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -d doc -sourcepath src \
            -subpackages model:controller:view:exceptions -windowtitle "SnowRide - Javadoc" src/Main.java ;;
    demo-gui)
        compiler && compiler_tests
        $JAVA -cp out/classes:out/test-classes outils.DemoGui ;;
    *)
        echo "Usage : ./build.sh compile | console [fichiers] | gui [fichiers] | tests | doc | demo-gui" ;;
esac
