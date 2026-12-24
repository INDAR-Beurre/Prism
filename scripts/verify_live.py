#!/usr/bin/env python3
import os, re, subprocess, time

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
SDK = "/home/alex/Android/Sdk"
ADB = f"{SDK}/platform-tools/adb"
SERIAL = "emulator-5554"
ENV = dict(os.environ, JAVA_HOME="/home/alex/.local/jdk-17", ANDROID_HOME=SDK,
           PATH=f"/home/alex/.local/jdk-17/bin:{SDK}/platform-tools:{SDK}/emulator:" + os.environ.get("PATH", ""))
OUT = f"{ROOT}/reviews/final"
os.makedirs(OUT, exist_ok=True)

def adb(*args, binary=False, timeout=30):
    r = subprocess.run([ADB, "-s", SERIAL, *args], env=ENV, capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def shot(name):
    png = adb("exec-out", "screencap", "-p", binary=True, timeout=20)
    open(f"{OUT}/{name}.png", "wb").write(png)
    print(f"SHOT {name} ({len(png)} B)", flush=True)

def nodes():
    try:
        adb("shell", "uiautomator", "dump", "/sdcard/_ui2.xml", timeout=15)
        return adb("shell", "cat", "/sdcard/_ui2.xml", timeout=10)
    except Exception:
        return ""

def tap_match(pred, desc):
    xml = nodes()
    for m in re.finditer(r'<node[^>]*>', xml):
        tag = m.group(0)
        tm = re.search(r'text="([^"]*)"', tag)
        cm = re.search(r'content-desc="([^"]*)"', tag)
        text = tm.group(1) if tm else ""
        cd = cm.group(1) if cm else ""
        if pred(text, cd):
            nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', tag).group(1))]
            x, y = (nums[0] + nums[2]) // 2, (nums[1] + nums[3]) // 2
            adb("shell", "input", "tap", str(x), str(y))
            print(f"TAP {desc} '{text or cd}' at ({x},{y})", flush=True)
            return True
    print(f"MISS {desc}", flush=True)
    return False

subprocess.run(["bash", f"{ROOT}/scripts/start_emulator.sh"], env=ENV, check=True, timeout=260)
adb("install", "-r", f"{ROOT}/app/build/outputs/apk/debug/app-debug.apk", timeout=120)

# 0. Dark theme status bar check (clean W slot dark)
adb("shell", "am", "force-stop", "app.prism.compare")
adb("shell", "am", "start", "-n", "app.prism.compare/app.prism.VariantRenderActivity", "--es", "slot", "W", "--es", "scenario", "done", "--ez", "dark", "true")
time.sleep(6)
shot("v2_shell_dark_fixed_status")

# 1. Fresh app, finish Chrome welcome once, then test OAuth Custom Tabs
adb("shell", "pm", "clear", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity")
time.sleep(6)

# Sign in with Google -> Chrome welcome first run
tap_match(lambda t, c: t == "Sign in with Google", "Google sign-in")
time.sleep(5)
# Finish Chrome first-run if present by choosing Use without an account
for _ in range(3):
    xml = nodes()
    if "Use without an account" in xml:
        tap_match(lambda t, c: t == "Use without an account", "Chrome without account")
        time.sleep(3)
        # Turn off welcome sync etc -> tap Done or Continue if present
        tap_match(lambda t, c: t in ("Done", "Continue", "No thanks"), "Chrome setup done")
        time.sleep(3)
    else:
        break
# Force reopen Google OAuth Custom Tab fresh
adb("shell", "am", "force-stop", "app.prism.compare")
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "open", "connect")
time.sleep(5)
tap_match(lambda t, c: t == "Sign in with Google", "Google sign-in after chrome setup")
time.sleep(10)
shot("v2_oauth_google_page")
adb("shell", "input", "keyevent", "4") # back from Chrome
time.sleep(3)
shot("v2_oauth_google_sheet_return")
# Cancel OAuth sheet cleanly
tap_match(lambda t, c: t == "Cancel", "cancel oauth sheet")
time.sleep(1.5)

# Claude copy-code flow -> verify claude.ai authorize URL loads
tap_match(lambda t, c: t == "Sign in with Claude", "Claude sign-in")
time.sleep(4)
shot("v2_oauth_claude_sheet_and_tab")
# Switch to copy-code mode via sheet button (custom tab may be on top -> press back to app sheet first)
adb("shell", "input", "keyevent", "4")
time.sleep(2)
tap_match(lambda t, c: t.startswith("Switch to copy-code"), "switch copy code")
time.sleep(7)
shot("v2_oauth_claude_copycode_page")
adb("shell", "input", "keyevent", "4")
time.sleep(2)
# Paste bogus code to test real token endpoint error surface
tap_match(lambda t, c: t == "Cancel", "cancel claude sheet")
time.sleep(1.5)

# Test API key save into Keystore + real OpenAI HTTP 401 error handling
# Scroll to see ChatGPT or find its Use API key (need scroll on Connect)
# ChatGPT card is first; find "Use API key instead" — may be below fold so swipe up
adb("shell", "input", "swipe", "540", "1700", "540", "700", "400")
time.sleep(1.5)
tap_match(lambda t, c: t == "Use API key instead", "expand chatgpt api key field")
time.sleep(1.5)
# Tap label / placeholder inside field
xml = nodes()
m = re.search(r'<node[^>]*text="API key"[^>]*>', xml) or re.search(r'<node[^>]*class="android.widget.EditText"[^>]*>', xml)
if m:
    nums = [int(x) for x in re.findall(r"\d+", re.search(r'bounds="([^"]+)"', m.group(0)).group(1))]
    adb("shell", "input", "tap", str((nums[0]+nums[2])//2), str((nums[1]+nums[3])//2))
    time.sleep(0.8)
    adb("shell", "input", "text", "sk-prism-fake-key-1234567890")
    time.sleep(0.5)
    # Hide IME before tapping Save key
    adb("shell", "input", "keyevent", "111") # ESC / close keyboard
    time.sleep(1)
    tap_match(lambda t, c: t == "Save key", "save chatgpt fake key")
    time.sleep(3)
    # Scroll back to top
    adb("shell", "input", "swipe", "540", "800", "540", "1800", "400")
    time.sleep(1.5)
    shot("v2_apikey_saved_keystore")
    # Tap Test connection -> will make REAL network request to api.openai.com with dummy key
    tap_match(lambda t, c: t == "Test connection", "test real openai connection")
    time.sleep(10)
    shot("v2_apikey_test_real_401_snackbar")

# Turn on Demo for other two & send prompt with ChatGPT failing real HTTP call -> lane error state
tap_match(lambda t, c: t == "Done", "done back to compare")
time.sleep(2)
# Send a prompt via demo_stream scenario (demo mode enabled for unconnected Claude/Gemini, ChatGPT uses saved fake key -> real 401!)
adb("shell", "am", "force-stop", "app.prism.compare")
time.sleep(1)
adb("shell", "am", "start", "-n", "app.prism.compare/.MainActivity", "--es", "scenario", "demo_stream")
time.sleep(16)
shot("v2_live_real_401_and_demo_streams")

# Also disconnect fake key via clean reinstall for clean state at end
adb("shell", "emu", "kill")
time.sleep(3)
print("VERIFY_LIVE_DONE")
