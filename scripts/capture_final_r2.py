#!/usr/bin/env python3
import os, subprocess, time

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

def shot(name):
    for _ in range(4):
        png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
        if len(png) > 110000:
            break
        time.sleep(3)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT {name} ({len(png)} B)", flush=True)

def tap(x, y):
    adb("shell", "input", "tap", str(x), str(y))

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
print(adb("install", "-r", f"{ROOT}/Prism-debug.apk", timeout=120))

# Deterministic shell frames
for sc in ["done", "stream", "connect", "hero"]:
    adb("shell", "am", "force-stop", "app.prism.compare")
    time.sleep(1)
    adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity", "--es", "slot", "A", "--es", "scenario", sc)
    time.sleep(6.5)
    shot(f"final_{sc}")

# Real MainActivity demo flow
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(6)
shot("live_streaming")
time.sleep(16)
shot("live_done")

# Judge
tap(688, 216)
time.sleep(2.5)
shot("sheet_judge_open")
tap(269, 2020)
time.sleep(6)
shot("sheet_judge_result")
tap(964, 326)
time.sleep(1.5)

# Insights
tap(377, 1820)
time.sleep(2.5)
shot("sheet_insights")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# Templates
tap(320, 2245)
time.sleep(2.5)
shot("sheet_templates")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# History via More menu (History is first item ~ y=350)
tap(990, 216)
time.sleep(1.2)
shot("more_menu")
tap(850, 350)
time.sleep(2.5)
shot("sheet_history")
adb("shell", "input", "keyevent", "4")
time.sleep(1.2)

# Connect via More -> Accounts (~ y=484)
tap(990, 216)
time.sleep(1)
tap(850, 484)
time.sleep(2.5)
shot("connect_real")

adb("shell", "emu", "kill")
time.sleep(3)
print("FINAL_R2_CAPTURE_DONE")
