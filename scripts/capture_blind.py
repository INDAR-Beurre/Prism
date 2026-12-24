#!/usr/bin/env python3
import json, os, random, shutil, subprocess, sys, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
SERIAL = "emulator-5554"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))

OUT = f"{ROOT}/reviews/blind_round1"
RAW = f"{OUT}/raw"
os.makedirs(RAW, exist_ok=True)

def run(args, timeout=600):
    r = subprocess.run(args, cwd=ROOT, env=ENV, capture_output=True, text=True, timeout=timeout)
    if r.returncode != 0:
        print("FAILED:", " ".join(args), file=sys.stderr)
        print((r.stdout or "")[-2500:], file=sys.stderr)
    return r

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", SERIAL, *args], env=ENV, capture_output=True, timeout=timeout)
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
    run(["./gradlew", "--stop"], timeout=60)
    r = run(["./gradlew", ":app:assembleDebug", ":app:testDebugUnitTest", "--console=plain"], timeout=600)
    print(r.stdout[-2000:])
    if r.returncode != 0:
        sys.exit(r.returncode)
    run(["./gradlew", "--stop"], timeout=60)

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)

apk = f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk"
print(adb("install", "-r", apk, timeout=120))

slots = ["A", "B", "C", "D", "E", "F"]
scenarios = ["done", "stream", "connect"]

for slot in slots:
    for sc in scenarios:
        path = f"{RAW}/{slot}_{sc}.png"
        ok = False
        for attempt in range(4):
            adb("shell", "am", "force-stop", "app.prism.compare")
            time.sleep(1.0)
            adb("shell", "wm", "dismiss-keyguard")
            adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity",
                "--es", "slot", slot, "--es", "scenario", sc, timeout=20)
            time.sleep(6)
            png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
            # Splash screens compress to <60KB; real app frames are 200-600KB
            if len(png) > 130000:
                with open(path, "wb") as f:
                    f.write(png)
                print(f"OK {slot}_{sc}.png ({len(png)} bytes, try {attempt+1})", flush=True)
                ok = True
                break
            else:
                print(f"Retry {slot}_{sc}: small frame {len(png)}B", flush=True)
                time.sleep(3)
        if not ok:
            with open(path, "wb") as f:
                f.write(png)
            print(f"WARNING low-size capture kept for {slot}_{sc}: {len(png)}", flush=True)

kill_emulator()

# Build 6 per-judge shuffled folders
secret_maps = {}
judge_paths = []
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
    judge_paths.append(jdir)

with open(f"{OUT}/secret_judge_maps.json", "w") as f:
    json.dump(secret_maps, f, indent=2)
with open(f"{OUT}/source_slot_map.json", "w") as f:
    json.dump({"A": "v1", "B": "v2", "C": "v3", "D": "v4", "E": "v5", "F": "v6"}, f, indent=2)

print("BLIND_FOLDERS_READY")
for p in judge_paths:
    print(p)
