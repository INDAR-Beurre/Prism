#!/usr/bin/env python3
"""Dismisses Android 'isn't responding' ANR dialogs by tapping 'Wait' (never closing System UI)."""
import re, subprocess, sys, time

ADB = "/home/alex/Android/Sdk/platform-tools/adb"
SERIAL = sys.argv[1] if len(sys.argv) > 1 else "emulator-5554"

def run(*args):
    return subprocess.run([ADB, "-s", SERIAL, *args], capture_output=True, text=True, timeout=20).stdout

def tap_bounds(bounds):
    nums = [int(x) for x in re.findall(r"\d+", bounds)]
    if len(nums) == 4:
        x = (nums[0] + nums[2]) // 2
        y = (nums[1] + nums[3]) // 2
        run("shell", "input", "tap", str(x), str(y))
        return True
    return False

def once():
    run("shell", "uiautomator", "dump", "/sdcard/_prism_ui.xml")
    xml = run("shell", "cat", "/sdcard/_prism_ui.xml")
    if "isn't responding" not in xml and "isn&#39;t responding" not in xml and "not responding" not in xml:
        return False
    # Find node with text="Wait" and clickable=true
    for m in re.finditer(r'<node[^>]*text="Wait"[^>]*>', xml):
        tag = m.group(0)
        b = re.search(r'bounds="([^"]+)"', tag)
        if b and tap_bounds(b.group(1)):
            return True
    # Fallback coordinates from 1080x2400 dialog layout
    run("shell", "input", "tap", "500", "1390")
    return True

if __name__ == "__main__":
    changed = False
    for _ in range(5):
        if not once():
            break
        changed = True
        time.sleep(1.5)
    print("ANR_DISMISSED" if changed else "NO_ANR")
