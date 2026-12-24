#!/usr/bin/env bash
# Boots the API 34 emulator with hardware GPU on the user's Xwayland display (fast AGSL glass rendering, no ANRs).
set -e
export ANDROID_HOME=/home/alex/Android/Sdk
export PATH=$ANDROID_HOME/platform-tools:$PATH
export DISPLAY=:1
export XAUTHORITY=/run/user/1000/xauth_XtCazO
export XDG_RUNTIME_DIR=/run/user/1000
export WAYLAND_DISPLAY=wayland-0

# Stop any running emulator instances gracefully
"$ANDROID_HOME/platform-tools/adb" devices | awk '/emulator-/ {print $1}' | while read -r d; do
  "$ANDROID_HOME/platform-tools/adb" -s "$d" emu kill 2>/dev/null || true
done
sleep 4
python3 - <<'PY'
import os, time
for e in os.listdir("/proc"):
    if e.isdigit():
        try:
            c = open(f"/proc/{e}/cmdline","rb").read().replace(b"\0",b" ").decode()
            if "qemu-system-x86_64" in c and "python3" not in c and "bash" not in c:
                os.kill(int(e), 9)
        except Exception:
            pass
PY
rm -f ~/.android/avd/Google_Play_Android_14.avd/*.lock 2>/dev/null || true

setsid nohup "$ANDROID_HOME/emulator/emulator" \
  -avd Google_Play_Android_14 \
  -no-audio -no-boot-anim \
  -gpu host \
  -memory 2048 -cores 4 -no-snapshot \
  > /tmp/emulator.log 2>&1 < /dev/null &
disown || true

"$ANDROID_HOME/platform-tools/adb" wait-for-device
for i in $(seq 1 90); do
  BOOT=$("$ANDROID_HOME/platform-tools/adb" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)
  if [ "$BOOT" = "1" ]; then
    # Let post-boot dexopt/services settle on hardware GPU
    sleep 25
    "$ANDROID_HOME/platform-tools/adb" shell settings put system screen_off_timeout 1800000
    "$ANDROID_HOME/platform-tools/adb" shell wm dismiss-keyguard
    "$ANDROID_HOME/platform-tools/adb" shell input keyevent KEYCODE_WAKEUP
    "$ANDROID_HOME/platform-tools/adb" shell input keyevent 82
    "$ANDROID_HOME/platform-tools/adb" shell input swipe 540 1900 540 400 200
    "$ANDROID_HOME/platform-tools/adb" shell am force-stop app.prism.compare
    echo "EMULATOR_READY_HW"
    exit 0
  fi
  sleep 2
done
echo "EMULATOR_TIMEOUT"
exit 1
