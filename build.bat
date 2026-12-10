@echo off
rem SnowRide - compilation et lancement sous Windows (sans Maven ni Gradle).
rem Usage : build.bat compile ^| console [fichiers] ^| gui [fichiers] ^| tests ^| doc ^| demo-gui
cd /d "%~dp0"
chcp 65001 > nul
set JUNIT=lib\junit-platform-console-standalone-1.10.2.jar
set JAVA=java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8

if "%1"=="compile" goto compile
if "%1"=="console" goto console
if "%1"=="gui" goto gui
if "%1"=="tests" goto tests
if "%1"=="doc" goto doc
if "%1"=="demo-gui" goto demogui
echo Usage : build.bat compile ^| console [fichiers] ^| gui [fichiers] ^| tests ^| doc ^| demo-gui
goto fin

:compile
call :compiler
goto fin

:console
if not exist out\classes call :compiler
shift
if "%1"=="" (
  %JAVA% -cp out\classes Main donnees\domaine_fictif.txt donnees\domaine_limites.txt donnees\domaine_2alpes.txt
) else (
  %JAVA% -cp out\classes Main %1 %2 %3 %4
)
goto fin

:gui
if not exist out\classes call :compiler
shift
if "%1"=="" (
  %JAVA% -cp out\classes Main --gui donnees\domaine_fictif.txt donnees\domaine_2alpes.txt
) else (
  %JAVA% -cp out\classes Main --gui %1 %2 %3 %4
)
goto fin

:tests
call :compiler
call :compiler_tests
if not exist tests\resultats mkdir tests\resultats
%JAVA% -jar %JUNIT% execute -cp out\classes;out\test-classes --scan-classpath --disable-banner --disable-ansi-colors --details=tree --reports-dir=out\junit-reports > tests\resultats\junit_sortie.txt
type tests\resultats\junit_sortie.txt
for %%f in (tests\scenarios\*.in) do (
  for /f "tokens=1,*" %%a in ('findstr /b "ARGS" tests\scenarios\%%~nf.attendu') do (
    %JAVA% -cp out\classes Main %%b < %%f > tests\resultats\%%~nf.txt 2>&1
  )
)
%JAVA% -cp out\test-classes outils.VerifScenarios
goto fin

:doc
if exist doc rmdir /s /q doc
javadoc -quiet -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -d doc -sourcepath src -subpackages model:controller:view:exceptions -windowtitle "SnowRide - Javadoc" src\Main.java
goto fin

:demogui
call :compiler
call :compiler_tests
%JAVA% -cp out\classes;out\test-classes outils.DemoGui
goto fin

:compiler
if exist out\classes rmdir /s /q out\classes
mkdir out\classes
dir /s /b src\*.java > out\sources.txt
javac --release 17 -encoding UTF-8 -d out\classes @out\sources.txt
echo Compilation OK (out\classes)
exit /b 0

:compiler_tests
if exist out\test-classes rmdir /s /q out\test-classes
mkdir out\test-classes
dir /s /b test\*.java > out\sources_tests.txt
javac --release 17 -encoding UTF-8 -cp out\classes;%JUNIT% -d out\test-classes @out\sources_tests.txt
exit /b 0

:fin
