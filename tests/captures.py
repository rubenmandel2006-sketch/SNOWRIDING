"""Transforme les vraies sorties console (tests/resultats/) en images PNG pour le rapport.

Usage (depuis la racine du projet) : python3 tests/captures.py
Les textes viennent tels quels des exécutions ; on retire seulement les blocs de menu répétés
et on garde un extrait (début / fin repérés par une expression régulière).
"""
import pathlib
import re
import shutil
from PIL import Image, ImageDraw, ImageFont

RES = pathlib.Path("tests/resultats")
SORTIE = RES / "captures"
POLICE = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
POLICE_GRAS = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"
BARRE = "=" * 78


def nettoyer(texte):
    """Retire les blocs de menu (trois barres « ==== ») mais garde les lignes « Votre choix »."""
    lignes = [l for l in texte.split("\n") if not l.startswith("Picked up")]
    res, i = [], 0
    while i < len(lignes):
        if lignes[i] == BARRE:
            nb = 0
            while i < len(lignes) and nb < 3:
                if lignes[i] == BARRE:
                    nb += 1
                i += 1
            continue
        if lignes[i] != "":
            res.append(lignes[i])
        i += 1
    return res


def extrait(lignes, debut, fin, occurrence=1):
    """Lignes de la n-ième ligne qui contient `debut` jusqu'à la première ligne suivante qui contient `fin`."""
    idx = [k for k, l in enumerate(lignes) if re.search(debut, l)]
    a = idx[occurrence - 1]
    b = a
    while b < len(lignes) and not re.search(fin, lignes[b]):
        b += 1
    return lignes[a:b + 1]


def couper(lignes, largeur=104):
    res = []
    for l in lignes:
        while len(l) > largeur:
            res.append(l[:largeur])
            l = "    " + l[largeur:]
        res.append(l)
    return res


def dessiner(lignes, commande, fichier):
    lignes = couper(lignes)
    f = ImageFont.truetype(POLICE, 15)
    fg = ImageFont.truetype(POLICE_GRAS, 15)
    lh, cw = 20, f.getlength("M")
    larg = int(max(len(l) for l in lignes + [commande]) * cw + 40)
    haut = 44 + len(lignes) * lh + 18
    img = Image.new("RGB", (larg, haut), (30, 30, 36))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, larg, 30], fill=(52, 52, 60))
    for k, c in enumerate([(255, 95, 86), (255, 189, 46), (39, 201, 63)]):
        d.ellipse([12 + 20 * k, 9, 24 + 20 * k, 21], fill=c)
    d.text((80, 6), commande, font=ImageFont.truetype(POLICE, 13), fill=(190, 190, 200))
    y = 40
    for l in lignes:
        couleur, police = (212, 212, 212), f
        if l.startswith("[!]") or "! " in l[:6]:
            couleur = (255, 158, 100)
        elif l.startswith("===") or l.startswith("---"):
            couleur, police = (224, 175, 104), fg
        elif re.search(r" : \S", l) and (l.startswith("Votre choix") or "?" in l or "(" in l.split(" : ")[0]) and not l.startswith(" "):
            couleur = (125, 207, 255)
        d.text((20, y), l, font=police, fill=couleur)
        y += lh
    SORTIE.mkdir(parents=True, exist_ok=True)
    img.save(SORTIE / fichier)


def lire(nom):
    return nettoyer((RES / nom).read_text(encoding="utf-8"))


def cmd(scenario, domaine):
    return f"$ java -cp out/classes Main {domaine} < tests/scenarios/{scenario}"


D1, D3, D0 = "donnees/domaine_fictif.txt", "donnees/domaine_2alpes.txt", "donnees/domaine_sans_remontee.txt"

# Figure 4 : menus (brut, avec les barres)
brut = (RES / "demos/MENUS.txt").read_text(encoding="utf-8").split("\n")
k = next(i for i, l in enumerate(brut) if "POSTE GESTIONNAIRE" in l)
deb = k - 4
fin = next(i for i in range(k, len(brut)) if brut[i].startswith("Votre choix"))
dessiner(brut[deb:fin + 1], cmd("demos/MENUS.in", D1), "Figure_04_menus_console.png")

L = lire("demos/CAS6_TC-06.txt")
dessiner(extrait(L, "chargé", "Chargement annulé"), cmd("demos/CAS6_TC-06.in", D1), "Figure_07_TC-06.png")
L = lire("demos/TC-08.txt")
dessiner(extrait(L, "chargé", "Chargement annulé"), cmd("demos/TC-08.in", D1), "Figure_08_TC-08.png")
L = lire("demos/CAS1_TA-01.txt")
dessiner(extrait(L, "^Votre choix : 2", "Total"), cmd("demos/CAS1_TA-01.in", D1), "Figure_09_TA-01.png")
L = lire("demos/CAS2_TA-04.txt")
dessiner(extrait(L, "^Votre choix : 2", r"Avertissement : P3"), cmd("demos/CAS2_TA-04.in", D1), "Figure_11_TA-04.png")
L = lire("demos/CAS3_TA-03.txt")
dessiner(extrait(L, "^Votre choix : 3", "Total : 16"), cmd("demos/CAS3_TA-03.in", D1), "Figure_10_TA-03.png")
L = lire("demos/CAS5_TA-05.txt")
dessiner(extrait(L, "^Votre choix : 4", "^Objectif :"), cmd("demos/CAS5_TA-05.in", D1), "Figure_12_TA-05.png")
L = lire("demos/CAS4_TA-06.txt")
dessiner(extrait(L, "^Votre choix : 11", "Simulation annulée"), cmd("demos/CAS4_TA-06.in", D1), "Figure_13_TA-06.png")
L = lire("demos/TA-09_TA-12.txt")
dessiner(extrait(L, "^Votre choix : 12", "Coupe minimale"), cmd("demos/TA-09_TA-12.in", D1), "Figure_14_TA-09.png")
dessiner(extrait(L, "^Indices de saturation", r"- R5 "), cmd("demos/TA-09_TA-12.in", D1), "Figure_15_TA-12.png")
L = lire("demos/TA-14.txt")
dessiner(extrait(L, "^Votre choix : 12", r"- R13 "), cmd("demos/TA-14.in", D3), "Figure_16_TA-14.png")
L = lire("TF-07.txt")
dessiner(extrait(L, "^Votre choix : 12", "Flux nul", occurrence=2), cmd("TF-07.in", D1), "Figure_17_TF-07.png")
L = lire("TM-04.txt")
filtre = [l for l in L if re.search(r"Votre choix|Zone à|Fermetures à|Flux maximal|Coupe minimale|est maintenant|Flux nul|Sommets inatteignables|Identifiant de la|Nouvel état", l)]
filtre = filtre[: next(i for i, l in enumerate(filtre) if l.startswith("Votre choix : 0")) + 1]
dessiner(["(extrait : lignes utiles de la sortie, dans l'ordre)"] + filtre, cmd("TM-04.in", D1), "Figure_19_TM-04.png")
L = lire("TL-08.txt")
dessiner(L, cmd("TL-08.in", D0), "Figure_20_TL-08.png")
# Captures de l'interface graphique générées par outils.DemoGui
for src, dst in [("Figure_GUI_TF-09a_itineraire.png", "Figure_05_GUI_itineraire.png"),
                 ("Figure_GUI_D3_itineraire.png", "Figure_06_GUI_D3.png"),
                 ("Figure_GUI_TF-09b_fermeture_R3.png", "Figure_18_TF-09.png")]:
    if (SORTIE / src).exists():
        shutil.copy(SORTIE / src, SORTIE / dst)
print("captures :", sorted(p.name for p in SORTIE.glob("Figure_[0-9]*.png")))
