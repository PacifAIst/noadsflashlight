#!/usr/bin/env python3
"""Takes the store screenshots on a real Android (13 or newer), in English and in Spanish.

Usage: photos.py app.apk folder-for-pictures [tablet]        and then art/pictures.py
"""
import struct
import sys
import time

from phone import APP, adb, problems, say, shell, shot, start, tap

apk, out = sys.argv[1:3]
tablet = "tablet" in sys.argv
start(out)

NAMES = {
    "en": ("en-US", "Flashlight", "SOS", "STROBE", "SCREEN", "Warm light", "Light or dark theme", "About this protest"),
    "es": ("es-ES", "Linterna", "SOS", "ESTROBO", "PANTALLA", "Luz cálida", "Tema claro u oscuro", "Sobre esta protesta"),
}


def demo(command):
    shell("am broadcast -a com.android.systemui.demo -e command " + command, ok=False)


def golden():
    """Is the sign lit in the middle of a flash?"""
    shell("screencap /data/local/tmp/raw")
    adb("pull", "/data/local/tmp/raw", "raw")
    with open("raw", "rb") as f:
        data = f.read()
    w, h = struct.unpack("<II", data[:8])
    x, y = (w // 4, h // 24) if w > h else (w // 2, h // 5 * 2)
    at = len(data) - w * h * 4 + (y * w + x) * 4
    return data[at] > 220 and data[at + 2] < 140


say(adb("install", "-r", apk, timeout=300).strip().split("\n")[-1])
shell("settings put system accelerometer_rotation 0")
shell("settings put global sysui_demo_allowed 1")
demo("exit")
demo("enter")
demo("clock -e hhmm 0941")
demo("battery -e level 100 -e plugged false")
demo("network -e wifi show -e level 4 -e fully true")
demo("network -e mobile hide")
demo("notifications -e visible false")

for lang, (locale, light, sos, strobe, lamp, warm, theme, about) in NAMES.items():
    shell("am force-stop " + APP)
    shell("cmd locale set-app-locales %s --user 0 --locales %s" % (APP, locale))
    shell("am start -W -n %s/.Main" % APP)
    time.sleep(3)
    tap(light)
    shot(lang + "-1")
    if tablet:
        tap(light)
        tap(theme)
        shot(lang + "-5")
        tap(theme)
        continue
    tap(sos)
    for _ in range(25):
        shot(lang + "-2")
        if golden():
            shot(lang + "-2")
            break
    tap(strobe)
    shot(lang + "-3")
    tap(light)
    tap(lamp)
    tap(warm)
    shot(lang + "-4")
    shell("input keyevent 4")
    time.sleep(1)
    tap(theme)
    shot(lang + "-5")
    tap(theme)
    tap(about)
    shot(lang + "-7")
    shell("input keyevent 4")
    time.sleep(1)

say("Problems:" if problems else "No problems.", *problems)
sys.exit(1 if problems else 0)
