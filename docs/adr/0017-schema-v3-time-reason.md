# Schema v3: time, reason and migration

Status: accepted 2026-12-17 after the 0.3.0 grills. Ships in 0.3.0.

Amended 2026-12-18 by owner decision: a slip reason is **optional** and never
blocks recording. Empty or whitespace-only input records as no reason and
omits the `reason` field (never `""`). A present reason is still trimmed,
whitespace-collapsed to 1–120 code points, and a blank-present or over-long
present value still fails closed. The form label is “Reason” with an empty
placeholder and no helper line; no “optional” wording is added.

## Context

0.3.0 adds an optional time of day, an optional reason note for newly recorded
slips, the linked-slip fields (ADR 0016), and the backdated-slip preview fix.
All ride one schema bump: v3. Older builds read a v3 file as read-only for the
whole file, so the fields are pinned once.

The grills surfaced the hard edges: historical v1/v2 slips cannot invent a
reason or a time; the core must stay clock-free while timed spans need a
current time; `localDate`-only replay sorting must not change; and the escape
path must work on read-only and corrupt files without parsing them.

## Decision

### Payload

- Envelope `v = 3` for new events. New optional fields are omitted when absent,
  never written as `null`.
- `setup.data` gains optional `time: {"hour": 0..23, "minute": 0..59}`. Both
  fields are present when `time` is present.
- `slip.data` gains optional `reason` (string), optional `time`, optional
  `chainId` and `chainIndex` (ADR 0016). `chainId` and `chainIndex` are present
  together or both omitted.
- A present `reason` must be non-blank and at most 120 code points. It is
  optional on new slips and historical/migrated slips may also omit it.
  Absent/blank input is omitted rather than written as `""`.
- A present `time` is validated to the range above; no partial time is accepted.
  An invalid time, reason or chain field makes the line malformed and the file
  corrupt, as with any other malformed line.
- No derived state is encoded: no rank, title, streak, fill, glow, mean,
  chain size or reason list.

### Migration and version behaviour

- Schema version is 3. v1 and v2 known events decode in memory with the new
  fields absent and are rewritten as v3 on the next save, as v1 already was.
  Unknown kinds stay verbatim; unknown fields on known lines are not promised
  and are dropped on rewrite.
- Reason validation applies to newly recorded slips in the repository and UI;
  a slip without a reason is already valid, so replay never requires one. A
  v3 slip without a reason is valid when it came from a v2 slip, a migration or
  a new slip recorded with an empty/whitespace reason box; a blank or oversized
  reason that is present is malformed.
- A line with `v > 3` makes the whole file read-only: no vessel is shown, every
  append and per-vessel delete is refused, and export/delete-everything still
  work without loading the log.
- Corrupt files are strictly no-write on open: no migration, append or reformat.
  A corrupt notice never shows raw parser text, raw JSON fragments, habits or
  reasons. Diagnostics go to logs only.

### Time arithmetic

- Time is civil local time with no zone and no DST correction. Nominal minutes:
  `(asOf.date − anchor.date) × 1440 + (asOf.minuteOfDay − anchor.minuteOfDay)`.
- When both the anchor and the as-of end have a time, days =
  `max(0, floor(nominalMinutes / 1440))`. Otherwise days = whole calendar days
  between the dates, clamped at 0.
- The old rule stays for day-only spans: anchor day 0, next day 1. Timed spans
  are the nominal-minute rule above (Monday 15:00 → Tuesday 15:00 = 1;
  23:50 → 00:10 = 0).
- The core never reads a clock. The UI passes `today` and optional current
  `TimeOfDay`; no timers are used; values refresh on load/resume/action.
- Replay order stays `(localDate, seq, id)`. Time is payload only. A same-day
  event's order is its append order.
- Start time is immutable like start date. Existing v2 vessels keep day-only
  anchors; no retrofit event. New vessels may set a start time.
- A future local date is refused; today with a time later than the UI's current
  time is refused; a negative span clamps to 0. Already-dark remains the existing
  meaning: the slip's derived `daysLost == 0` at its date/time.
- Preview for a slip or chain replays the log to the chosen date/time and
  applies the proposed slips in order. Its result must equal post-write replay;
  there is no second calculation path for days lost or rank.

### Reason

- Optional free text: an empty or whitespace-only box records as no reason and
  omits the `reason` field (never `""`). When present, it is trimmed,
  newlines/whitespace collapsed to single spaces, 1–120 code points, emoji
  allowed. Immutable once written; historical repair stays a `slipUndone` plus
  a new slip, not an edit. A blank-present or over-long present value fails
  closed.
- Label is “Reason” with an empty placeholder and no helper line; no
  “optional” label and no `Required` error copy. The field never blocks the
  Confirm action when left empty.
- Shown on the confirmation body, the fall/receipt and the Chronicle row only
  when present (the “Reason:” line is omitted otherwise); ellipsized to two
  lines in the Chronicle, full in the receipt.
- One reason per occasion is copied into each linked slip; a linked occasion
  with no reason shares an absent reason.

### Export and escape path in 0.3.0

- Export record is reachable from the normal switcher menu and from read-only
  and corrupt notices, alongside Delete everything on those notices. No About
  screen yet.
- Export streams raw log bytes through the system document picker without
  parsing; cancel is a no-op; a failing stream leaves the log untouched. Copy
  says it is a raw copy, includes reasons, is not a backup, and has no import.
- Delete-everything requires typed `DELETE`, works without loading, writes an
  empty file atomically, and lands on Setup. Notices stay generic.
- Owner decision 2026-12-18: downgrading to shipped 0.2.1 after the first v3
  write is out of scope; no warning or manual downgrade check is carried.
- No new permissions and no `INTERNET`.

## Consequences

- Tests cover v2→v3 migration, v1→v3, mixed v1/v2/v3, unknown kinds, v4 freeze,
  time/ reason / chain validation, timed arithmetic across DST/zone changes,
  non-sorting time, preview == replay, backdated chains, read-only/corrupt
  export/delete, and the corrupt no-write rule.
- The repeated historical sentence "v2 is current" changes to v3; README and
  store listings wait for the release.
- The release is held as a draft until the owner tests on the physical phone,
  including the first TalkBack pass and the gesture-nav/inset pass.

## Alternatives rejected

- **Preserve v1/v2 known lines verbatim.** Existing v2 already upgrades known
  v1 events on save. Old slips stay valid because new fields are optional on
  read; present reason validation applies only when a reason field exists.
- **Raw-JSON merge for unknown fields on known lines.** No such promise exists;
  future schema changes freeze the whole file. It adds codec complexity without
  user-visible gain.
- **Time in replay sort order.** It would move existing same-day events and
  change derived ranks and lost days.
- **Zoned elapsed time.** It makes day counts depend on device timezone and DST
  at read time; the model stores no zone.
- **Retrofit start time onto existing vessels.** Start date is immutable and
  setup runs once; existing anchors stay day-only.
- **Mandatory reason on every slip.** It blocked recording and made an empty
  box silently disable the button; the owner decided 2026-12-18 that reason is
  optional and an empty box omits the field. Present blank/over-long values
  still fail closed.
- **Require reason at codec decode for every v3 slip.** Migration from v2
  would make old slips unreadable, and now new slips may omit it too.
- **Tolerate a missing chain index.** Chain fields are a pair; index gaps after
  an undo are allowed, malformed pairs are corrupt.
