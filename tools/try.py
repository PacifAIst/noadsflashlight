#!/usr/bin/env python3
"""Tries the app on whatever Android is connected: installs it, taps every button, turns the phone,
throws a few hundred random events at it, and takes pictures. Fails if the app ever crashes.

Usage: try.py app.apk folder-for-pictures
"""
import os
import re
import struct
import subprocess
import sys
import time
import xml.etree.ElementTree as xml

APP = "io.github.pacifaist.noadsflashlight"
apk, out = sys.argv[1:]
os.makedirs(out, exist_ok=True)
report = open(os.path.join(out, "report.txt"), "w")


def say(*words):
    line = " ".join(str(w) for w in words)
    print(line, flush=True)
    report.write(line + "\n")
    report.flush()


def adb(*args, ok=True, timeout=120):
    done = subprocess.run(("adb",) + args, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=timeout)
    text = done.stdout.decode("utf-8", "replace").replace("\r\n", "\n")
    if ok and done.returncode:
        raise SystemExit("adb %s: %s" % (" ".join(args), text))
    return text


def shell(command, **k):
    return adb("shell", command, **k)


SDK = int(shell("getprop ro.build.version.sdk"))


def shot(name):
    shell("screencap -p /data/local/tmp/shot.png")
    adb("pull", "/data/local/tmp/shot.png", os.path.join(out, name + ".png"))


def screen():
    """What is on the screen: [(description or text, x, y)]."""
    for _ in range(5):
        shell("rm /data/local/tmp/ui.xml", ok=False)
        shell("uiautomator dump /data/local/tmp/ui.xml", ok=False)
        text = shell("cat /data/local/tmp/ui.xml", ok=False)
        if "<hierarchy" in text:
            break
        time.sleep(2)
    found = []
    try:
        for node in xml.fromstring(text[text.index("<"):]).iter("node"):
            l, t, r, b = map(int, re.findall(r"-?\d+", node.get("bounds")))
            found.append((node.get("content-desc") or node.get("text") or "", (l + r) // 2, (t + b) // 2))
    except (ValueError, xml.ParseError):
        say("  could not read the screen:", text[:200])
    return found


def corner():
    """The color near the bottom left corner, where there is only background."""
    shell("screencap /data/local/tmp/raw")
    adb("pull", "/data/local/tmp/raw", "raw")
    with open("raw", "rb") as f:
        data = f.read()
    w, h = struct.unpack("<II", data[:8])
    at = len(data) - w * h * 4 + ((h * 3 // 5) * w + 2) * 4
    return tuple(data[at:at + 3])


def tap(name, wait=1.5):
    for what, x, y in screen():
        if what == name or what.startswith(name + ","):
            say("  tap", what, "at", x, y)
            shell("input tap %d %d" % (x, y))
            time.sleep(wait)
            return True
    say("  no button called", name, "in", [w for w, _, _ in screen()])
    problems.append("no button called " + name)
    return False


def shining():
    """True while our service is in the foreground, that is, while the LED is on."""
    return "isForeground=true" in shell("dumpsys activity services " + APP, ok=False)


def crashes():
    log = shell("logcat -d -v brief", ok=False)
    bad = []
    lines = log.split("\n")
    for i, line in enumerate(lines):
        if "FATAL EXCEPTION" in line or "ANR in " + APP in line or "VerifyError" in line:
            near = "\n".join(lines[i:i + 25])
            if APP in near:
                bad.append(near)
    return bad


problems = []
say("Android", shell("getprop ro.build.version.release").strip(), "API", SDK)
shell("logcat -c", ok=False)
say(adb("install", "-r", apk, timeout=300).strip().split("\n")[-1])
if SDK >= 17:
    shell("settings put system accelerometer_rotation 0", ok=False)

say(shell("am start -W -n %s/.Main" % APP))
time.sleep(3)
shell("input keyevent 82", ok=False)  # past the lock screen, on old versions
time.sleep(1)
shot("1-off")

tap("Flashlight")
led = shining()
say("  LED:", led)
shot("2-on")
if led:
    if SDK >= 23:
        say("  " + "\n  ".join(l.strip() for l in shell("dumpsys media.camera", ok=False).split("\n") if "orch" in l)[:600])
    shell("input keyevent 3")  # home
    time.sleep(2)
    if not shining():
        problems.append("the light went out when the app went to the background")
    shell("am start -n %s/.Main" % APP)
    time.sleep(1.5)
    tap("Flashlight")
    if shining():
        problems.append("the light does not go out")
    tap("SOS", 3)
    shot("3-sos")
    tap("STROBE")
    shot("4-strobe")
    tap("Flashlight")
else:
    say("  no LED here, so the screen is the lamp")
    shell("input keyevent 4")  # back
    time.sleep(1)

tap("SCREEN")
shot("5-screen")
shell("input keyevent 4")
time.sleep(1)
tap("Light or dark theme")
shot("6-white")
if SDK >= 19:  # screenshots come out black in the Android 4.1 emulator
    say("  background:", corner())
    if corner() != (255, 255, 255):
        problems.append("the theme did not turn white")
        say("  on screen:", screen())
        tap("Light or dark theme")
        say("  background after a second tap:", corner())
tap("About this protest")
shot("7-protest")
shell("input keyevent 4")
time.sleep(1)
if SDK >= 17:
    shell("settings put system user_rotation 1")
    time.sleep(3)
    shot("8-turned")
    shell("settings put system user_rotation 0")
    time.sleep(2)
tap("Light or dark theme")

say("Five hundred random events")
shell("monkey -p %s --throttle 40 --pct-syskeys 0 --ignore-security-exceptions 500" % APP, ok=False, timeout=300)
time.sleep(2)

for crash in crashes():
    problems.append(crash)
with open(os.path.join(out, "log.txt"), "w") as f:
    f.write("\n".join(l for l in shell("logcat -d", ok=False).split("\n")
                      if "noads" in l.lower() or "AndroidRuntime" in l or "VFY" in l or "dalvikvm" in l)[-60000:])
say("Problems:" if problems else "No problems.")
for p in problems:
    say(p)
sys.exit(1 if problems else 0)
