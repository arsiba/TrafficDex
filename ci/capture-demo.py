"""Capture only the demo of the released APK on a clean CI emulator."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

out = Path("screenshots")
out.mkdir(exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *map(str, args)], timeout=25)


def snapshot(name):
    time.sleep(0.7)
    image = adb("exec-out", "screencap", "-p")
    assert image.startswith(b"\x89PNG")
    (out / f"{name}.png").write_bytes(image)
    print("Captured", name)


def find(label, scroll=False):
    for attempt in range(6):
        time.sleep(0.5)
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/demo.xml")
            root = ET.fromstring(adb("exec-out", "cat", "/sdcard/demo.xml"))
        except (ET.ParseError, subprocess.CalledProcessError):
            continue
        for node in root.iter("node"):
            if node.get("package") != "io.github.trafficdex.app":
                continue
            if node.get("text") == label:
                x, y, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                if right > x and bottom > y:
                    return (x + right) // 2, (y + bottom) // 2
        if scroll:
            adb("shell", "input", "swipe", 500, 1770, 500, 1170, 400)
    snapshot("unexpected")
    raise RuntimeError(f"Missing demo control {label}")


def tap(label, scroll=False):
    adb("shell", "input", "tap", *find(label, scroll))


time.sleep(3)
tap("Demo starten")
find("Fund #1")
snapshot("tour")
for number in range(2, 8):
    tap("Nächster Fund", scroll=True)
    adb("shell", "input", "swipe", 520, 600, 520, 1900, 300)
    find(f"Fund #{number}")
    if number in (3, 6):
        snapshot({3: "bus", 6: "tram"}[number])

for tab, title, filename in [
    ("Album", "Deine Sammlung", "album"),
    ("Erfolge", "Deine Erfolge", "erfolge"),
    ("Rekorde", "Höchstes gemeldetes Tempo", "rekorde"),
]:
    tap(tab)
    find(title)
    snapshot(filename)
