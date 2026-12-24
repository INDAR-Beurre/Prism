#!/usr/bin/env python3
import os, re, subprocess, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))
OUT = f"{ROOT}/reviews/critique_r2/screenshots"
os.makedirs(OUT, exist_ok=True)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", "emulator-5554", *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def shot(name):
    for _ in range(4):
        png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
        if len(png) > 110000:
            break
        time.sleep(3)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT {name} ({len(png)} B)", flush=True)

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
print(adb("install", "-r", f"{ROOT}/Prism-debug.apk", timeout=120))

# Deterministic shell states via slot A (VariantR21 final)
for sc in ["done", "stream", "connect", "hero"]:
    adb("shell", "am", "force-stop", "app.prism.compare")
    time.sleep(1)
    adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity", "--es", "slot", "A", "--es", "scenario", sc)
    time.sleep(6.5)
    shot(f"final_{sc}")

# Real MainActivity flow with demo_stream
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(6)
shot("live_streaming")
time.sleep(15)
shot("live_done")

# Blind mode: top bar ABC at approx x=585,y=216 (1080x2400)
adb("shell", "input", "tap", "585", "216")
time.sleep(2)
shot("live_blind_mode")
adb("shell", "input", "tap", "585", "216")  # toggle back off
time.sleep(1.5)

# Judge sheet
adb("shell", "input", "tap", "688", "216")
time.sleep(2.5)
shot("sheet_judge")
# run judge button (we know approx from previous: 269,2020)
adb("shell", "input", "tap", "269", "2020")
time.sleep(5)
shot("sheet_judge_result")
adb("shell", "input", "tap", "964", "326")
time.sleep(1.5)

# Insights
adb("shell", "input", "tap", "377", "1820")
time.sleep(2.5)
shot("sheet_insights")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# Templates via composer template icon (3rd icon bottom-left of composer): approx x=320,y=2245
adb("shell", "input", "tap", "320", "2245")
time.sleep(2.5)
shot("sheet_templates")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# History via More menu (x=990,y=216) then menu item
adb("shell", "input", "tap", "990", "216")
time.sleep(1.2)
shot("more_menu")
# History is first menu item near top-right dropdown ~ (850, 420)
adb("shell", "input", "tap", "850", "420")
time.sleep(2.5)
shot("sheet_history")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# Accounts/Connect via More menu? Accounts is 2nd item ~ (850, 500)
adb("shell", "input", "tap", "990", "216")
time.sleep(1)
adb("shell", "input", "tap", "850", "500")
time.sleep(2.5)
shot("connect_real")

print("CAPTURE_DONE_EMULATOR_KEPT_RUNNING")
