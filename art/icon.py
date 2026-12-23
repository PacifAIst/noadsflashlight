#!/usr/bin/env python3
"""Draws the app icon, as SVG, as Android vectors and as PNGs for old phones.

    pip install fonttools
    python3 art/icon.py          (needs rsvg-convert, and pngquant if you want the PNGs small)

The icon is the app in miniature: a flashlight that throws a protest sign. Android masks adaptive icons,
so everything that matters stays inside a circle with a radius of 33 around the middle of a 108 by 108 sheet.
"""
import os
import shutil
import subprocess
import sys

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

HERE = os.path.dirname(os.path.abspath(__file__))
APP = os.path.join(HERE, "..", "app", "src")
FONT = TTFont(os.path.join(APP, "main", "assets", "strike.ttf"))
GLYPHS, CMAP, ADVANCE = FONT.getGlyphSet(), FONT.getBestCmap(), FONT["hmtx"]
UNIT, CAP = FONT["head"].unitsPerEm, .72

GOLD, PINK, PLUM, PAPER = "#F3CD6B", "#F2A7BF", "#24142B", "#1B1220"

BEAM = "M2,6L108,2L72,69H36z"
TORCH = "M36.5,71H71.5L64.5,80V108H43.5V80z"
SWITCH = "M50.8,82.6H57.2V88.4H50.8z"


def short(v):
    return ("%.2f" % v).rstrip("0").rstrip(".")


def width(text):
    return sum(ADVANCE[CMAP[ord(k)]][0] for k in text) / UNIT


def word(text, x, top, cap):
    """The outline of a word, centered on x, with capitals from top to top + cap."""
    size = cap / CAP
    pen, at = SVGPathPen(GLYPHS, ntos=short), x - width(text) * size / 2
    k = size / UNIT
    for letter in text:
        name = CMAP[ord(letter)]
        GLYPHS[name].draw(TransformPen(pen, (k, 0, 0, -k, at, top + cap)))
        at += ADVANCE[name][0] * k
    return pen.getCommands()


# The lines on the launcher icon and on the big one: text, top, height of the capitals.
SMALL = [("NO", 23, 17.4), ("ADS", 43.6, 16.2)]
BIG = [("NO ADS", 25.5, 14), ("FLASHLIGHT", 43.2, 7.4), ("LINTERNA SIN ANUNCIOS", 54.4, 3.1)]


def words(lines):
    return "".join(word(t, 54, top, cap) for t, top, cap in lines)


def svg(lines, crop, corner=0):
    """crop: how much of the sheet to show. Phones show 72 of the 108."""
    o = (108 - crop) / 2
    clip = '<clipPath id="c"><rect x="%g" y="%g" width="%g" height="%g" rx="%g"/></clipPath>' % (o, o, crop, crop, corner)
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="%g %g %g %g">%s<g clip-path="url(#c)">'
            '<path fill="%s" d="M0,0H108V108H0z"/><path fill="%s" d="%s"/><path fill="%s" d="%s"/>'
            '<path fill="%s" d="%s"/><path fill="%s" d="%s"/></g></svg>\n'
            % (o, o, crop, crop, clip, PAPER, GOLD, BEAM, PINK, TORCH, PLUM, SWITCH, PLUM, words(lines)))


def vector(paths):
    return ('<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'
            + "".join('    <path android:fillColor="%s"%s android:pathData="%s" />\n' % p for p in paths) + "</vector>\n")


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(text)


def png(source, target, size):
    os.makedirs(os.path.dirname(target), exist_ok=True)
    subprocess.run(["rsvg-convert", "-w", str(size), "-h", str(size), source, "-o", target], check=True)
    if size < 512 and shutil.which("pngquant"):
        subprocess.run(["pngquant", "--force", "--skip-if-larger", "--ext", ".png", "--speed", "1", "64", target])


def main():
    res = os.path.join(APP, "main", "res")
    write(os.path.join(HERE, "icon.svg"), svg(SMALL, 72, 15))
    write(os.path.join(HERE, "icon-512.svg"), svg(BIG, 72))
    write(os.path.join(HERE, "icon-plain.svg"), svg([], 72))
    write(os.path.join(res, "drawable-anydpi-v26", "ic_front.xml"), vector([
        (GOLD, "", BEAM), (PINK, "", TORCH), (PLUM, "", SWITCH), (PLUM, "", words(SMALL))]))
    # Themed icons use one color, so here the words are holes in the beam.
    write(os.path.join(res, "drawable-anydpi-v26", "ic_mono.xml"), vector([
        ("#FFF", ' android:fillType="evenOdd"', "M20,22L88,19L70,69H38z" + words(SMALL)),
        ("#FFF", ' android:fillType="evenOdd"', TORCH + SWITCH)]))
    write(os.path.join(res, "mipmap-anydpi-v26", "ic_launcher.xml"),
          '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
          '    <background android:drawable="@color/plum" />\n'
          '    <foreground android:drawable="@drawable/ic_front" />\n'
          '    <monochrome android:drawable="@drawable/ic_mono" />\n'
          '</adaptive-icon>\n')
    for folder, size in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        png(os.path.join(HERE, "icon.svg"), os.path.join(res, "mipmap-" + folder, "ic_launcher.png"), size)


if __name__ == "__main__":
    sys.exit(main())
