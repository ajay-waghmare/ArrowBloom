#!/usr/bin/env bash
# Raw + framed Store captures for 7-inch (1200x1920) and 10-inch (1600x2560) en-US tablet sets.
# Requires a running AVD held in portrait; resets wm size/density cleanly on exit or failure.
set -euo pipefail

if [ ! -x "${ANDROID_HOME:-D:/DevTools/Android/Sdk}/platform-tools/adb.exe" ] && [ -n "${LOCALAPPDATA:-}" ]; then
  _local_sdk="$(cygpath -m "$LOCALAPPDATA")/Android/Sdk"
  if [ -x "$_local_sdk/platform-tools/adb.exe" ]; then
    export ANDROID_HOME="$_local_sdk"
  fi
fi

. "$(dirname "$0")/common.sh"

reset_display() {
  timeout 15 "$ADB" shell wm size reset > /dev/null 2>&1 || true
  timeout 15 "$ADB" shell wm density reset > /dev/null 2>&1 || true
}
trap reset_display EXIT

grab_to() {
  local dir="$1" name="$2"
  timeout 30 "$ADB" pull /sdcard/s.png "$(cygpath -m "$dir")/$name.png" > /dev/null 2>&1
  echo "  captured $name -> $dir/$name.png"
}

cap_to() {
  local dir="$1" name="$2"
  timeout 20 "$ADB" shell screencap -p /sdcard/s.png
  grab_to "$dir" "$name"
}

dismiss_anr() {
  dump || true
  local labels_txt
  labels_txt="$(labels 400 2>/dev/null || true)"
  if echo "$labels_txt" | grep -qi "isn't responding\|Close app"; then
    local xy
    xy=$(node "$HERE/uitap.js" "$WORK/ui.xml" "Wait" 2>/dev/null || true)
    if [ -n "$xy" ]; then
      echo "  dismissing System UI dialog @ $xy"
      timeout 10 "$ADB" shell input tap $xy || true
      sleep 3
    fi
  fi
}

capture_size() {
  local label="$1" size="$2" density="$3" tablet_flag="$4"
  local h_auto="$5" h_wrong="$6" h_garden="$7" h_five="$8"
  local tab_home="$9" tab_cal="${10}"
  local out_src="$REPO/store/screenshots-${label}/src"
  mkdir -p "$out_src"

  echo "=== Capturing ${label} (${size} @ ${density} dpi) ==="
  timeout 15 "$ADB" shell settings put system accelerometer_rotation 0
  timeout 15 "$ADB" shell settings put system user_rotation 0
  timeout 15 "$ADB" shell wm size "$size"
  timeout 15 "$ADB" shell wm density "$density"
  sleep 3
  dismiss_anr

  HOOK_AUTOTAP="$h_auto"
  HOOK_WRONGTAP="$h_wrong"
  HOOK_NEXTGARDEN="$h_garden"
  HOOK_SKIPFIVE="$h_five"

  fresh
  dismiss_anr

  # 1) Play Level 1 cleanly (shows FTUE progress + unlocks combo stats)
  tapon "Play" 3 || true
  autotap 5
  tapon "Next level" 3 || true

  # 2) Jump to shaped Level 20 (Heart) + trigger 2 clean escapes + Grid hint for 02-shapes
  lp $HOOK_SKIPFIVE 2.5
  lp $HOOK_SKIPFIVE 2.5
  lp $HOOK_SKIPFIVE 2.5
  lp $HOOK_SKIPFIVE 2.5
  autotap 2
  tapon "Hint" 0.6 || true
  cap_to "$out_src" "02-shapes"

  # 3) Advance through Orchard -> Lagoon (Level 41, Cobalt Blue) and clear 3 arrows for 01-board
  lp $HOOK_NEXTGARDEN 2.5
  lp $HOOK_NEXTGARDEN 2.5
  autotap 3
  cap_to "$out_src" "01-board"

  # 4) Clear today's Daily Bloom cleanly so Calendar (03-daily) shows live 5-star completion
  tapon "Play today" 4 || true
  autotap 45
  tapon "Home" 2.5 || true
  timeout 10 "$ADB" shell input tap $tab_cal
  sleep 2.5
  cap_to "$out_src" "03-daily"

  # 5) Return Home while Lagoon is active and claim Lucky Chest; on 7in scroll gently so stat tiles and wordmark sit unclipped
  timeout 10 "$ADB" shell input tap $tab_home
  sleep 1.2
  tapon "Claim" 2.0 || true
  sleep 2.2
  if [ "$label" = "7in" ]; then
    timeout 10 "$ADB" shell input swipe 600 1200 600 1075 900
    sleep 1.0
  fi
  cap_to "$out_src" "04-home"

  crashcheck "${label}"
  node "$REPO/tools/store-screenshots.js" --tablet "$tablet_flag"
}

# Verified portrait coordinates from UI dumps (1200x1920 & 1600x2560 @ 320 dpi):
capture_size "7in"  "1200x1920" "320" "7"  "85 260" "598 260" "600 138" "600 186" "162 1758" "613 1758"
capture_size "10in" "1600x2560" "320" "10" "85 295" "798 295" "800 173" "800 221" "228 2398" "813 2398"

echo "Done capturing and framing 7-inch and 10-inch tablet screenshots."
