# Changelog

All notable changes to BigCash are documented here. The format follows Keep a Changelog and the project
uses Semantic Versioning.

## [1.0.17] - 2026-12-02

### Added

- Exclude keywords: notifications containing any configured word are dropped before parsing. The list is
  global in `Parsing engine` and can be extended per monitored package in `Edit package`.
- The package row shows the keywords it ignores, and deleting a package removes its keyword list.

### Fixed

- Settings cards breathe: `GlassSurface` accepts a vertical arrangement and every settings section now
  spaces its fields instead of stacking them edge to edge.
- Release APKs are signed with a permanent keystore restored from repository secrets, so a new build
  installs over the previous version; CI fails instead of shipping a debug signed APK.

## [1.0.8] - 2026-11-29

### Fixed

- Restored the AGP 9.3.1 / Gradle 9.5.1 toolchain required by the convention plugins in `build-logic`;
  the previous downgrade to AGP 8.7.3 broke managed-device and DSL configuration during compilation.
- Added the missing Compose imports (`PaddingValues`, `border`, `TextAlign`, `remember`) that failed the
  release Kotlin compilation.
- Release workflow now runs unit tests for every module, uploads the APK through a glob that fails when no
  file is produced, and declares `contents: write` so the GitHub Release step can publish assets.

## [1.0.0] - 2026-11-27

### Added

- Notification listener with configurable monitored packages for C6 Bank, Nubank and Mercado Pago.
- Raw notification capture (title, text, big text, package, timestamp, hash) that never discards content.
- Cascading parsing engine with regex, mask and keyword rules ordered by priority and scoped per bank.
- Calibration panel: raw history, rule CRUD with reorder, playground with per-rule traces, failure list and
  history reprocessing.
- Dashboard with combinable filters, full-text search, totals, tags and manual correction of transactions.
- Monthly summary built from numbers and ranked lists.
- Local notifications confirming recorded transactions and failed parses, with editable templates.
- CSV/JSON export, JSON import and share-sheet delivery.
- Liquid Glass design system with drifting light blobs, glass surfaces and dedicated light/dark palettes.
- Unit tests for the parsing engine using real notification wording from the three supported banks.

### Notes

- Room 3 (`androidx.room3`) requires `@ColumnTypeConverters` and an explicit `SQLiteDriver`; the database
  uses `BundledSQLiteDriver` with destructive fallback migrations for version 1.
- Room 3 annotations live in `androidx.room3:room3-common`, which the room convention plugin adds
  explicitly.
