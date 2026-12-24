# DachaMate V1 release-readiness status — 24 December 2026

**Application:** DachaMate Android 1.0.0 (`com.dachamate.app`)  
**Release target:** RuStore APK  
**Baseline:** V1.0.0; version remains unchanged.  
**Status:** Engineering integration in progress. This is not release approval.

## Acceptance gates

| Gate | Status | Evidence boundary |
|---|---|---|
| TalkBack assessment | Complete — owner-confirmed | User completed the manual assessment. Do not request repetition absent a regression. |
| Switch-access assessment | Complete — owner-confirmed | User completed the manual assessment. Do not request repetition absent a regression. |
| Physical-device acceptance | Pending — deliberately deferred | Owner will perform this after the remaining implementation backlog is integrated and the final release-candidate APK is available. |
| Final integrated regression | Pending | Must run against the final integrated candidate, not a collection of historical PR heads. |
| Signed release APK verification | Pending | Earlier candidate artifacts are not the final integrated release artifact. |
| RuStore submission/publication | Not started | Requires explicit owner approval after engineering and physical acceptance. |

## Validated integration candidates

The following PRs remain open and unmerged. They form a dependency stack and must be reviewed and integrated in order.

| PR | Scope | Exact-head CI |
|---|---|---|
| [#248](https://github.com/ErTapanJatakia/DachaMate/pull/248) | Accessibility integration, navigation/Settings semantics, large-text and planner checks | Android build #956 passed; emulator accessibility #207 passed. |
| [#249](https://github.com/ErTapanJatakia/DachaMate/pull/249) | Selected-garden export isolation and UTF-8 document export | Android build #957 passed; emulator accessibility #207 passed. |
| [#250](https://github.com/ErTapanJatakia/DachaMate/pull/250) | Atomic photo restore, backup-name protection, utility date integrity, calendar announcements, text-scale persistence, README disclosure | Expanded head `80ce995d3603ab1fba7b3f2c87cc40dcc1f98162`: Android build #963 passed and emulator accessibility #213 passed. |
| [#251](https://github.com/ErTapanJatakia/DachaMate/pull/251) | Semantic palette roles and text/non-text contrast regression matrices | Head `c565c4f148680eafef76c458b80f64ce90c64ce6`: Android build #964 passed and emulator accessibility #214 passed. |

These checks validate the listed commits and workflow scopes. They do not constitute post-merge main validation, final integrated regression, end-to-end document-provider verification, or physical-device acceptance.

## Remaining implementation backlog

The following open PRs contain feature work that still needs dependency-aware reconciliation against the current integration candidate. A historical successful build on an old branch is useful evidence, but does not prove that the work is integrated or compatible with the current candidate.

| Workstream / PRs | Current disposition | Next engineering action |
|---|---|---|
| Plant lifecycle and offline encyclopedia — #125 | Implemented on a stale, non-mergeable branch; historical build #625 passed | Selectively port to current integration candidate; preserve current export/accessibility changes; rerun unit/build tests. |
| Equipment inventory and maintenance — #127, #140 | Overlapping implementations; #140 is broader and includes service-cost/lifecycle work; historical build #717 passed on #140 head | Compare unique behavior and tests; choose one canonical implementation, selectively port, resolve model/UI overlap and rerun tests. Do not merge both wholesale. |
| Seed acquisition analytics — #128 | Depends on #127 branch; historical build #634 passed | Rebase/port after equipment baseline decision; verify legacy unknown dates remain unknown and garden/year isolation. |
| Crop profitability — #129 | Stale, non-mergeable branch; no exact-head PR workflow found | Inspect and selectively port; add/confirm garden, currency, unit and overhead-allocation regression coverage; run CI. |
| Accessible layout moves and infrastructure overlays — #130 | Stale, non-mergeable branch; no exact-head PR workflow found | Reconcile with accessibility work already in #248/#251; verify non-drag operation, garden isolation and coordinate bounds; run emulator checks. |
| Household profile lifecycle / seasonal close-out — #131, #137, #144, #145 | Profile removal safeguards and seasonal close-out readiness logic are present in the current integration source; #253 adds garden-scoped workload summaries and localized display. | Complete exact-head CI for #253, then reconcile remaining unique changes and close only proven superseded PRs. |
| Preserved produce inventory — #154 | Garden-scoped derived summary is in #252; #253 adds edge-case tests for invalid dates and non-finite aggregate totals. | Complete exact-head CI and retain the derived-only/no-duplicate-ledger boundary. |
| Selected-state semantics — #172 | Small one-file accessibility improvement; historical build #790 passed | Verify whether its semantics are already included in #248; if absent, port and add a focused test. |
| Launch overlay accessibility — #146 | Validation PR; do not assume its source is integrated solely from PR title | Compare exact patch against current candidate and run runtime test if any unique code remains. |
| Export/backup/utility/calendar duplicates — #196, #213, #214, #226, #228, #229, #230, #232, #233 | Their core changes are represented in #249/#250 | Keep source PRs open until integration and patch-level reconciliation are complete; then close only proven superseded duplicates. |
| Accessibility evidence/workflow follow-ups — #158, #211, #216 | Some evidence or semantics may overlap with #248–#251 | Reconcile exact patches and update evidence; do not reintroduce already-completed manual assessment as pending. |
| P1 evidence updates — #210, #216 | Documentation overlap | Consolidate unique evidence into the canonical closure record after checking both patches. |

Other open PRs must remain in the portfolio inventory until their changed files and dependencies are reviewed. Do not close or merge a PR based only on its age, title, or a presumed duplicate.

## Current integration update — 24 December 2026

- #252 carries preserved-inventory projection, plant lifecycle/encyclopedia, launch-overlay tests and selected-state semantics.
- #253 carries household workload summaries, selected-garden unassigned-task counts, localized English/Russian labels, and date-edge regression coverage.
- #253 latest exact head: `21e90c2e42c56d591b9c774337bac9ab3e1a5c11`; Android build #976 and accessibility runtime #226 are running. Do not treat them as passed until completed.
- Owner-confirmed TalkBack and switch-access assessments are complete. Physical-device acceptance remains the next owner gate after remaining implementation work and integrated regression are complete.

## Engineering sequence

1. Review and integrate #248, #249, #250 and #251 in dependency order, with fresh CI after each base transition.
2. Reconcile and port the remaining feature backlog in coherent groups: plant lifecycle; equipment plus seed analytics; household/seasonal; crop economics; overlays/layout; preserved inventory; remaining accessibility semantics.
3. Update the master feature register and P1 closure evidence from the final integrated source, not stale PR descriptions.
4. Run complete unit tests, instrumentation compilation and emulator runtime checks on one final candidate SHA. Resolve every failure at source.
5. Produce and verify the final signed APK and certificate fingerprint.
6. Hand the completed engineering candidate to the owner for physical-device acceptance.
7. Only after owner acceptance, prepare RuStore listing assets/declarations and seek explicit approval before submission or publication.

## Release decision

**Not release-ready.** The four current integration candidates have passed their recorded build/runtime workflows, but older feature PRs remain unintegrated and some lack current-head CI. Physical-device acceptance is intentionally scheduled after those implementation and integration tasks. No release date or completion percentage is asserted because the remaining code reconciliation and full regression effort has not yet been measured.

No merge, version bump, GitHub release, RuStore upload or publication is authorized by this status update.


## Backlog integration update — 24 December 2026

The follow-on integration PR #252 now includes additional source-level work ported selectively from older branches:

- **Preserved produce (#154):** derived garden-scoped inventory grouped by crop, preservation method and unit, with linked/unlinked batch counts and date range; source batches remain unchanged and no duplicate stock ledger is created.
- **Selected navigation state (#172):** Garden List/Planner and Dacha property sub-navigation controls expose selected semantics.
- **Plant lifecycle and encyclopedia (#125):** lifecycle transitions are validated at the save boundary; the dialog offers only permitted next stages with bilingual rationale; history is expandable beyond five events; plant guide search reports result counts and localized empty-state guidance. Regression tests cover all localized crop names, invalid searches and lifecycle transition boundaries.
- **Accessibility overlap (#130, #158):** the current candidate already contains a non-drag plant move action, item-specific overlay edit/remove descriptions, selected semantics and TalkBack text-scale state announcements. Do not copy older variants over the newer implementation; retain the current instrumentation coverage and verify on the integrated head.
- **Launch overlay (#146):** the launch overlay implementation and localized resources are already present; PR #252 now adds dedicated Compose instrumentation for immediate tap dismissal and automatic five-second continuation. Runtime execution is pending on the current candidate.
- **Household/seasonal overlap (#131, #137, #144):** garden-scoped profile removal with task attribution preservation and seasonal close-out readiness are already present in the current candidate source; verify exact integration and tests before treating the original PRs as superseded.
- **Crop economics and seed acquisition (#128, #129):** the current candidate already contains dated seed acquisition fields and the expanded average-price, margin, break-even and shared-overhead model. These need current-head regression confirmation; do not wholesale merge their stale branches.
- **Equipment (#127, #140):** current records already include manufacturer/model/serial, purchase cost/currency, useful life, warranty expiry and maintenance interval fields. Remaining work is to reconcile lifecycle forecasts/service-history UI and the unique tests from the broader #140 branch, not to replace the current record model.

PR #252 remains open and unmerged. Its current head requires fresh exact-head Android unit/build and emulator runtime validation. Older branch CI results remain historical evidence only.
