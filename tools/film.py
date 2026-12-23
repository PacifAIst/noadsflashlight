#!/usr/bin/env python3
"""Films the app keeping the light on in the background. Google Play asks for such a video before it
lets an app use a foreground service. The app must be installed, on Android 13 or newer.

Usage: film.py folder
"""
import subprocess
import sys
import time

from phone import APP, adb, problems, say, screen, shell, start, tap

out = sys.argv[1]
start(out)


def text(words, wait=2.0):
    """Taps something in the system's own interface, by its text."""
    for what, x, y in screen():
        if what.lower() == words.lower():
            say("  tap", what, "at", x, y)
            shell("input tap %d %d" % (x, y))
            time.sleep(wait)
            return True
    say("  no", words, "in", [w for w, _, _ in screen() if w][:40])
    problems.append("no " + words)
    return False


shell("am broadcast -a com.android.systemui.demo -e command exit", ok=False)
shell("cmd locale set-app-locales %s --user 0 --locales en-US" % APP)
shell("pm grant %s android.permission.POST_NOTIFICATIONS" % APP)  # so that the notification can be seen
shell("settings put system show_touches 1")
shell("am force-stop " + APP)
shell("input keyevent 3")
time.sleep(2)
film = subprocess.Popen(["adb", "shell", "screenrecord --bit-rate 8000000 --time-limit 120 /data/local/tmp/film.mp4"])
time.sleep(2)

shell("am start -W -n %s/.Main" % APP)
time.sleep(2)
tap("Flashlight", 2.5)
shell("input keyevent 3")
time.sleep(2)
shell("cmd statusbar expand-notifications")
time.sleep(3)
text("Turn off", 3)
shell("cmd statusbar collapse")
time.sleep(1)
shell("am start -W -n %s/.Main" % APP)
time.sleep(2)
tap("SOS", 4)
shell("input keyevent 3")
time.sleep(2)
shell("cmd statusbar expand-notifications")
time.sleep(4)
shell("cmd statusbar collapse")
time.sleep(1)
shell("am start -W -n %s/.Main" % APP)
time.sleep(2)
tap("Flashlight", 3)

shell("pkill -INT screenrecord", ok=False)
film.wait(timeout=30)
time.sleep(2)
adb("pull", "/data/local/tmp/film.mp4", out + "/background-light.mp4")
say("Problems:" if problems else "No problems.", *problems)
