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
| DM-12 | Unit-test coverage and regression checks | Expanded regression suite covering gardens, lifecycle, care journal, plant library, seed bank, zones, calendar, reminders, soil, harvest, household records, tasks, finance, backup schemas 1–5, recurring care reminders, universal search, water supply, greenhouse, irrigation, resource analytics, cost/yield, greenhouse cold alerts and seasonal harvest comparisons; PR #28 CI #83, PR #30 CI #88 and PR #32 CI #97 passed and merged; regression coverage now includes purchase stock, crop-cost attribution and zone-level yield |
| DM-13 | CI, debug APK and release APK generation | PR #30 CI #88, PR #31 CI #91, PR #32 CI #97 and main CI #98 passed tests, debug/release assembly, signing verification and artifact upload |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | PR #30 CI #88, main CI #89, PR #31 CI #91, main CI #92, PR #32 CI #97 and main CI #98 verified signed release builds |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Logo uploaded and integrated into Android launcher; Russian and English (India) listing copy drafted; genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |
| DM-17 | Full V1 application backup and restore | Complete offline JSON backup of 18 stores and plant photos; schema 1, 2 and 3 restoration supported | Complete; CI #72 and #73 passed |
| DM-18 | Scheduled garden care reminders | One-time and recurring local reminders for fertilising, pruning, pest checks, harvest checks and custom care | Complete; CI #61 passed |
| DM-20 | Greenhouse structures and climate journal | Manage greenhouse structures, link greenhouse zones, record temperature/humidity, and flag frost/high-humidity conditions | Complete; CI #74 and #75 passed |
| DM-21 | Irrigation systems and water usage log | Configure irrigation methods, zones, days/times, duration/flow rates; log runs and deduct estimated use from linked water reserves | Complete; PR #26 CI #77 passed and merged |
| DM-22 | Resource consumption and cost/yield analytics | Summarise monthly irrigation use, seed sowing/germination, fertilizer spend and defensible garden-level cost per harvest unit | Complete; PR #27 CI #79 passed and merged |
| DM-19 | Dacha water supply register | Garden-scoped wells, tanks, rainwater, mains and pond sources; capacity, available volume, low-reserve indication and last-updated date | Complete; CI #72 and #73 passed |

| DM-23 | Greenhouse cold alerts and seasonal harvest comparison | Derive plant-specific cold-stress alerts from linked greenhouse readings and compare same-season crop yields across adjacent years | Complete; PR #28 CI #83 passed and merged |

| DM-24 | Regional offline crop calendar and expanded plant encyclopedia | Add 10 curated crops and regional sowing/outdoor planting windows for Southern, Central, North-West Russia and Siberia | Complete; PR #30 CI #88 passed and merged |

| DM-25 | Purchase and supply stock management | Record garden purchases with supplier, crop association, quantity, remaining stock, unit, currency, cost and optional expiry; include stock status, search, export and backup | Complete; PR #32 CI #97 and post-merge main CI #98 passed |
| DM-26 | Crop-specific cost per harvest unit | Attribute expenses/purchases to crops and calculate per-crop cost only when currency and harvest unit are consistent | Complete; PR #32 CI #97 and post-merge main CI #98 passed |
| DM-27 | Zone-level harvest analytics | Capture zone on new harvest records and summarise harvest by zone, crop and unit | Complete; PR #32 CI #97 and post-merge main CI #98 passed; legacy records without zone remain unassigned |

## Active V1 feature expansion

- The application source is actively evolving under the user's instruction to expand DachaMate before RuStore publication.
- PR #35 integrated monthly harvest and bed-level yield analytics; PR #36 adds dated lifecycle-stage history, optional expected harvest dates on the offline calendar, and bed-level seasonal comparisons. All additions remain within V1 and the existing backup schema.
- All new functionality remains part of V1. Do not label upcoming work V2 or change the release identity.
- Keep application version `1.0.0` and package ID `com.dachamate.app` unless the user explicitly authorizes a change.
- Preserve existing plant/garden data with backward-compatible defaults and validated local migrations.
- The master feature inventory is maintained in [FEATURE-REGISTER.md](FEATURE-REGISTER.md).

- Expected harvest dates and lifecycle events reuse the existing `dachamate_garden` and `dachamate_care_journal` stores. Backup schema remains 5; no additional preference store or migration is required.

## Latest verified CI milestone

- [Build Android APK #61](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48237099174) — successful signed release build after PR #21.
- [PR validation #64](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48237595831) — successful full validation of backup schema 1/2 compatibility; tests, debug/release assembly, signing verification and artifact upload all passed.
- PR #22 was merged after CI #64 passed.
- [Build Android APK #65](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48237859421) — successful signed main-branch build after PR #22.
- [Build Android APK #67](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48238615938) — successful signed main-branch build after PR #23 (universal search).
- [Build Android APK #73](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48242148493) — successful signed main-branch build after PR #24 (water supply management).
- [PR validation #74](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48242964031) — successful greenhouse structures/climate, schema-4 backup, search and export validation; signed release APK verified and uploaded.
- [Build Android APK #75](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48243241054) — successful signed main-branch build after PR #25 (greenhouse management).
- [PR validation #77](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48244952439) — successful irrigation validation including tests, debug/release APK assembly, release-certificate verification and artifact upload; PR #26 merged.
- [PR validation #79](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48250952416) — successful resource/economics tests, debug/release APK assembly, signing verification and artifact upload; PR #27 merged.
- [Build Android APK #80](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48255203034) — successful signed main build after PR #27.
- [PR validation #83](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48256166568) — successful climate-alert and harvest-comparison validation; PR #28 merged.
- [Build Android APK #84](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48256533476) — successful signed main build after PR #28.
- [PR validation #88](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48257227690) — successful regional planting calendar and 22-crop encyclopedia validation; PR #30 merged.
- Main-branch validation after PR #30: [Build Android APK #89](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48257492335) — successful signed main build.\n- [PR validation #97](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48262773978) — successful purchase inventory, crop economics and zone-yield tests, debug/release APK assembly, signing verification and artifact upload; PR #32 merged.\n- [Build Android APK #98](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48263171060) — successful signed main-branch build after PR #32.
- [PR #35 validation #104](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48272591521) — successful signed APK validation for monthly harvest calendar and bed-level yield analytics; PR #35 merged.\n- [Documentation validation #91](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48257662605) — successful signed build; PR #31 merged.\n- [Build Android APK #92](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48260274845) — successful signed main build after PR #31.
- [Build Android APK #73](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48242148493) — successful signed main-branch build after PR #24 (water supply management).
- Artifact: `DachaMate-Android-65` (26,771,685 bytes); digest: `sha256:eb109b29dcc7890f4d049a5a8b6cb7cfe17f2b0a22b128a16d3343e3751e40fb`.
- CI #56 nullable SharedPreferences compilation errors were corrected; subsequent PR and main builds passed.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation; do not request repeated iterative acceptance.
- RuStore submission requires a signed APK, at least three genuine phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
