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
| Physical-device acceptance | Pending — deliberately deferred | Owner will perform this only after the remaining open implementation work has been completed and integrated. |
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
| Household profile lifecycle / seasonal close-out — #131, #137, #144, #145 | Overlapping and dependent branches; historical builds #662, #680 and #701 passed on their recorded heads | Retain the richer combined implementation, reconcile duplicate profile deletion and seasonal readiness logic, port once and run current-head CI. |
| Preserved produce inventory — #154 | Garden-scoped derived summary; historical build #749 passed | Port without creating a second stock ledger; test unit/method/crop separation and garden isolation on current candidate. |
| Selected-state semantics — #172 | Small one-file accessibility improvement; historical build #790 passed | Verify whether its semantics are already included in #248; if absent, port and add a focused test. |
| Launch overlay accessibility — #146 | Validation PR; do not assume its source is integrated solely from PR title | Compare exact patch against current candidate and run runtime test if any unique code remains. |
| Export/backup/utility/calendar duplicates — #196, #213, #214, #226, #228, #229, #230, #232, #233 | Their core changes are represented in #249/#250 | Keep source PRs open until integration and patch-level reconciliation are complete; then close only proven superseded duplicates. |
| Accessibility evidence/workflow follow-ups — #158, #211, #216 | Some evidence or semantics may overlap with #248–#251 | Reconcile exact patches and update evidence; do not reintroduce already-completed manual assessment as pending. |
| P1 evidence updates — #210, #216 | Documentation overlap | Consolidate unique evidence into the canonical closure record after checking both patches. |

Other open PRs must remain in the portfolio inventory until their changed files and dependencies are reviewed. Do not close or merge a PR based only on its age, title, or a presumed duplicate.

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


## Latest integration update — 24 December 2026

- PR #248 merged to `main` as `a767a8fc3b6063356c9d613fe1ec6731f6817ad6`.
- PR #249 merged to `main` as `47cac87a738c7101ae1c84a4cc3e36641190782f`.
- PR #254 merged to `main` as `1bdf33a4265e5f075bddb9d5fdb02881bf8f1747`; it adds atomic photo-restore safeguards, invalid utility-date filtering, calendar announcements/text-scale persistence and corrected Tracer permission disclosure.
- Post-merge main build #980 passed unit tests, instrumentation compilation, debug/release APK assembly, release-certificate verification, APK-output verification and artifact upload. Artifact: `DachaMate-Android-980` (38,934,419 bytes; SHA-256 `26a8fda0ad1938d202fb4576c5dbf46a94b7612545447adf95cdc728038f1d01`). This is an intermediate signed build, not the final physical-testing candidate.
- The current clean final-integration branch consolidates the remaining plant lifecycle/encyclopedia, derived preserved inventory, household workload, selected navigation semantics, launch-overlay instrumentation and contrast regression changes. Exact-head CI must pass before it can be considered ready.
- Source comparison confirms equipment lifecycle, seed-acquisition analytics, crop-profitability logic, household-profile deletion safeguards and seasonal close-out logic are already present in current `main`; older PRs for those areas require patch-level reconciliation/supersession review, not blind reimplementation.

Owner-confirmed TalkBack and switch-access assessments are complete. Physical-device acceptance remains pending and will be requested only when the remaining implementation backlog is integrated and a final signed candidate APK is available.


## Post-integration update — 24 December 2026 (PR #256)

- PR #256 merged to `main` as `7dbbf2e3eb600ab92eb7d91d5442765397e7a232`.
- Exact-head PR checks passed before merge: Android build #986 and emulator accessibility runtime #233.
- The merged batch includes plant lifecycle/encyclopedia improvements, garden-scoped derived preserved inventory, household workload summaries, selected navigation semantics, launch-overlay instrumentation, contrast matrices and infrastructure-overlay rule tests.
- Main-branch post-merge Android build #984 is running on the merge commit. The PR artifact from build #986 is available as an intermediate candidate (38,960,000 bytes; SHA-256 `5d2ffa2fde6999930bfb69c254055eb7126131bdc02fb2170160768039971a98`); it is not yet the final main-branch acceptance APK.
- Exact patch reconciliation closed duplicate/source PRs #125, #135, #136, #146, #154, #172, #251, #252, #253 and #255 as superseded by #256. Their implementation is retained on main.
- Legacy PR #130 contained additional focused runtime assertions for explicit non-drag plant movement and named overlay Edit/Remove controls. Current main already implements those controls and localized descriptions, but lacked stable overlay action test tags and the corresponding direct runtime regression. A clean follow-up PR #257 adds those test hooks and tests, preserving the existing confirmation-before-removal behavior.
- PR #257 exact-head Android build and emulator accessibility checks are queued/running; no pass is claimed yet.
- TalkBack and switch-access manual assessments are owner-confirmed complete. Physical-device acceptance remains deferred until PR #257 and the main post-merge build/regression complete and a final signed APK is verified.



## Implementation backlog closure — 24 December 2026

- PR #256 merged as `7dbbf2e3eb600ab92eb7d91d5442765397e7a232` after exact-head Android build #986 and emulator accessibility runtime #233 passed.
- PR #257 merged as `481feafd9186b3f5b3631dc52b0db5295b3eefca`. Its exact-head Android build #988 passed unit tests, instrumentation compilation, debug/release APK assembly and release-certificate verification. The advisory emulator runtime workflow #233 was still running at merge time; it executes the full connected Android instrumentation suite.
- The remaining unique work from legacy PR #130 is now integrated: stable tags for named overlay Edit/Remove actions, accessibility assertions for 48dp touch targets and action labels, confirmation-gated removal coverage, and the explicit non-drag plant Move action regression.
- All previously open implementation and evidence PRs have been reconciled. GitHub reports **zero open PRs**. Superseded source branches and their commits remain available for provenance.
- The exact-head PR artifact `DachaMate-Android-988` (38,961,177 bytes; SHA-256 `3501fd6d39ab830e64b015676ba8d6ea522caaebbb9d74da964783213aff185a`) passed signing verification against the configured keystore certificate. It is a PR build artifact, not yet the designated final main-branch acceptance artifact.
- A fresh post-merge main Android build is pending/running on the final integration commit. Earlier post-merge main run #984 was cancelled by subsequent branch updates; it is not counted as a pass.

**Implementation status:** all currently open implementation PRs are closed/merged. This clears the implementation backlog for the physical-testing hand-off, subject to final main-branch signed APK verification and review of the full emulator instrumentation result.

**Still separate from implementation closure:** Android document-provider handoff/process-recreation checks for export; complete Context-backed backup/restore round-trip and failure-injection runtime verification; controlled Tracer diagnostic receipt/mapping; and the owner's physical-device acceptance. TalkBack and switch-access assessments are already owner-confirmed complete and will not be repeated.

No version change, GitHub release, RuStore upload or publication has been performed. Version remains `1.0.0`.

