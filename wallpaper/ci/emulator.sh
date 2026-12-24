#!/usr/bin/env bash
# Runs the test build on an emulator: every world drawn by a real Android GL driver, set as the
# wallpaper, checked for errors and for coming to rest. Pictures and the log land in emu/.
set -u
APK="$1"; PKG=com.asystemofcells.hyle.worlds.test; OUT=emu; HERE="$(dirname "$0")"; mkdir -p "$OUT"
FAIL=0; bad() { echo "FAILED: $1"; FAIL=1; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; }
raw() { adb exec-out screencap > "/tmp/$1.raw"; }
look() { raw "$1"; shot "$1"; echo "$1: $(python3 "$HERE/look.py" "/tmp/$1.raw")"; }
dump() { adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb shell cat /sdcard/u.xml | tr '>' '\n' > /tmp/u.xml; }
words() { echo "   on screen: $(grep -oE '(text|content-desc)="[^"]+"' /tmp/u.xml | cut -d'"' -f2 | sort -u | paste -sd'|' | cut -c1-400)"; }
tap_text() { # taps the first control matching the first of the given phrases that is on screen
  local b; dump
  for t in "$@"; do
    b=$(grep -iE "(text|content-desc)=\"$t\"" /tmp/u.xml | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]')
    [ -n "$b" ] && { echo "tap: $t"; read -r x0 y0 x1 y1 <<< "$(echo "$b" | tr -c '0-9\n' ' ')"; adb shell input tap $(((x0+x1)/2)) $(((y0+y1)/2)); return 0; }
  done
  echo "no control: $*"; words; return 1; }
why() { # what a frozen app was waiting for
  adb shell dumpsys activity lastanr 2>/dev/null | grep -E "Reason|Subject|Load" | head -5
  adb root >/dev/null 2>&1; sleep 4; adb wait-for-device
  t=$(adb shell 'ls -t /data/anr 2>/dev/null | head -1'); [ -n "$t" ] && { adb shell cat "/data/anr/$t" > "$OUT/anr.txt"; echo "--- not responding"; grep -m1 Subject "$OUT/anr.txt"; for n in '"main"' '"HyleWorlds"' '"RenderThread"'; do grep -m1 -A22 "^$n" "$OUT/anr.txt" | grep -E "^\"|  at |native:" | head -16; done; }
}
is_set() { adb shell dumpsys wallpaper | grep -q "mWallpaperComponent=ComponentInfo{$PKG/"; }

adb wait-for-device
# A software-drawn emulator is slow enough for Android to call its own parts unresponsive, and that
# box then covers everything. So: a smaller screen, no such boxes, and time to settle after boot.
adb shell wm size 540x1200; adb shell wm density 210
adb shell settings put global hide_error_dialogs 1
adb shell settings put secure anr_show_background 0
calm() { # waits for the emulator's own work to die down, up to two minutes
  for _ in $(seq 1 24); do l=$(adb shell cat /proc/loadavg | cut -d' ' -f1); [ "${l%.*}" -lt "$1" ] && break; sleep 5; done; echo "load $l"; }
sleep 20; calm 3
adb shell settings put system screen_off_timeout 1800000
adb install -r "$APK" || exit 1
adb logcat -c
adb shell cmd package compile -m speed -f "$PKG" >/dev/null
for try in 1 2 3; do
  adb shell am start -W -n "$PKG/com.asystemofcells.hyle.worlds.WallpaperSettingsActivity" | grep -E "Status|TotalTime"
  sleep 14; dump; grep -q '"Adjust"' /tmp/u.xml && { echo "settings open on try $try"; break; }; words; calm 4
done
grep -q '"Adjust"' /tmp/u.xml || { bad "the settings screen never opened"; why; adb logcat -d -v time | grep "HyleWorlds"; exit 1; }
# go to the first world, whichever one was open
for i in 1 2 3 4; do adb shell input swipe 60 380 470 380 220; sleep 1; done; sleep 7
for i in $(seq 1 14); do
  look "settings-$(printf %02d "$i")"
  [ "$i" = 14 ] || { adb shell input swipe 470 380 60 380 220; sleep 7; }
done
grep -q . /tmp/settings-01.raw && echo "first and last world: $(python3 "$HERE/look.py" /tmp/settings-01.raw /tmp/settings-14.raw)"
dump; words
tap_text "Adjust"; sleep 3; shot adjust-colour; dump; words
tap_text "Motion"; sleep 2; shot adjust-motion; dump; words
tap_text "Picture"; sleep 3; shot adjust-picture; dump; words
tap_text "Done"; sleep 2
tap_text "Set as wallpaper"; sleep 10; shot picker; dump; words
tap_text "Set wallpaper" "Set" "Apply"; sleep 5; shot picker-2; dump; words
# the dialog's own title says "Set wallpaper" too, so its choices come first
for try in 1 2 3; do
  is_set && break
  tap_text "Home screen and lock screen" "Home and lock screens?" "Home screen" "Set wallpaper"; sleep 10
done
is_set || bad "the wallpaper was never set"
adb shell input keyevent HOME; sleep 6; look home-moving
sleep 75; look home-rest-a; sleep 10; look home-rest-b
echo "at rest, ten seconds apart: $(python3 "$HERE/look.py" /tmp/home-rest-a.raw /tmp/home-rest-b.raw)"
echo "against the moving frame: $(python3 "$HERE/look.py" /tmp/home-moving.raw /tmp/home-rest-b.raw)"
adb shell dumpsys wallpaper | grep -E "mWallpaperComponent" | tee "$OUT/wallpaper.txt"
adb logcat -d -v time > "$OUT/logcat-all.txt"
grep -E "HyleWorlds|FATAL|E/AndroidRuntime|ANR in com.asystemofcells" "$OUT/logcat-all.txt" > "$OUT/logcat.txt"; rm "$OUT/logcat-all.txt"
why
echo "--- app log"; tail -60 "$OUT/logcat.txt"
drew=$(grep -oE "drawing [a-z]+" "$OUT/logcat.txt" | sort -u | wc -l); echo "worlds drawn: $drew"
[ "$drew" = 14 ] || bad "expected 14 worlds"
grep -qE "FATAL EXCEPTION|did not compile|render thread stopped|ANR in com.asystemofcells" "$OUT/logcat.txt" && bad "see the app log"
grep -q "parked=true" "$OUT/logcat.txt" || bad "the wallpaper never came to rest"
exit $FAIL
