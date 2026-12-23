#!/usr/bin/env python3
"""Makes the pictures for GitHub, F-Droid and Google Play out of plain screenshots.

    pip install fonttools
    python3 art/pictures.py folder-with-screens folder-for-pictures      (needs rsvg-convert)

The screenshots are called en-1.png, en-2.png... and es-1.png, es-2.png..., in the order of WORDS below.
"""
import base64
import os
import struct
import subprocess
import sys

import icon
from icon import CAP, GOLD, PAPER, PINK, PLUM, word, width

PALE = "#FFF3F6"

WORDS = {
    "en": ["TAP. LIGHT.|THAT'S IT.", "SOS|IN REAL MORSE", "STROBE|AT YOUR SPEED", "NO FLASH?|USE THE SCREEN",
           "DARK OR WHITE|IN ONE TAP", "STRAIGHT FROM|YOUR HOME SCREEN", "AND YES,|IT'S A PROTEST"],
    "es": ["TOCA. LUZ.|Y YA ESTÁ.", "SOS EN MORSE|DE VERDAD", "ESTROBO|A TU RITMO", "¿SIN FLASH?|USA LA PANTALLA",
           "OSCURO O BLANCO|EN UN TOQUE", "DESDE TU|PANTALLA DE INICIO", "Y SÍ,|ES UNA PROTESTA"],
}
SHEETS = [(PINK, PLUM), (GOLD, PLUM), (PLUM, GOLD), (PINK, PLUM), (GOLD, PLUM), (PLUM, PINK), (PINK, PLUM)]


def size(png):
    with open(png, "rb") as f:
        return struct.unpack(">II", f.read(24)[16:])


def picture(png, x, y, w, corner, frame, color):
    pw, ph = size(png)
    h = w * ph / pw
    with open(png, "rb") as f:
        data = base64.b64encode(f.read()).decode()
    return ('<rect x="%g" y="%g" width="%g" height="%g" rx="%g" fill="%s"/>'
            '<clipPath id="s%d"><rect x="%g" y="%g" width="%g" height="%g" rx="%g"/></clipPath>'
            '<image clip-path="url(#s%d)" x="%g" y="%g" width="%g" height="%g" href="data:image/png;base64,%s"/>'
            % (x - frame, y - frame, w + frame * 2, h + frame * 2, corner + frame, color,
               x, x, y, w, h, corner, x, x, y, w, h, data))


def text(line, x, top, cap, color, lean=0):
    return '<path transform="rotate(%g %g %g)" fill="%s" d="%s"/>' % (lean, x, top, color, word(line, x, top, cap))


def fit(line, room, most):
    return min(most, room / width(line) * CAP)


def save(svg, w, h, target):
    os.makedirs(os.path.dirname(target) or ".", exist_ok=True)
    whole = ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %d %d" width="%d" height="%d">%s</svg>' % (w, h, w, h, svg))
    done = subprocess.run(["rsvg-convert", "--unlimited", "-w", str(w), "-h", str(h), "-o", target], input=whole.encode())
    if done.returncode:
        raise SystemExit(target)


def banner(w, h, target):
    """The flashlight lies on its side and throws the name of the app across the picture."""
    k, m = h / 500, h / 2
    lens, wide, open_ = 176 * k, 88 * k, .98  # where it ends, half its height, and how fast the beam opens
    far = h * 1.4
    beam = "M%g,%gL%g,%gH%gV%gH%gL%g,%gz" % (lens, m - wide, lens + far, m - wide - far * open_, w, m + wide + far * open_,
                                            lens + far, lens, m + wide)
    head = lens - 13 * k
    torch = "M%g,%gV%gL%g,%gH0V%gH%gz" % (head, m - wide, m + wide, head - 62 * k, m + 47 * k, m - 47 * k, head - 62 * k)
    switch = "M%g,%gh%gv%gh-%gz" % (26 * k, m - 16 * k, 38 * k, 32 * k, 38 * k)
    out = ('<path fill="%s" d="M0,0H%dV%dH0z"/><path fill="%s" d="%s"/><path fill="%s" d="%s"/><path fill="%s" d="%s"/>'
           % (PAPER, w, h, GOLD, beam, PINK, torch, PLUM, switch))
    left, room = lens + 112 * k, w - lens - 112 * k - 48 * k
    lines = ["NO ADS", "FLASHLIGHT", "LINTERNA SIN ANUNCIOS"]
    caps = [room / width(t) * CAP for t in lines]
    gap = 30 * k
    shrink = min(1, (h * .80 - gap * 2) / sum(caps))
    caps = [cap * shrink for cap in caps]
    y = m - (sum(caps) + gap * 2) / 2
    for t, cap in zip(lines, caps):
        out += text(t, left + room * shrink / 2, y, cap, PLUM)
        y += cap + gap
    save(out, w, h, target)


def sheet(lang, n, screen, target):
    """One store picture: two lines of big letters and the phone."""
    w, h = 1080, 1920
    back, front = SHEETS[n]
    lines = WORDS[lang][n].split("|")
    out = '<path fill="%s" d="M0,0H%dV%dH0z"/>' % (back, w, h)
    y = 84
    for line in lines:
        cap = fit(line, w - 150, 96)
        out += text(line, w / 2, y, cap, front, -1.2)
        y += cap + 34
    out += picture(screen, 190, y + 40, 700, 52, 16, PLUM if back != PLUM else "#4A3654")
    save(out, w, h, target)


def main():
    screens, out = sys.argv[1:]
    banner(1024, 500, os.path.join(out, "feature-1024x500.png"))
    banner(1280, 640, os.path.join(out, "social-1280x640.png"))
    for name, source in (("icon-512", "icon-512"), ("icon-512-no-text", "icon-plain")):
        subprocess.run(["rsvg-convert", "-w", "512", "-h", "512", os.path.join(icon.HERE, source + ".svg"),
                        "-o", os.path.join(out, name + ".png")], check=True)
    for lang in WORDS:
        for n in range(len(WORDS[lang])):
            screen = os.path.join(screens, "%s-%d.png" % (lang, n + 1))
            if os.path.exists(screen):
                sheet(lang, n, screen, os.path.join(out, lang, "%d.png" % (n + 1)))


if __name__ == "__main__":
    main()
