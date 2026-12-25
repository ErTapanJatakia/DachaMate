#!/usr/bin/env bash
set +e
failures=0

run_batch() {
  local label="$1"
  local classes="$2"
  echo "::group::Instrumentation batch: ${label}"
  echo "Starting ${label} at $(date -u +%FT%TZ)"
  timeout --signal=TERM --kill-after=60s 22m gradle --no-daemon --build-cache --no-parallel :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=${classes}"
  local result=$?
  echo "Finished ${label} at $(date -u +%FT%TZ), exit=${result}"
  if [ "$result" -ne 0 ]; then failures=$((failures + 1)); fi
  echo "::endgroup::"
}

run_batch "backup-restore-rollback" "com.dachamate.app.data.GardenBackupStoreInstrumentationTest"
run_batch "export-provider-recovery" "com.dachamate.app.data.GardenExportDocumentInstrumentationTest"
run_batch "navigation-and-planner-accessibility" "com.dachamate.app.NavigationAccessibilitySemanticsTest,com.dachamate.app.GardenInfrastructureOverlayAccessibilityTest,com.dachamate.app.GardenPlannerDragAndOverlayEditTest,com.dachamate.app.GardenPlannerMoveActionAccessibilityTest,com.dachamate.app.LaunchOverlayAccessibilityTest"

echo "Instrumentation batches with non-zero exit: ${failures}"
if [ "$failures" -ne 0 ]; then exit 1; fi
