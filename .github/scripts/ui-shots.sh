#!/usr/bin/env bash
# BorderTax UI-test shot script — runs INSIDE the emulator job as one bash process.
# (android-emulator-runner executes each workflow `script:` line as a separate
# `sh -c`, so shell functions MUST live in this file, not in the workflow YAML.)
# Env from the job: CFG, DENSITY, FONT_SCALE, LOCALE.
# Takes a screenshot of every screen via the MainActivity intent extras
# (start_route / demo_rc / demo_quote / demo_pay) — no fragile adb taps.
#
# v4 — rounds 2-4 se seekha: onNewIntent+recreate() wala rasta TCG par
# unreliable hai (small/hindi/text130 me hierarchy me sirf Home hi aaya;
# pixel7 me 8/9 markers mile, challan kabhi nahi). Round 1 ka force-stop
# rasta navigation me PROVEN hai (alag screens render hui thi) — uski
# problem sirf boot ke dauraan cold start thi. Isliye v4: wapas force-stop
# per shot + 90s settle + warm-up + marker polling + marker milne ke BAAD
# 20s wait (swiftshader ko frame present karne do — marker hierarchy me
# aate hi screencap lene se purana Home frame capture hota tha).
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

# $1 = marker text — us screen ka unique text hierarchy me aane tak wait karo.
# Har try se pehle purani dump file hatao (stale dump se false match na ho),
# aur dump ka output log me dikhao (fail ho to dikhe). Max ~12 tries (~2.5 min).
wait_marker() {
  local marker="$1" i=0
  while [ $i -lt 12 ]; do
    adb shell rm -f /sdcard/window_dump.xml
    adb shell uiautomator dump /sdcard/window_dump.xml
    if adb shell test -f /sdcard/window_dump.xml && adb shell grep -Fqi "$marker" /sdcard/window_dump.xml 2>/dev/null; then
      echo "marker '$marker' found"
      return 0
    fi
    echo "waiting for marker '$marker' ($i/12)..."
    sleep 10; i=$((i+1))
  done
  echo "WARN: marker '$marker' NOT found after 12 tries"
  adb shell dumpsys window windows 2>/dev/null | grep -i "mCurrentFocus" | head -2
  adb shell pidof com.bordertax.india
  return 1
}

# 2) Warm-up launch — pehla cold start (dexopt + Compose init, TCG par slow) yahin
# absorb karo, taaki shot wala launch fast ho.
echo "warm-up launch..."
adb shell am start -n com.bordertax.india/.MainActivity --es start_route home
wait_marker "Travel Across India"
sleep 20

shot() {
  name="$1"; marker="$2"; shift 2
  # Force-stop: naya process + naya activity instance, extras onCreate me padhta hai.
  # (recreate() wala rasta TCG par unreliable nikla — rounds 2-4.)
  adb shell am force-stop com.bordertax.india
  adb shell am start -n com.bordertax.india/.MainActivity "$@"
  sleep 10
  wait_marker "$marker" || true
  # Marker milne ke baad bhi framebuffer peeche rehta hai (swiftshader lag) —
  # 20s ruk kar hi screencap lo, warna purana Home frame capture hota hai.
  sleep 20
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
  adb shell am force-stop com.bordertax.india
  adb shell am start -n com.bordertax.india/.MainActivity --es start_route home
  sleep 10
  wait_marker "Travel Across India" || true
  sleep 20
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
