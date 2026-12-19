# Linked slips are one occasion

Status: accepted 2026-12-17 after the 0.3.0 grills. Ships in 0.3.0 (schema v3).

## Context

Some abstentions have parts that slip together or one after another: a single
occasion can empty several tanks. Each is a real slip on its own tank and must
stay one: the rank after each is the actual mean of the tanks left, and each
tank keeps its own days held. The missing piece is the link and the order, not
a merged event. The Chronicle also had no way to show that three rows belonged
to one occasion.

The 0.3.0 grills settled the payload shape, the atomic write, the receipt and
Chronicle presentation. They also confirmed that the frozen rules — no in-app
undo, the average is per slip, time is payload and never a sort key — already
answer several open questions from the earlier note.

## Decision

### Shape

- Every slip of one occasion carries a shared `chainId` (non-blank string,
  generated as a UUID by the repository) and `chainIndex` (0-based integer
  position). Both fields are present or both absent. Single-tank slips and
  Together-mode slips omit both.
- There is no chain event kind and no `chainSize`. Each slip is self-contained.
- One occasion has one local date, one optional time and one reason, copied
  into each slip payload. Order is `chainIndex`; `seq` is assigned in the same
  order, so replay order and occasion order agree.
- Cross-midnight slips are two occasions. An undone slip leaves a gap in an
  occasion's indices; gaps are allowed and never renumbered.
- Replay fails closed on a chain with an unknown tank, a duplicate tank, a
  duplicate index within the chain, or more slips than the vessel has tanks.

### Recording

- Existing "Record a slip" flow picks 1–10 tanks in order. One pick is an
  ordinary slip; two or more are linked slips. The picker shows order numbers,
  toggle selection, and explicit move-up/move-down controls at 48dp targets.
  Duplicate picks are impossible; an already-dark tank can be picked and shows
  0 days.
- One confirmation lists every pick in order with its days held and rank step,
  the overall before → after, the date/time and the reason. "No" stays the
  emphasised choice. Nothing is written until Yes.
- All N slips are appended in **one** atomic file replace: consecutive `seq`
  values, one temp file, `force(true)`, one `Files.move(..., ATOMIC_MOVE,
  REPLACE_EXISTING)`. A failure before the move leaves the file untouched; a
  partial occasion is impossible.
- Together mode has one tank and never uses the link flow.

### Receipt, Chronicle and average

- One summary receipt replaces N stacked fall dialogs. It lists each slip in
  order (tank, lost days crossed out, rank step or held), the date/time, the
  reason, the overall before → after means, and the current vessel. If every
  picked tank was already dark, the Already-dark summary is shown instead.
- The Chronicle keeps one row per slip. Rows of a chain are grouped under a
  light occasion marker, groups are newest first, and rows inside a group are
  in `chainIndex` order. Every row shows the reason when present.
- "Average days held" remains the frozen per-slip average: sum of every slip's
  lost days divided by the slip count. A three-slip chain counts three slips.
- There is no chain-level undo. The app still has no in-app undo; a historical
  `slipUndone` line replays only.
- UI copy says "linked slips" or "same occasion", never "relapse".

## Consequences

- `SlipRecord` carries `chainId` and `chainIndex`; the Chronicle groups by them
  and a preview applies the whole chain in order.
- A crash cannot leave half a chain; the existing `appendMany` write pattern is
  used with one `log.save`.
- If a chain slip is later undone by a replay-only `slipUndone`, the remaining
  rows keep their indices and the group tolerates the gap.
- Tests: chain round-trip, atomic batch failure, duplicate tank/index refusal,
  chain preview == post-write replay, summary receipt data, Chronicle grouping
  and per-slip average.

## Alternatives rejected

- **A chain event kind.** It creates a second source of truth and an orphan
  risk if a slip is removed.
- **Previous-slip pointers.** Order would depend on another event's presence.
- **A stored `chainSize`.** It can disagree with the slips; index gaps after an
  undo are harmless.
- **Several separate atomic appends.** A crash between writes leaves a partial
  occasion.
- **Chain-level undo.** It contradicts the no-in-app-undo rule; per-slip
  `slipUndone` replay already exists.
- **Average counted once per chain.** The frozen average formula is per slip.
- **One date per slip inside a chain.** One occasion has one date/time/reason;
  crossing midnight is two occasions.
- **"Relapse" in UI copy.** It is clinical framing; use neutral wording.
