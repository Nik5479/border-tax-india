#!/usr/bin/env bash
# BorderTax UI-test shot script — runs INSIDE the emulator job as one bash process.
# (android-emulator-runner executes each workflow `script:` line as a separate
# `sh -c`, so shell functions MUST live in this file, not in the workflow YAML.)
# Env from the job: CFG, DENSITY, FONT_SCALE, LOCALE.
# Takes a screenshot of every screen via the MainActivity intent extras
# (start_route / demo_rc / demo_quote / demo_pay) — no fragile adb taps.
set +e
adb wait-for-device
adb shell wm density "$DENSITY"
adb shell settings put system font_scale "$FONT_SCALE"
adb shell settings put system system_locales "$LOCALE"
sleep 5
adb shell settings put system font_scale "$FONT_SCALE"
adb shell wm size
adb shell wm density
adb shell settings get system font_scale
mkdir -p shots
adb install -r -g android/app/build/outputs/apk/debug/app-debug.apk

shot() {
  name="$1"; shift
  adb shell am force-stop com.bordertax.india
  adb shell am start -n com.bordertax.india/.MainActivity "$@"
  sleep 14
  adb exec-out screencap -p > "shots/${CFG}_${name}.png"
  ls -lh "shots/${CFG}_${name}.png"
}

shot home --es start_route home
shot rc --es start_route rc --es demo_rc GJ01AB1234
shot calculator --es start_route calculator
shot result --es start_route result --ez demo_quote true
shot result_pay --es start_route result --ez demo_quote true --ez demo_pay true
shot challan --es start_route challan --es demo_rc GJ01AB1234
shot rules --es start_route rules
shot receipts --es start_route receipts
shot help --es start_route help
shot about --es start_route about

# Home scrolled-down shot (tiles row 2 + Start button live below the fold on small
# screens and at 200% text) — small + text200 only.
if [ "$CFG" = "small" ] || [ "$CFG" = "text200" ]; then
  adb shell am force-stop com.bordertax.india
  adb shell am start -n com.bordertax.india/.MainActivity --es start_route home
  sleep 14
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
