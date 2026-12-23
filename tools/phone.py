"""Small helpers to drive a phone or an emulator over adb. Used by try.py and photos.py."""
import os
import re
import struct
import subprocess
import time
import xml.etree.ElementTree as xml

APP = "io.github.pacifaist.noadsflashlight"
out = "."
report = None
problems = []


def start(folder):
    """Where the pictures and the report go."""
    global out, report
    out = folder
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


def shot(name):
    target = os.path.abspath(os.path.join(out, name + ".png"))
    shell("screencap -p /data/local/tmp/shot.png")
    adb("pull", "/data/local/tmp/shot.png", target)
    if os.path.getsize(target) < 2000:  # all black: the oldest emulators cannot see their own screen
        os.remove(target)
        adb("emu", "screenrecord", "screenshot", target, ok=False)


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
