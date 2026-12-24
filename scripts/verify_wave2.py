#!/usr/bin/env python3
import os, re, shutil, subprocess, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))
OUT = f"{ROOT}/reviews/critique_round2/screenshots"
os.makedirs(OUT, exist_ok=True)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", "emulator-5554", *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def shot(name):
    for _ in range(3):
        png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
        if len(png) > 100000:
            break
        time.sleep(3)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT {name} ({len(png)} B)", flush=True)

def xml_dump():
    try:
        adb("shell", "uiautomator", "dump", "/sdcard/_w2.xml", timeout=15)
        return adb("shell", "cat", "/sdcard/_w2.xml", timeout=10)
    except Exception:
        return ""

def tap_pred(pred, label):
    xml = xml_dump()
    for m in re.finditer(r'<node[^>]*>', xml):
        tag = m.group(0)
        tm = re.search(r'text="([^"]*)"', tag)
        cm = re.search(r'content-desc="([^"]*)"', tag)
        t = tm.group(1) if tm else ""
        c = cm.group(1) if cm else ""
        if pred(t, c):
            nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', tag).group(1))]
            x, y = (nums[0]+nums[2])//2, (nums[1]+nums[3])//2
            adb("shell", "input", "tap", str(x), str(y))
            print(f"TAP {label} at ({x},{y})", flush=True)
            return True
    print(f"MISS {label}", flush=True)
    return False

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
adb("install", "-r", f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk", timeout=120)

# 1. Slot W deterministic states
for sc, dark in [("done", False), ("stream", False), ("connect", False), ("done", True)]:
    adb("shell", "am", "force-stop", "app.prism.compare")
    time.sleep(1)
    args = ["shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity", "--es", "slot", "W", "--es", "scenario", sc]
    if dark: args += ["--ez", "dark", "true"]
    adb(*args)
    time.sleep(6)
    shot(f"w2_shell_{sc}" + ("_dark" if dark else ""))

# 2. Global Stop persistence across immediate process kill (Critic 3 repro)
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(3.5)
# tap global Stop in composer via content-desc
tap_pred(lambda t, c: "Stop all responses" in c, "global stop")
time.sleep(0.8)
# Immediately kill process without graceful shutdown to prove sync persistence
adb("shell", "am", "force-stop", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity")
time.sleep(7)
xml = xml_dump()
print("Stopped turn restored after force-stop? Stopped count:", xml.count("Stopped"), flush=True)
shot("w2_stopped_turn_persisted")

# 3. Follow-up turn -> turn history chips (Turn 1 / Latest) via composer input
tap_pred(lambda t, c: t == "Ask all three", "composer field")
time.sleep(0.8)
adb("shell", "input", "text", "Second%squestion%sabout%scost")
time.sleep(0.5)
# Tap Send content-desc (after dismiss IME to be safe)
adb("shell", "input", "keyevent", "111")
time.sleep(0.8)
tap_pred(lambda t, c: t == "Send" or c == "Send", "send follow-up")
time.sleep(18)
xml = xml_dump()
print("Turn chips present? Turn 1:", 'text="Turn 1"' in xml, "Latest:", 'text="Latest"' in xml, flush=True)
tap_pred(lambda t, c: t == "Turn 1", "view turn 1")
time.sleep(2)
shot("w2_turn_history_view")
tap_pred(lambda t, c: t == "Latest", "back to latest")
time.sleep(1.5)

# 4. Settings sheet fully expanded
tap_pred(lambda t, c: "Settings and history" in c, "settings button")
time.sleep(2.5)
shot("w2_settings_sheet")
adb("shell", "input", "keyevent", "4")
time.sleep(1.5)

# 5. OAuth strict state guard on missing state URL (device-side, no network needed)
adb("shell", "am", "force-stop", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "open", "connect")
time.sleep(5)
tap_pred(lambda t, c: t == "Sign in with ChatGPT", "chatgpt oauth")
time.sleep(6)
adb("shell", "input", "keyevent", "4")  # back from Custom Tab to sheet
time.sleep(2)
# find EditText inside sheet and type URL without state
xml = xml_dump()
et = re.search(r'<node[^>]*class="android.widget.EditText"[^>]*>', xml)
if et:
    nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', et.group(0)).group(1))]
    adb("shell", "input", "tap", str((nums[0]+nums[2])//2), str((nums[1]+nums[3])//2))
    time.sleep(0.8)
    adb("shell", "input", "text", "http://127.0.0.1:1455/auth/callback?code=fakeonly")
    time.sleep(0.5)
    adb("shell", "input", "keyevent", "111")  # hide IME so buttons visible
    time.sleep(1)
    shot("w2_oauth_sheet_keyboard")
    tap_pred(lambda t, c: t == "Complete sign-in", "complete sign-in missing state")
    time.sleep(3)
    xml2 = xml_dump()
    print("State guard triggered?", "state missing or mismatched" in xml2.lower() or "state" in xml2.lower(), flush=True)
    shot("w2_oauth_state_guard_error")

adb("shell", "emu", "kill")
time.sleep(3)
print("WAVE2_VERIFY_DONE")
