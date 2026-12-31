#!/usr/bin/env bash
# Reject missing, corrupt, or system-dialog-obscured accessibility evidence.
set -euo pipefail
screenshot_dir="${1:?Usage: validate-accessibility-screenshots.sh <screenshot-directory>}"
expected=6
files=("$screenshot_dir"/destination_{0..5}.png)
if [ "${#files[@]}" -ne "$expected" ]; then
  echo "Expected exactly six destination screenshots; found ${#files[@]}." >&2
  exit 1
fi
for image in "${files[@]}"; do
  if [ ! -s "$image" ] || ! file "$image" | grep -q 'PNG image data'; then
    echo "Missing or invalid PNG evidence: $image" >&2
    exit 1
  fi
  ocr="$(tesseract "$image" stdout --psm 11 2>/dev/null | tr '[:upper:]' '[:lower:]' || true)"
  # OCR may split "Quickstep" across lines/words (e.g. "Quicks tep") or
  # truncate the dialog title. Check both readable text and a whitespace-free
  # alphanumeric stream so an obstructed screenshot cannot pass on tokenization.
  compact_ocr="$(printf '%s' "$ocr" | tr -cd '[:alnum:]')"
  if printf '%s' "$ocr" | grep -Eiq "quickstep|system ui|isn.t responding|not responding|close app" \
    || printf '%s' "$compact_ocr" | grep -Eiq "quickstep|systemui|isntresponding|notresponding|closeapp"; then
    echo "System overlay / unresponsive-app dialog detected in $image" >&2
    printf '%s\n' "$ocr" >&2
    exit 1
  fi
done
echo "Screenshot evidence gate passed: six valid PNGs; no known Android system/Quickstep unresponsive dialog detected."
