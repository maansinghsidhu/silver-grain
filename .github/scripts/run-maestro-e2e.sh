#!/usr/bin/env bash
set -euo pipefail

APP_ID="io.appfactory.silvergrain"
mkdir -p maestro-artifacts/buttons maestro-artifacts/i18n

echo "Installing Maestro CLI..."
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$HOME/.maestro/bin:$PATH"
maestro --version

APK=$(find app/build/outputs/apk/foss/debug -name "*.apk" | head -n 1)
echo "Installing $APK..."
adb install -r "$APK"

# Suppress background crash/ANR dialogs and dismiss any Pixel Launcher ANR popup before Maestro starts
adb shell settings put secure show_first_crash_dialog 0 || true
adb shell settings put global anr_show_background 0 || true
adb shell am start -W -n "${APP_ID}/.MainActivity" || true
sleep 4
adb shell uiautomator dump /sdcard/uidump.xml >/dev/null 2>&1 || true
if adb shell cat /sdcard/uidump.xml 2>/dev/null | grep -qi "isn't responding"; then
  echo "Dismissing OS ANR dialog before Maestro..."
  COORDS=$(adb shell cat /sdcard/uidump.xml | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"text=\"Close app\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", xml)
if m:
    x1, y1, x2, y2 = map(int, m.groups())
    print(f"{(x1+x2)//2} {(y1+y2)//2}")
' || true)
  if [ -n "$COORDS" ]; then
    adb shell input tap $COORDS
    sleep 2
  fi
fi

# Clear logcat buffer before E2E run for strict 0-crash assertion
adb logcat -c

# Start background screen recording (max 180s) for PR visual review
adb shell screenrecord --time-limit 180 /sdcard/maestro-run.mp4 &
REC_PID=$!

MAESTRO_EXIT=0
if [ -d ".maestro" ] && [ -n "$(find .maestro -maxdepth 1 \( -name '*.yaml' -o -name '*.yml' \))" ]; then
  maestro test .maestro/ \
    --format junit \
    --output maestro-artifacts/maestro-report.xml \
    --debug-output maestro-artifacts/debug || MAESTRO_EXIT=$?
else
  echo "::error::No .maestro/*.yaml flows found!"
  MAESTRO_EXIT=1
fi

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb shell pkill -2 screenrecord || true
wait "$REC_PID" || true
sleep 2
adb pull /sdcard/maestro-run.mp4 maestro-artifacts/maestro-run.mp4 || true

# Collect button-flow screenshots from Maestro output locations
find . "$HOME/.maestro" /tmp -type f -name '*btn_*.png' -exec mv -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
find "$HOME" -maxdepth 2 -type f -name '*btn_*.png' -exec mv -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
find . -maxdepth 1 -name '*.png' -exec mv -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
if [ -z "$(ls -A maestro-artifacts/buttons 2>/dev/null || true)" ]; then
  echo "::warning::btn_*.png not in default dirs, dumping Maestro PNG locations:"
  find . "$HOME/.maestro" /tmp -type f -name '*.png' 2>/dev/null | head -n 40 || true
  echo "::error::No button screenshots captured in maestro-artifacts/buttons!"
  MAESTRO_EXIT=1
fi

# Reset app data before 13-language sweep so the seeded active roll and default state are restored cleanly
adb shell pm clear "$APP_ID" || true

# 13-Language Real Emulator Screenshot Sweep
LOCALES=(en es pt-BR fr de it ja ko zh-CN hi id tr ar)
echo "=== Starting 13-Language Emulator Screenshot Sweep ==="
for LOCALE in "${LOCALES[@]}"; do
  echo "Testing locale: $LOCALE"
  adb logcat -c
  adb shell cmd locale set-app-locales "$APP_ID" --locales "$LOCALE"

  # 1. Home / Meter screen
  adb shell am force-stop "$APP_ID"
  adb shell am start -W -n "${APP_ID}/.MainActivity"
  sleep 3
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_01_home.png"

  # 2. Settings screen
  adb shell am force-stop "$APP_ID"
  adb shell am start -W -n "${APP_ID}/.MainActivity" --es extra_start_route settings
  sleep 3
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_02_settings.png"

  # Check zero fatal crashes for this locale
  LOCALE_CRASH=$(adb logcat -d | grep -E "FATAL EXCEPTION|ANR in ${APP_ID}" || true)
  if [ -n "$LOCALE_CRASH" ]; then
    echo "::error::Crash detected during locale '$LOCALE' sweep!"
    echo "$LOCALE_CRASH" | head -n 40
    exit 1
  fi
done

# Reset app locale back to system default
adb shell cmd locale set-app-locales "$APP_ID" --locales "" || true

# Generate Contact Sheets using Python Pillow
python3 -m pip install --quiet --break-system-packages pillow || python3 -m pip install --quiet pillow || true
python3 - <<'PYEOF'
import glob
import math
import os
from PIL import Image, ImageDraw

def make_contact_sheet(pattern, out_path, cols=5, thumb_w=270):
    files = sorted(glob.glob(pattern))
    if not files:
        print(f"No files matched {pattern}, skipping {out_path}")
        return
    sample = Image.open(files[0])
    aspect = sample.height / sample.width
    thumb_h = int(thumb_w * aspect)
    pad = 16
    label_h = 28
    rows = math.ceil(len(files) / cols)
    sheet_w = cols * thumb_w + (cols + 1) * pad
    sheet_h = rows * (thumb_h + label_h) + (rows + 1) * pad
    sheet = Image.new("RGB", (sheet_w, sheet_h), (24, 24, 24))
    draw = ImageDraw.Draw(sheet)

    for idx, path in enumerate(files):
        r = idx // cols
        c = idx % cols
        x = pad + c * (thumb_w + pad)
        y = pad + r * (thumb_h + label_h + pad)
        img = Image.open(path).convert("RGB").resize((thumb_w, thumb_h), Image.Resampling.LANCZOS)
        sheet.paste(img, (x, y))
        name = os.path.basename(path)
        draw.text((x + 4, y + thumb_h + 6), name[:34], fill=(235, 230, 220))

    sheet.save(out_path)
    print(f"Saved contact sheet {out_path} ({len(files)} images)")

make_contact_sheet("maestro-artifacts/buttons/*.png", "maestro-artifacts/buttons_contact_sheet.png", cols=5)
make_contact_sheet("maestro-artifacts/i18n/*.png", "maestro-artifacts/i18n_contact_sheet.png", cols=6)
PYEOF

# Capture final logcat and assert zero fatal crashes for our app package
adb logcat -d > maestro-artifacts/logcat.txt || true
CRASH_HITS=$(grep -E "FATAL EXCEPTION|Process: ${APP_ID}|ANR in ${APP_ID}" maestro-artifacts/logcat.txt || true)
if echo "$CRASH_HITS" | grep -q "${APP_ID}"; then
  echo "::error::Logcat 0-crash assertion FAILED for ${APP_ID}!"
  grep -A 25 -E "FATAL EXCEPTION|ANR in ${APP_ID}" maestro-artifacts/logcat.txt | head -n 80
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for ${APP_ID}."

exit $MAESTRO_EXIT
