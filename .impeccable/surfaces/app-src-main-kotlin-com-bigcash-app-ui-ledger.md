---
version: 1
slug: "app-src-main-kotlin-com-bigcash-app-ui-ledger"
primary_target: "app/src/main/kotlin/com/bigcash/app/ui/ledger"
related_targets: []
---

# Surface: ledger (app.bigcash.ledger)

Scope: the whole app shell plus the checkpoint review surface and its siblings (history, monthly
summary, settings, calibration). Visitor mode: Operate.

Audience: Brazilian digital-bank users who will not type transactions. Job: mark a checkpoint, come
back, read what moved since it, narrow by bank / direction / method / parse state. Constraints:
offline, no Open Finance, calibration capability preserved, phone first.

## Direction contract

THESIS: The ledger opens on the user's own span, not on the calendar: one running total of everything
since the checkpoint, then the movements that produce it. The refused default is the fintech hero
card — gradient balance, donut chart, decorative chrome.

OWN-WORLD: Asphalt instrument. Grounds `#0B0F14` dark and `#F4F6F8` light, panels `#141B23` /
`#FFFFFF`, single hairline dividers `#22303C` / `#E3E7EC`, text `#E8EDF2` / `#0F1620`, secondary
`#97A3B0` / `#5B6672`. Four semantic signals only: income `#2ED47A` / `#0B7A45`, expense `#FF6240` /
`#C4361A`, partial `#F0B23C` / `#8A5A00`, failed `#7C8A99` / `#66707C`. Type: Roboto for words,
monospace for every amount, timestamp and count. Density: 56 dp rows, 1 dp dividers, 11 sp uppercase
labels at 0.6 tracking, no shadows, no blur, no gradients.

STORY: The newcomer sees a bank notification become a line inside a span, believes the app builds the
ledger by itself, and marks a checkpoint so the next visit answers one question first.

FIRST VIEWPORT: Top third — the open span's total in 34 sp monospace, its sign in the semantic colour,
and one line of span provenance (`desde 12 nov, 14:03 · 3 dias`). Directly under it, a horizontal
filter strip of Material 3 filter chips (banco, direção, método, estado). Below, the checkpoint rail
(vertical, left by default, switchable right in settings) threading a list of 56 dp rows: time in
mono, counterparty, amount right-aligned in its semantic colour, capture state as a dot. The FAB
"Marcar checkpoint" sits bottom-end above the navigation bar; the navigation bar holds three
destinations.

FORM: user-pinned direction, chat-confirmed palette; no concept roll applies.
seed: none (pinned): "Opção A, mas pensado pra ser bonito tanto no dark como no light mode"

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the
verdict, DESIGN.md, and every shipping raster carrying its provenance

## Open decisions

- Custom font: not used. Roboto and the platform monospace only.
- Calibration: four existing tabs (Raw, Rules, Playground, Failures) repainted into this world, order
  unchanged.
- Checkpoint history: a list of spans; each checkpoint closes the previous one and opens a new one.
- The checkpoint notification is its own channel, reusing the existing app-notification settings.
