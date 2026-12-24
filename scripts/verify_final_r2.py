#!/usr/bin/env python3
import os, re, subprocess, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))
OUT = f"{ROOT}/reviews/final_r2"
os.makedirs(OUT, exist_ok=True)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", "emulator-5554", *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def shot(name, min_kb=110):
    for _ in range(4):
        png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
        if len(png) >= min_kb * 1024:
            break
        time.sleep(3)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT {name} ({len(png)} B)", flush=True)

def xml_dump():
    try:
        adb("shell", "uiautomator", "dump", "/sdcard/_vf.xml", timeout=15)
        return adb("shell", "cat", "/sdcard/_vf.xml", timeout=10)
    except Exception:
        return ""

def tap_desc(desc):
    xml = xml_dump()
    for m in re.finditer(r'<node[^>]*>', xml):
        tag = m.group(0)
        cm = re.search(r'content-desc="([^"]*)"', tag)
        tm = re.search(r'text="([^"]*)"', tag)
        c = cm.group(1) if cm else ""
        t = tm.group(1) if tm else ""
        if c == desc or t == desc:
            nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', tag).group(1))]
            adb("shell", "input", "tap", str((nums[0]+nums[2])//2), str((nums[1]+nums[3])//2))
            print(f"TAP {desc} at ({(nums[0]+nums[2])//2},{(nums[1]+nums[3])//2})", flush=True)
            return True
    print(f"MISS {desc}", flush=True)
    return False

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
print(adb("install", "-r", f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk", timeout=120))

# 1. Deterministic slot A (final VariantR21) states
for sc in ["done", "stream", "connect", "hero"]:
    adb("shell", "am", "force-stop", "app.prism.compare")
    time.sleep(1)
    adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity", "--es", "slot", "A", "--es", "scenario", sc)
    time.sleep(6)
    shot(f"final_slot_{sc}")

# 2. Real MainActivity live demo flow
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(6)
shot("final_live_streaming")
time.sleep(15)
shot("final_live_done")

# 3. Toggle blind mode via top-bar ABC action
tap_desc("Blind mode")
time.sleep(2)
shot("final_blind_mode")
tap_desc("Reveal model names")
time.sleep(1.5)

# 4. Open Judge sheet and run demo judge
tap_desc("Judge and synthesize")
time.sleep(2.5)
shot("final_judge_sheet_open")
tap_desc("Run judge")
time.sleep(6)
shot("final_judge_result")
tap_desc("Close")
time.sleep(1.5)

# 5. Open Insights chip
tap_desc("Insights")
time.sleep(2.5)
shot("final_insights_sheet")
adb("shell", "input", "keyevent", "4")
time.sleep(1.5)

# 6. Search toggle + type
tap_desc("Find in answers")
time.sleep(1.5)
shot("final_search_open")
adb("shell", "input", "keyevent", "4")
time.sleep(1)

# 7. History via More menu
tap_desc("More actions")
time.sleep(1.2)
tap_desc("History")
time.sleep(2.5)
shot("final_history_sheet")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# 8. Connect via Accounts
tap_desc("Accounts")
time.sleep(2.5)
shot("final_connect_real")

adb("shell", "emu", "kill")
time.sleep(3)
print("VERIFY_FINAL_R2_DONE")
