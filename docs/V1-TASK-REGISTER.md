# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; PR #30 CI #88, PR #31 CI #91, PR #32 CI #97 and main CI #98 passed |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened |
| DM-12 | Unit-test coverage and regression checks | Expanded regression suite covering gardens, lifecycle, dated expected-harvest calendar, care journal, plant library, seed bank, zones, reminders, soil, harvest, household records, tasks, finance, backup schemas 1–5, recurring care reminders, universal search, water supply, greenhouse, irrigation, resource analytics, crop economics, cold alerts, seasonal/bed-level comparisons, notification-category rules, widget summary scoping and stock movement/consumption valuation; PR #40 CI #126 and post-merge main CI #127 passed |
| DM-13 | CI, debug APK and release APK generation | PR #30 CI #88, PR #31 CI #91, PR #32 CI #97 and PR #36 CI #113 passed tests, debug/release assembly, signing verification and artifact upload |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | PR #30 CI #88, main CI #89, PR #31 CI #91, main CI #92, PR #32 CI #97 and PR #36 CI #113 verified signed release builds |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Logo uploaded and integrated into Android launcher; Russian and English (India) listing copy drafted; genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |
| DM-17 | Full V1 application backup and restore | Complete — offline JSON backup of 20 persistent stores and plant photos; schema 5 with schema 1–4 restoration compatibility. |
| DM-18 | Scheduled garden care reminders | Complete — one-time and recurring local reminders for fertilising, pruning, pest checks, harvest checks and custom care; CI #61 passed. |
| DM-20 | Greenhouse structures and climate journal | Complete — manage greenhouse structures, link greenhouse zones, record temperature/humidity and flag frost/high-humidity conditions; CI #74 and #75 passed. |
| DM-21 | Irrigation systems and water usage log | Complete — configure irrigation methods, zones, schedules and flow rates; log runs and deduct estimated use from linked water reserves; PR #26 CI #77 passed. |
| DM-22 | Resource consumption and cost/yield analytics | Complete — monthly irrigation use, seed sowing/germination, fertilizer spend and defensible garden-level cost per harvest unit; PR #27 CI #79 passed. |
| DM-19 | Dacha water supply register | Complete — garden-scoped wells, tanks, rainwater, mains and pond sources with capacity, available volume and low-reserve indication; CI #72 and #73 passed. |

| DM-23 | Greenhouse cold alerts and seasonal harvest comparison | Complete — plant-specific cold-stress alerts from linked greenhouse readings and adjacent-year same-season yield comparisons; PR #28 CI #83 passed. |

| DM-24 | Regional offline crop calendar and expanded plant encyclopedia | Complete — 22 curated crops and regional sowing/outdoor planting windows for four Russian macro-regions; PR #30 CI #88 passed. |

| DM-25 | Purchase and supply stock management | Complete — supplier/crop attribution, quantity, remaining stock, unit, currency, cost, expiry, status, search, export and backup; PR #32 CI #97 and main CI #98 passed. |
| DM-26 | Crop-specific cost per harvest unit | Complete — calculate per-crop cost only when currency and harvest unit are consistent; PR #32 CI #97 and main CI #98 passed. |
| DM-27 | Zone-level harvest analytics | Complete — harvest by zone, crop and unit; legacy records without zone remain unassigned; PR #32 CI #97 and main CI #98 passed. |
| DM-28 | Plant lifecycle and harvest planning | Complete — dated lifecycle/harvest journal, optional expected harvest dates, offline calendar and 30-day agenda, bed-level seasonal comparisons and export; PR #36 CI #113 passed. |
| DM-29 | Home-screen garden widget and notification controls | Complete — resizable offline widget for selected-garden watering/care status, six independently configurable notification categories, persisted defaults and alarm cancellation/rescheduling; PR #38 CI #122 and main CI #123 passed. |
| DM-30 | Auditable stock movements and consumption economics | Complete — purchase/opening-balance/consumption/signed-adjustment ledger in the existing backed-up finance store; stock issue reduces balance, records crop/date/notes, supports export, and reports crop-attributed consumed-stock value separately from cash expenses to prevent double-counting; PR #40 CI #126 and post-merge main CI #127 passed. |

## Active V1 feature expansion

- The application source is actively evolving under the user's instruction to expand DachaMate before RuStore publication.
- PR #35 integrated monthly harvest and bed-level yield analytics; PR #36 is merged with dated lifecycle-stage history, optional expected harvest dates on the offline calendar, bed-level seasonal comparisons and export coverage. PR #38 is merged with the offline home-screen widget and notification-category controls. PR #40 is merged with auditable stock movements, explicit stock consumption and crop-level consumed-stock valuation; PR CI #126 passed and post-merge main CI #127 passed. All additions remain within V1 and the existing backup schema.
- All new functionality remains part of V1. Do not label upcoming work V2 or change the release identity.
- Keep application version `1.0.0` and package ID `com.dachamate.app` unless the user explicitly authorizes a change.
- Preserve existing plant/garden data with backward-compatible defaults and validated local migrations.
- The master feature inventory is maintained in [FEATURE-REGISTER.md](FEATURE-REGISTER.md).

- Expected harvest dates and lifecycle events reuse the existing `dachamate_garden` and `dachamate_care_journal` stores. Backup schema remains 5; no additional preference store or migration is required.

## Latest verified CI milestone

- [PR #35 validation #104](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48272591521) — successful signed APK validation for the monthly harvest calendar and bed-level yield analytics; PR #35 merged.
- [Build Android APK #105](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48277044179) — successful signed main-branch build after PR #35.
- [PR #36 validation #113](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48279123220) — successful tests, debug/release APK assembly, release-certificate verification and artifact upload; PR #36 merged.
- [Build Android APK #114](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48279548453) — successful post-merge signed main build after PR #36, including APK assembly, certificate verification and artifact upload.
- [PR #38 validation #122](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48284548587) — successful unit tests, debug/release APK assembly, release-certificate verification and artifact upload for the home-screen widget and notification-category controls.
- [Build Android APK #123](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48284963740) — successful post-merge signed main build after PR #38, including APK assembly, certificate verification and artifact upload.
- [Build Android APK #118](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48280161883) — successful signed main build after PR #37.
- [PR #40 validation #126](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48288693564) — successful unit tests, debug/release APK assembly, release-certificate verification and artifact upload for stock movement and consumption economics.
- [Build Android APK #127](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48289146808) — post-merge main validation for PR #40; currently in progress.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation; do not request repeated iterative acceptance.
- RuStore submission requires a signed APK, at least three genuine phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
