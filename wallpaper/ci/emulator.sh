#!/usr/bin/env bash
# Runs the test build on an emulator: every world drawn by a real Android GL driver, set as the
# wallpaper, checked for errors and for coming to rest. Pictures and the log land in emu/.
set -u
APK="$1"; PKG=com.asystemofcells.hyle.worlds.test; OUT=emu; mkdir -p "$OUT"
shot() { adb exec-out screencap -p > "$OUT/$1.png"; }
tap_text() { # taps the first control whose words match
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  local b; b=$(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep -iE "text=\"($1)\"|content-desc=\"($1)\"" | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]')
  [ -z "$b" ] && { echo "no control: $1"; return 1; }
  set -- $(echo "$b" | tr -c '0-9' ' '); adb shell input tap $((($1+$3)/2)) $((($2+$4)/2)); }

adb wait-for-device
adb shell wm size 720x1600; adb shell wm density 280
adb shell settings put system screen_off_timeout 1800000
adb install -r "$APK" || exit 1
adb logcat -c
adb shell am start -W -n "$PKG/com.asystemofcells.hyle.worlds.WallpaperSettingsActivity"
sleep 14
# go to the first world, whichever one was open
for i in 1 2 3 4; do adb shell input swipe 80 500 620 500 220; sleep 1; done; sleep 7
for i in $(seq 1 14); do
  shot "settings-$(printf %02d "$i")"
  [ "$i" = 14 ] || { adb shell input swipe 620 500 80 500 220; sleep 7; }
done
tap_text "Adjust"; sleep 3; shot adjust-colour
tap_text "Custom"; sleep 4; shot adjust-custom
tap_text "Its own"; sleep 2
tap_text "Motion"; sleep 2; shot adjust-motion
tap_text "Picture"; sleep 3; shot adjust-picture
tap_text "Done"; sleep 2
tap_text "Set as wallpaper"; sleep 9; shot picker
tap_text "Set wallpaper|Set|Apply"; sleep 4; shot picker-2
tap_text "Home screen and lock screen|Home and lock screens|Home screen|Set wallpaper"; sleep 5
adb shell input keyevent HOME; sleep 6; shot home-moving
sleep 30; shot home-rest-a; sleep 8; shot home-rest-b
adb shell dumpsys wallpaper | grep -E "mWallpaperComponent|component=" | head -4 | tee "$OUT/wallpaper.txt"
adb logcat -d -v time > "$OUT/logcat-all.txt"
grep -E "HyleWorlds|AndroidRuntime|FATAL|ANR in com.asystemofcells" "$OUT/logcat-all.txt" > "$OUT/logcat.txt"; rm "$OUT/logcat-all.txt"
echo "--- app log"; tail -60 "$OUT/logcat.txt"
if grep -qE "FATAL EXCEPTION|did not compile|render thread stopped|ANR in com.asystemofcells" "$OUT/logcat.txt"; then echo "FAILED: see log"; exit 1; fi
grep -q "parked=true" "$OUT/logcat.txt" || { echo "FAILED: the wallpaper never came to rest"; exit 1; }
