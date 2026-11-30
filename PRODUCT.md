# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Brazilian users of digital banks who would otherwise retype their spending into a spreadsheet. They
already receive a notification for every card purchase and Pix, and they want the month's ledger to
appear without manual entry. Primary audience today: customers of C6 Bank, Nubank and Mercado Pago;
the supervised package list is configurable, so the audience is not limited to those three.

## Product Purpose

BigCash turns the bank notifications a user already receives into a clean, searchable, fully local
ledger: amount, direction, payment method, card digits and counterparty. Success means the user reads
the month — totals, ranked lists, searchable history — without typing a single transaction.

The app's core ritual is the **checkpoint**: the user marks a point in the ledger, and everything that
arrives afterwards accumulates against it. Returning to the app answers one question first — what
moved since my last checkpoint — before any period totals are read.

## Positioning

Security by refusing to connect: BigCash never asks for bank credentials, never uses Open Finance,
and never talks to the bank app or the bank's servers. Its only input is the notification the user
already sees on the lock screen, captured by an Android notification listener and parsed on the device.
A competitor that markets Open Finance integration cannot truthfully claim this mechanism.

## Operating Context

- Onboarding grants notification access through the system settings screen; the dashboard reports
  `Listener active` once granted.
- Purchases and Pix arrive as notifications from bank apps while the phone is in normal use; the app
  works the same offline, because there is no network path at all.
- Banks change notification wording without notice. The user repairs parsing in the calibration panel
  (raw history, rule CRUD, playground, failure list, reprocess history) instead of waiting for an app
  update.
- Checkpoint review: the user marks a checkpoint (after paying a bill, at the end of the week, before
  a trip) and later opens the app to see every movement that arrived since that mark, then narrows it
  by bank, direction (in/out), payment method (card, Pix, cash) and parse state.
- Monthly review happens in the dashboard (filters, full-text search, totals, manual corrections) and
  the summary screen (numbers and ranked lists, no charts).
- Export is manual: CSV/JSON files and JSON import, delivered through the share sheet.

## Capabilities and Constraints

- Manifest declares only `POST_NOTIFICATIONS` and `VIBRATE`; there is no `INTERNET` permission. Local
  only: Room database on the device, no analytics, no cloud, no account.
- Raw notification text is persisted verbatim before parsing, so a parse failure never loses a
  transaction; failures appear in their own list.
- Parsing is a data-driven, priority-ordered rule cascade (REGEX, MASK, KEYWORD) per bank, with
  cross-bank `*` rules and capture-group mapping; the engine lives in `:core:parsing`, is free of
  Android dependencies and is unit tested on the JVM.
- Monitored packages, rule sets and keyword maps are user-editable configuration, not hard-coded bank
  support.
- Checkpoints are first-class local records: marking one stores its timestamp and the ledger position
  it marks, so "since the last checkpoint" is a stored fact, not a computed guess after the app is
  killed.
- Notifications the user can edit cover successful and failed parses.
- `minSdk 26`, `compileSdk`/`targetSdk` 37, Kotlin + Jetpack Compose + Material 3, Hilt, Room.
- Cross-device sync, shared ledgers and server-side anything are out of scope by design.

## Brand Commitments

- Name: BigCash. The shipped identity is the "Liquid Glass" world already in
  `app/src/main/kotlin/com/bigcash/app/ui/theme/Theme.kt`: translucent layered surfaces, drifting light
  blobs, hairline highlight borders, mint/periwinkle/pink/amber accents, dark ink backgrounds, and
  haptic feedback on every meaningful action.
- Dark theme is an intentional first-class scheme, not an inverted light theme.
- Tone in UI copy is plain and direct about what was captured and what failed to parse; no financial
  advice, no gamified pressure.

## Evidence on Hand

- Real bank notification samples as JVM fixtures in
  `core/parsing/src/test/kotlin/com/bigcash/core/parsing/TestFixtures.kt`, exercised by
  `ParsingEngineTest.kt` and `RuleTypesTest.kt`.
- No screenshots, demo recordings or app-icon rasters are committed (`res` ships an adaptive icon XML
  only); visual evidence must come from a device capture, never a mock.
- No user counts, ratings, testimonials, press or benchmarks exist. Do not fabricate them in UI, docs
  or marketing surfaces.

## Product Principles

1. The device is the boundary. Anything that requires a network call, an account or a third-party
   connection is out, even when it would be convenient.
2. Never lose a source fact. The raw notification is stored before any interpretation, and a failed
   parse is a first-class state, not an error to hide.
3. The user owns the parsing. Bank wording changes are repaired in the app, by the user, without a
   release.
4. Claims stay checkable. The security promise is demonstrated by the manifest and the code, not by
   adjectives.
5. The span beats the period. Review starts from the user's own mark, never from the calendar.
