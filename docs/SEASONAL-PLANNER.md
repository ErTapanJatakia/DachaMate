# Offline seasonal planting planner

The V1 planting planner derives date-aware opportunities from the existing crop and Russian macro-region month windows.

## Behaviour
- Resolves common English/Russian crop aliases to the bundled crop identifiers.
- Returns the active sowing or outdoor-planting window when today's month falls inside it.
- Otherwise returns the next occurrence, including the next calendar year when the current season has passed.
- Preserves broad month-level source guidance and does not claim to model local frost, elevation, cultivar, or microclimate.
- Unknown crops return no recommendation rather than receiving a guessed crop window.
- Batch results are deduplicated and ordered by the next start date.

## Scope
This is deterministic offline planning logic. It is not a weather forecast, does not schedule notifications, and does not silently change a plant's recorded dates. User-entered dates and local growing conditions remain authoritative.

Automated regression coverage is in `PlantingCalendarPlannerTest.kt`.


## In-app presentation
The crop encyclopedia displays the next indoor-sowing and outdoor-planting date ranges for the selected macro-region. Each date range is marked as active or upcoming and localized for English (India) and Russian. These are broad month-derived planning windows, not precise daily agronomy or frost predictions.
