#!/usr/bin/env bash
set +e
failures=0
batch_root="${RUNNER_TEMP:-/tmp}/dachamate-instrumentation-batches"
rm -rf "$batch_root"
mkdir -p "$batch_root"

# Warm the Android home launcher before instrumentation. On the API 35 Pixel 6
# AVD, cold boot has intermittently produced a Quickstep "Application Not
# Responding" system dialog while the launcher has no focused window. That
# unrelated dialog can remain above the app and invalidate otherwise valid
# screenshot evidence. Recover the emulator shell once before testing; the
# screenshot OCR gate below remains mandatory and will still reject any dialog
# that reappears during the actual test run.
echo "::group::Android emulator launcher readiness"
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null
sleep 8
if adb shell dumpsys window | grep -Fq "Application Not Responding: com.android.launcher3"; then
  echo "Cold-boot Quickstep ANR dialog detected; restarting the emulator launcher before instrumentation."
  adb shell am force-stop com.android.launcher3
  adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null
  sleep 12
fi
if adb shell dumpsys window | grep -Fq "Application Not Responding: com.android.launcher3"; then
  echo "Quickstep remains unresponsive after one controlled launcher restart; refusing to start screenshot evidence tests."
  adb logcat -b all -d -v threadtime > "$batch_root/quickstep-preflight-logcat.txt" 2>&1 || true
  exit 1
fi
echo "Android home launcher is ready; screenshot overlay validation remains enabled."
echo "::endgroup::"

run_batch() {
  local label="$1"
  local classes="$2"
  local extra_args="${3:-}"
  local batch_dir="$batch_root/$label"
  mkdir -p "$batch_dir/reports" "$batch_dir/results"
  echo "::group::Instrumentation batch: ${label}"
  echo "Starting ${label} at $(date -u +%FT%TZ)"
  timeout --signal=TERM --kill-after=60s 22m gradle --no-daemon --build-cache --no-parallel :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=${classes}" ${extra_args}
  local result=$?
  echo "$result" > "$batch_dir/exit-code.txt"
  if [ -d app/build/reports/androidTests/connected/debug ]; then
    cp -a app/build/reports/androidTests/connected/debug/. "$batch_dir/reports/"
  fi
  if [ -d app/build/outputs/androidTest-results/connected/debug ]; then
    cp -a app/build/outputs/androidTest-results/connected/debug/. "$batch_dir/results/"
  fi
  echo "Finished ${label} at $(date -u +%FT%TZ), exit=${result}"
  if [ "$result" -ne 0 ]; then failures=$((failures + 1)); fi
  echo "::endgroup::"
}

run_batch "backup-restore-rollback" "com.dachamate.app.data.GardenBackupStoreInstrumentationTest"
run_batch "export-provider-recovery" "com.dachamate.app.data.GardenExportDocumentInstrumentationTest"
run_batch "navigation-accessibility" "com.dachamate.app.NavigationAccessibilitySemanticsTest"
run_batch "infrastructure-overlay-accessibility" "com.dachamate.app.GardenInfrastructureOverlayAccessibilityTest,com.dachamate.app.GardenOverlayActionAccessibilityTest"
run_batch "garden-planner-accessibility" "com.dachamate.app.GardenPlannerAccessibilitySemanticsTest,com.dachamate.app.GardenPlannerDragAndOverlayEditTest,com.dachamate.app.GardenPlannerMoveActionAccessibilityTest"
run_batch "settings-and-dialog-accessibility" "com.dachamate.app.SettingsNotificationPreferenceAccessibilityTest,com.dachamate.app.NotificationPreferenceRowAccessibilityTest,com.dachamate.app.BackupStatusAccessibilityTest,com.dachamate.app.GardenPlannerPlacementDialogTest,com.dachamate.app.CareReminderTypeAccessibilityTest,com.dachamate.app.MaintenanceRecurrencePickerAccessibilityTest,com.dachamate.app.PropertyRegisterPickerTest,com.dachamate.app.SettingsNotificationKeyboardAccessibilityTest,com.dachamate.app.SettingsKeyboardAndLegalDialogAccessibilityTest,com.dachamate.app.SettingsLargeTextReflowAccessibilityTest,com.dachamate.app.LaunchOverlayAccessibilityTest"
run_batch "asset-barcode-offline-decoding" "com.dachamate.app.data.AssetBarcodeScannerInstrumentationTest"

# A dedicated compact-viewport / large-text run exercises navigation reachability
# at 320dp width and 200% Android font scale, then restores the emulator defaults.
echo "::group::Configure 320dp viewport and 200% system font scale"
if adb shell wm size 320x720 \
  && adb shell wm density 160 \
  && adb shell settings put system font_scale 2.0 \
  && adb shell rm -rf /sdcard/Download/dachamate-a11y-reflow \
  && adb shell mkdir -p /sdcard/Download/dachamate-a11y-reflow; then
  echo "Effective emulator size: $(adb shell wm size)"
  echo "Effective emulator density: $(adb shell wm density)"
  echo "Effective Android font scale: $(adb shell settings get system font_scale)"
  run_batch "narrow-large-text-reflow" "com.dachamate.app.NarrowViewportLargeTextReflowTest,com.dachamate.app.CareReminderOptionsReflowAccessibilityTest"
  mkdir -p "$batch_root/narrow-large-text-reflow/reports/diagnostics"
  adb logcat -b all -d -v threadtime > "$batch_root/narrow-large-text-reflow/reports/diagnostics/logcat-after-test.txt" 2>&1 || true
  screenshot_dir="$batch_root/narrow-large-text-reflow/screenshots"
  mkdir -p "$screenshot_dir"
  if adb pull /sdcard/Download/dachamate-a11y-reflow "$screenshot_dir"; then
    screenshot_count=$(find "$screenshot_dir" -type f -name '*.png' | wc -l | tr -d ' ')
    echo "Retrieved $screenshot_count narrow-viewport destination screenshots."
    if [ "$(cat "$batch_root/narrow-large-text-reflow/exit-code.txt" 2>/dev/null)" = "0" ]; then
      if [ "$screenshot_count" -ne 6 ]; then
        echo "Expected six screenshots from a passing narrow-viewport batch."
        failures=$((failures + 1))
      elif ! bash .github/scripts/validate-accessibility-screenshots.sh "$screenshot_dir/dachamate-a11y-reflow"; then
        echo "Screenshot evidence failed the overlay/content quality gate."
        failures=$((failures + 1))
      fi
    fi
  else
    echo "Failed to retrieve narrow-viewport accessibility screenshots."
    failures=$((failures + 1))
  fi
else
  echo "Failed to configure compact viewport / large text emulator."
  failures=$((failures + 1))
fi
adb shell settings put system font_scale 1.0
adb shell wm size reset
adb shell wm density reset
echo "::endgroup::"

# Exercise system-bar safe areas on phone/tablet portrait and landscape profiles.
# Logical sizes are set at 160dpi so adaptive width-class breakpoints are deterministic.
echo "::group::System-bar safe-area device matrix"
adb shell settings put system font_scale 1.0
for profile in "phone-portrait:360x800" "phone-landscape:640x360" "tablet-portrait:800x1280" "tablet-landscape:1280x800"; do
  label="${profile%%:*}"
  size="${profile#*:}"
  echo "Configuring ${label} at ${size}"
  if adb shell wm size "${size}" && adb shell wm density 160; then
    sleep 3
    echo "Effective size: $(adb shell wm size)"
    echo "Effective density: $(adb shell wm density)"
    run_batch "system-bars-${label}" "com.dachamate.app.SystemBarInsetsMatrixTest" "-Pandroid.testInstrumentationRunnerArguments.profile=${label}"
  else
    echo "Failed to configure ${label} profile."
    failures=$((failures + 1))
  fi
done
adb shell wm size reset
adb shell wm density reset
echo "::endgroup::"

# Preserve each batch's independent XML/HTML reports. Gradle overwrites the
# connected-test report directory on every invocation, so uploading only the
# final directory hides failures from earlier batches.
mkdir -p app/build/reports/androidTests/batches app/build/outputs/androidTest-results/batches
cp -a "$batch_root/." app/build/reports/androidTests/batches/
for batch in "$batch_root"/*; do
  [ -d "$batch/results" ] || continue
  mkdir -p "app/build/outputs/androidTest-results/batches/$(basename "$batch")"
  cp -a "$batch/results/." "app/build/outputs/androidTest-results/batches/$(basename "$batch")/"
done

echo "Instrumentation batches with non-zero exit: ${failures}"
if [ "$failures" -ne 0 ]; then exit 1; fi
