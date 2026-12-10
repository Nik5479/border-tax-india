#!/usr/bin/env bash
# BorderTax UI-test shot script — runs INSIDE the emulator job as one bash process.
# (android-emulator-runner executes each workflow `script:` line as a separate
# `sh -c`, so shell functions MUST live in this file, not in the workflow YAML.)
# Env from the job: CFG, DENSITY, FONT_SCALE, LOCALE.
# Takes a screenshot of every screen via the MainActivity intent extras
# (start_route / demo_rc / demo_quote / demo_pay) — no fragile adb taps.
#
# v2 — round 1 (run 48486089743) se seekha: TCG software emulator par
# sys.boot_completed=1 ke baad bhi System UI ~2 minute tak start hoti rehti hai.
# Pehle wala script turant force-stop + relaunch karta tha (har shot cold start),
# isliye ~40/52 shots me sirf blank white screen / "Phone is starting..." /
# "System UI isn't responding" ANR dialog aaya — app kabhi dikha hi nahi.
# Isliye v2: (1) boot ke baad 90s settle, (2) ek warm-up launch + focus wait,
# (3) har shot par force-stop NAHI — `am start` naya activity instance banata hai
# jabki process warm rehta hai, (4) har shot se pehle focus verify karo.
# v3 — round 3 (run 48494959633) se seekha: onNewIntent+recreate() ke baad bhi
# har shot Home hi dikhata tha, kyunki shot() sirf 10s wait karta tha —
# TCG par recreate (Compose re-init + photo decode) usse slow hai, isliye
# screencap hamesha purane frame ka snapshot pakadta tha. Ab har shot
# uiautomator dump me us screen ka unique text milne tak wait karta hai.
set +e
adb wait-for-device

# 1) System UI ko settle hone do — boot_completed ke baad bhi launcher start ho raha hota hai.
echo "settling 90s after boot..."
sleep 90
adb shell wm density "$DENSITY"
adb shell settings put system font_scale "$FONT_SCALE"
adb shell settings put system system_locales "$LOCALE"
sleep 20
adb shell settings put system font_scale "$FONT_SCALE"
adb shell wm density
adb shell settings get system font_scale
mkdir -p shots
adb install -r -g android/app/build/outputs/apk/debug/app-debug.apk

# $1 = max seconds — com.bordertax.india focused window hone ka wait karo.
wait_focus() {
  local tries=$(( $1 / 5 )) i=0
  while [ $i -lt $tries ]; do
    if adb shell dumpsys window windows 2>/dev/null | grep -i "mCurrentFocus" | grep -qi "bordertax"; then
      return 0
    fi
    sleep 5; i=$((i+1))
  done
  echo "WARN: app not focused after ${1}s"
  return 1
}

# 2) Warm-up launch — pehla cold start (dexopt + Compose init, TCG par slow) yahin
# absorb karo, taaki shot wala launch fast ho.
echo "warm-up launch..."
adb shell am start -n com.bordertax.india/.MainActivity --es start_route home
wait_focus 150
sleep 20

shot() {
  name="$1"; marker="$2"; shift 2
  # NO force-stop: `am start` warm process me naya instance banata hai (fast first frame).
  adb shell am start -n com.bordertax.india/.MainActivity "$@"
  # recreate() slow hai (TCG) — us screen ka unique text hierarchy me aane tak wait karo.
  sleep 15
  i=0
  while [ $i -lt 10 ]; do
    adb shell uiautomator dump /sdcard/window_dump.xml >/dev/null 2>&1
    if adb shell grep -Fqi "$marker" /sdcard/window_dump.xml 2>/dev/null; then
      echo "shot $name: marker '$marker' found"
      break
    fi
    echo "shot $name: waiting for marker '$marker' ($i/10)..."
    sleep 10; i=$((i+1))
  done
  sleep 3
  adb exec-out screencap -p > "shots/${CFG}_${name}.png"
  ls -lh "shots/${CFG}_${name}.png"
}

shot home "Travel Across India" --es start_route home
shot rc "RC Number Search" --es start_route rc --es demo_rc GJ01AB1234
shot calculator "Border Tax Calculator" --es start_route calculator
shot result "Tax Calculation Complete" --es start_route result --ez demo_quote true
shot result_pay "Demo Payment" --es start_route result --ez demo_quote true --ez demo_pay true
shot challan "Challan Check (Demo)" --es start_route challan --es demo_rc GJ01AB1234
shot rules "State Wise Tax Rules" --es start_route rules
shot receipts "BTD/2026" --es start_route receipts
shot help "Need Help?" --es start_route help
shot about "About BorderTax India" --es start_route about

# Home scrolled-down shot (tiles row 2 + Start button live below the fold on small
# screens and at 200% text) — small + text200 only.
if [ "$CFG" = "small" ] || [ "$CFG" = "text200" ]; then
  adb shell am start -n com.bordertax.india/.MainActivity --es start_route home
  sleep 15
  i=0
  while [ $i -lt 10 ]; do
    adb shell uiautomator dump /sdcard/window_dump.xml >/dev/null 2>&1
    if adb shell grep -Fqi "Travel Across India" /sdcard/window_dump.xml 2>/dev/null; then break; fi
    sleep 10; i=$((i+1))
  done
  sleep 3
  if [ "$CFG" = "small" ]; then
    adb shell input swipe 160 500 160 150 400
  else
    adb shell input swipe 540 1800 540 600 400
  fi
  sleep 3
  adb exec-out screencap -p > "shots/${CFG}_home_scrolled.png"
  ls -lh "shots/${CFG}_home_scrolled.png"
fi
ls -lh shots/
