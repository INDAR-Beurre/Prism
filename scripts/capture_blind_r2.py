#!/usr/bin/env python3
import json, os, random, shutil, subprocess, sys, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))

OUT = f"{ROOT}/reviews/blind_round2"
RAW = f"{OUT}/raw"
os.makedirs(RAW, exist_ok=True)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", "emulator-5554", *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def kill_emulator():
    try:
        out = subprocess.run([ADB, "devices"], env=ENV, capture_output=True, text=True, timeout=10).stdout.splitlines()[1:]
        for line in out:
            p = line.split()
            if p and p[0].startswith("emulator-"):
                subprocess.run([ADB, "-s", p[0], "emu", "kill"], env=ENV, capture_output=True, timeout=10)
    except Exception:
        pass
    time.sleep(4)

if "--skip-build" not in sys.argv:
    kill_emulator()
    subprocess.run(["./gradlew", "--stop"], cwd=ROOT, env=ENV, capture_output=True, timeout=60)
    r = subprocess.run(["./gradlew", ":app:assembleDebug", ":app:testDebugUnitTest", "--console=plain"], cwd=ROOT, env=ENV, capture_output=True, text=True, timeout=600)
    print(r.stdout[-1500:])
    if r.returncode != 0:
        print(r.stderr[-2000:]); sys.exit(r.returncode)
    subprocess.run(["./gradlew", "--stop"], cwd=ROOT, env=ENV, capture_output=True, timeout=60)

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
print(adb("install", "-r", f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk", timeout=120))

slots = ["A", "B", "C", "D", "E", "F"]
scenarios = ["done", "stream", "connect", "hero"]

for slot in slots:
    for sc in scenarios:
        path = f"{RAW}/{slot}_{sc}.png"
        ok = False
        for attempt in range(5):
            adb("shell", "am", "force-stop", "app.prism.compare")
            time.sleep(1.0)
            adb("shell", "wm", "dismiss-keyguard")
            adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity",
                "--es", "slot", slot, "--es", "scenario", sc, timeout=20)
            time.sleep(6.5)
            png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
            if len(png) > 120000:
                with open(path, "wb") as f:
                    f.write(png)
                print(f"OK {slot}_{sc}.png ({len(png)} B, try {attempt+1})", flush=True)
                ok = True
                break
            else:
                print(f"retry {slot}_{sc}: {len(png)}B", flush=True)
                time.sleep(3)
        if not ok:
            with open(path, "wb") as f:
                f.write(png)
            print(f"WARN low-size {slot}_{sc}: {len(png)}", flush=True)

kill_emulator()

secret_maps = {}
for j in range(1, 7):
    order = slots[:]
    random.shuffle(order)
    perm = {label: orig for label, orig in zip(slots, order)}
    secret_maps[f"judge_{j}"] = perm
    jdir = f"{OUT}/judge_{j}"
    if os.path.isdir(jdir):
        shutil.rmtree(jdir)
    os.makedirs(jdir, exist_ok=True)
    for label, orig in perm.items():
        for sc in scenarios:
            shutil.copyfile(f"{RAW}/{orig}_{sc}.png", f"{jdir}/{label}_{sc}.png")

with open(f"{OUT}/secret_judge_maps.json", "w") as f:
    json.dump(secret_maps, f, indent=2)
with open(f"{OUT}/source_slot_map.json", "w") as f:
    json.dump({"A": "r2_1", "B": "r2_2", "C": "r2_3", "D": "r2_4", "E": "r2_5", "F": "r2_6"}, f, indent=2)

print("BLIND_R2_FOLDERS_READY")
