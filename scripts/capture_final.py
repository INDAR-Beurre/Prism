#!/usr/bin/env python3
import os, re, subprocess, sys, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
SERIAL = "emulator-5554"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))

OUT = f"{ROOT}/reviews/final"
os.makedirs(OUT, exist_ok=True)

def run(args, timeout=60):
    return subprocess.run(args, cwd=ROOT, env=ENV, capture_output=True, text=True, timeout=timeout)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", SERIAL, *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def shot(name, min_kb=120):
    for attempt in range(3):
        png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
        if len(png) >= min_kb * 1024:
            p = f"{OUT}/{name}.png"
            open(p, "wb").write(png)
            print(f"SHOT {name}.png ({len(png)} B)", flush=True)
            return True
        time.sleep(3)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT_WARN {name}.png ({len(png)} B)", flush=True)
    return False

def tap_text(label, exact=True):
    try:
        adb("shell", "uiautomator", "dump", "/sdcard/_ui.xml", timeout=15)
        xml = adb("shell", "cat", "/sdcard/_ui.xml", timeout=10)
        for m in re.finditer(r'<node[^>]*>', xml):
            tag = m.group(0)
            tm = re.search(r'text="([^"]*)"', tag)
            if not tm: continue
            t = tm.group(1)
            if (t == label) if exact else (label in t):
                b = re.search(r'bounds="([^"]+)"', tag)
                nums = [int(x) for x in re.findall(r"\d+", b.group(1))]
                x, y = (nums[0] + nums[2]) // 2, (nums[1] + nums[3]) // 2
                adb("shell", "input", "tap", str(x), str(y))
                print(f"TAP '{label}' at ({x},{y})")
                return True
    except Exception as e:
        print("tap_text err", label, e)
    print(f"TAP_MISS '{label}'")
    return False

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
apk = f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk"
print(adb("install", "-r", apk, timeout=120))

# A. Clean slot W deterministic captures (ProductionShell isolated)
for sc, dark in [("done", False), ("stream", False), ("connect", False), ("done", True)]:
    adb("shell", "am", "force-stop", "app.prism.compare")
    time.sleep(1)
    args = ["shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity",
            "--es", "slot", "W", "--es", "scenario", sc]
    if dark:
        args += ["--ez", "dark", "true"]
    adb(*args)
    time.sleep(6)
    name = f"shell_{sc}" + ("_dark" if dark else "")
    shot(name)

# B. Fresh real app first-run flow
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity")
time.sleep(7)
shot("app_1_first_run_connect")

# Tap Done with no accounts -> lands on Compare empty, then enable Demo via Accounts? Instead test OAuth launch from Google
tap_text("Sign in with Google")
time.sleep(7)
shot("app_2_google_oauth_browser")
adb("shell", "input", "keyevent", "4") # back from custom tab
time.sleep(2)
adb("shell", "input", "keyevent", "4") # dismiss OAuth sheet if open
time.sleep(1)
adb("shell", "input", "keyevent", "4") # back
time.sleep(2)

# Start fresh demo stream via real ViewModel intent
adb("shell", "am", "force-stop", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(4)
shot("app_3_live_streaming", min_kb=150)
time.sleep(11)
shot("app_4_live_done", min_kb=150)

# Test focus switching via Accounts bar -> tap Claude in bottom lens bar
tap_text("Claude")
time.sleep(2)
shot("app_5_focus_lens")
tap_text("All")
time.sleep(1.5)

# Test typing follow-up into composer
if tap_text("Ask all three"):
    time.sleep(1)
    adb("shell", "input", "text", "What%20about%20disk%20space?")
    time.sleep(0.5)
    adb("shell", "input", "keyevent", "66")
    time.sleep(3)
    shot("app_6_followup_sent")
    time.sleep(10)
    shot("app_7_followup_done")

# Open settings via gear button contentDescription
try:
    adb("shell", "uiautomator", "dump", "/sdcard/_ui.xml", timeout=15)
    xml = adb("shell", "cat", "/sdcard/_ui.xml", timeout=10)
    m = re.search(r'<node[^>]*content-desc="Settings and history"[^>]*>', xml)
    if m:
        nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', m.group(0)).group(1))]
        adb("shell", "input", "tap", str((nums[0]+nums[2])//2), str((nums[1]+nums[3])//2))
        time.sleep(2)
        shot("app_8_settings_sheet")
        adb("shell", "input", "keyevent", "4")
except Exception as e:
    print("settings open err", e)

# Open Accounts and enable OAuth copy-code flow for Claude -> sheet
adb("shell", "input", "keyevent", "4")
time.sleep(1)
adb("shell", "am", "force-stop", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "open", "connect")
time.sleep(5)
shot("app_9_accounts_demo")
tap_text("Sign in with Claude")
time.sleep(5)
shot("app_10_claude_oauth")

adb("shell", "input", "keyevent", "4")
time.sleep(1)
adb("shell", "input", "keyevent", "4")
time.sleep(1)
adb("shell", "emu", "kill")
time.sleep(3)
print("FINAL_CAPTURE_DONE")
