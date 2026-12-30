# unhook — state

Last verified 2026-12-30 (`0.4.2` released as `v0.4.2`; `0.4.1` released as
`v0.4.1`; tiered release verification ran on API 26 and 36 — see Status).
This is the public resumption point; private details stay out of this repository.

## What it is

A quiet Android record of the habits you are stepping away from. Each habit is
one vessel with a required name, 2–10 tanks in split mode or one in together
mode; the rank is the average of the tanks; a slip empties one tank and the rank
falls; the chronicle keeps every title lost. Several vessels share one local log.
No daily check-in, no network, no account.

The plant model is historical (ADR 0001/0002). The one-vessel/three-tank model is
ADR 0005; multiple vessels, 2–10 tanks and schema v2 are ADR 0006. The native
chrome is ADR 0007; the glass material is ADR 0008; the chosen shelf layout is
ADR 0009; visual proof is the phone (ADR 0010); the graphite/daylight, dark-only
identity and the drawn-down mark are ADR 0011; per-vessel delete, the
last-vessel delete-everything and the existing-progress start date are ADR 0012;
the seal's within-rank light is ADR 0013; the 90-day cell glass and ladder are
ADR 0014; the habit rename is ADR 0015; linked slips are ADR 0016; schema v3
time, reason and migration are ADR 0017.

## Status

**0.3.0 (schema v3) is released 2026-12-19 as `v0.3.0`** (GitHub release,
`unhook-v0.3.0-release.apk`, SHA-256 `ca1f492c…dfa`), owner-signed 2026-12-19.
Non-phone release verification was completed 2026-12-19 (signed artifact,
emulator smoke API 26/33/35/36, canaries, fixtures/install-over, store captures,
release record); final-artifact phone smoke, the physical-phone gesture-nav/
inset pass and final-tree v4/corrupt notice checks also ran on the TECNO
2026-12-19. The **TalkBack** pass is not a gate (owner decision 2026-12-19): no
screen-reader pass is required and the app makes no accessibility claim. The
Orion listing tracks the latest GitHub release (`releaseKeyword: apk`) and
already shows 0.3.0 — no store client/issue action was needed.

0.3.0 adds optional time of day, linked slips (ADR 0016), an optional slip
reason — never required; an empty box omits the field — with the
backdated-preview fix (ADR 0017), Export record reachable from the switcher and
the delete-everything escape path on read-only and corrupt notices, an
IME-safe dialog shell, and the UI fixes listed under Built. Schema v3; v1/v2 known events migrate to v3 on the
next save; a v4 line freezes the whole file read-only. The previous identity
work (graphite/daylight, 90-day glass, clock-arm seal, per-vessel delete,
existing-progress start date, habit/tank rename and 0.2.1's record) is
unchanged. About/export-crisis/feedback and the opt-in app lock remain 0.4.0
(crisis resources was later dropped by owner decision 2026-12-28).

**0.4.0 was released 2026-12-25 as `v0.4.0`** (GitHub release,
`unhook-v0.4.0-release.apk`, SHA-256 `8f0606c4…402c`) with 2-step Setup,
elapsed day clock, per-tank Chronicle, tank history by month and About.

**0.4.1 is released 2026-12-26 as `v0.4.1`** (GitHub release,
`unhook-v0.4.1-release.apk`, SHA-256 `73901159…54b5`), signed 2026-12-26.
Tier 2 verification ran on the signed release: `./gradlew check
assembleRelease` green (211 JVM + 7 buildSrc tests); certificate, permissions
and `allowBackup=false` verified; install-over 0.4.0 with a seeded v3 log on
API 26 + API 36 emulators kept the vessel and left the file SHA-256 unchanged;
clean-install split (2-tank) and together (1-tank) core flows, slip →
Are you sure? → receipt, Home, Chronicle, Rename and force-stop/relaunch
passed on both; 320dp/200% Chronicle and tank history wrapped without clipping
on both. Physical phone smoke is not required by Tier 2 (not rerun on the
release artifact); TalkBack is not a gate (owner decision 2026-12-19). 0.4.1
adds the rebuilt Tank History (current hold card, history summary with longest
hold, continuous hold timeline newest first, exact timed durations, linked
notes, reasons and a rank-outcome line under the slip details) and the
vessel-history ledger in Chronicle (by month, tappable tank rows); slip
confirmation/receipt and Chronicle now show exact timed durations, and
`currentProgress` follows replay order for same-day slips. Store
`04-chronicle.png` was recaptured on API 36. Release record:
[`docs/releases/v0.4.1.md`](releases/v0.4.1.md).

**0.4.2 is released 2026-12-30 as `v0.4.2`** (GitHub release,
`unhook-v0.4.2-release.apk`, SHA-256 `001f12c3…3112`), signed 2026-12-30.
Tier 2 verification ran on the signed release: `./gradlew check
assembleRelease` green; certificate matches 0.4.1, permissions unchanged and
`allowBackup=false`; install-over 0.4.1 with seeded v3 data on API 26 + 36 kept
the file intact; clean-install core flow (Setup choosing "No time" stores the
Begin-tap time, Home mounted at elapsed 00:00, slip → Are you sure? → Already
dark receipt, Chronicle, force-stop/relaunch) passed on both; Home elapsed
labels checked at 320dp/200% on both. 0.4.2 changes Setup's "No time" choice to
stamp the moment Begin is tapped into `setup.time`, so new vessels start at
00:00 and tick to day 1 after 24 hours; legacy untimed vessels and no-time slips
keep the calendar-day fallback. Release record:
[`docs/releases/v0.4.2.md`](releases/v0.4.2.md).

**0.4.0 candidate, 2026-12-25 (released as `v0.4.0`; superseded by 0.4.1).**
One candidate containing:
2-step Setup with explicit choices (date/time must be chosen, Split tank names
required, saveable draft, Material 3 time picker, no 5-minute quantization);
slip-reason UX fix at the unchanged 120-code-point
cap (no silent drop, neutral counter); Chronicle report cards (one cumulative
**Progress so far** card from start date to today + compact **By month** rows;
the Canvas History graph was built, rejected on the phone, and deleted); and
0.4.0 About (quiet Home affordance, vessel-scoped switcher, Export record
moved from switcher into About and kept on read-only/corrupt notices, Discord
+ GitHub external rows, Feedback row with the owner-supplied address as a
`mailto:`-only target never rendered in the UI, privacy/licence/version).
`./gradlew check assembleDebug` green (196 JVM tests, detekt, lint, merged-
manifest gate). Verified on the TECNO KJ6 with a generated demo log (real log
restored byte-for-byte each time, SHA-256 verified; Daltonizer shortcut and
screen timeout restored every session; screenshots in `design/local/
phone-session/`). The phone currently has this debug build installed over the
real log. Released as `v0.4.0` on 2026-12-25; the held items (app lock behind
ADR 0018) stay for a later release; crisis resources were dropped by owner
decision 2026-12-28 (never built, no section or link). Detail: "Grill round
decisions" and "Phone-feedback rebuild" under Decisions/Built below; design
artifacts under `design/local/next/` (local-only) and FigCraft docs
`unhook-setup-flow`, `unhook-day-count`, `unhook-chronicle-graph` (superseded),
`unhook-about-applock`, `unhook-home-chronicle-v2` in
`~/Documents/ArtCraft/Agents/FigCraft/`. Local grill prompts saved at
`design/local/next/grill-prompts/` (Claude Build + Qwen Domain; answers were
reconciled in-chat and are summarized in the decision entries).

| | |
|---|---|
| Display name | unhook |
| Package id | `io.github.hammer1900.unhook` |
| Repository | `hammer1900/unhook` |
| Licence | GPL-3.0-or-later |
| minSdk / target / compile | 26 / 36 / 36 |
| Version | `0.3.0` (versionCode 4), released 2026-12-19; previous `0.2.1` (versionCode 3) |
| Schema | v3; v1/v2 migrate on save; future v4 is read-only |
| Base | `cortinico/kotlin-android-template` @ `8270dd1…` |
| Tests | 196 JVM tests; 7 buildSrc gate tests |

## Device coverage and assurance policy (2026-12-17)

Owner decision, 2026-12-17: the 2026-12-15 matrix gate ("Nothing in Next starts
until the matrix is filled in…") is **retired by replacement**. The exhaustive
API × width × font grid is permanently retired; do not reopen it. The whole
obligation is the **Assurance policy** in `AGENTS.md`; `Next` is unblocked.
Retired explicitly: routine 360/411/480 dp widths, font scale 1.5,
portrait+landscape at every width, routine API 30/33 emulator passes beyond the
release smoke, and the "About" smoke step (the screen does not exist).

"Confidence" means only: these checks passed on this artifact and configuration
— never a claim about untested devices, versions, locales or assistive tech.
Release smoke uses default x86_64 emulator images (`-gpu software`; AOSP ATD
images render blank): API 26 floor, 33 baseline, 35 Android 15 edge-to-edge, 36
target, plus the 320dp/200% 10-tank six-digit canary on API 26 and 35, 800 dp
landscape, one rotation and one force-stop/relaunch. One dated record per tag or
store update is written to `docs/releases/vX.Y.Z.md` before tagging.

Emulator evidence so far:
- 2026-12-17 API 26 default image: Setup → Home → empty Chronicle → Record slip
  → Are you sure? → Fall receipt → Done → Rename; 411dp/1.0 and 320dp/200%
  10-tank canary (found the six-digit clip). System bars/insets OK.
- 2026-12-17 API 30 default image: boots and renders; flow not yet run.
- 2026-12-18 API 35 default image
  (`Android/sdk_phone64_x86_64/emu64x:15/AE3A.240806.019/12368160:userdebug/test-keys`),
  320dp (1080×1920, density 540) at 200%: Ledger 10-tank six-digit 100000 count
  visible; Record dialog on Ledger with 10 tanks, reason focused and AOSP
  keyboard open keeps both Cancel and Record the slip above the IME (compact
  dialog layout); Confirm, Reason, Yes/No, receipt Done and Chronicle reason
  content reachable by scrolling; screenshot
  `design/local/screens/030-phone/56-emu35-320-200-ledger-kb.png` and Ledger
  home `50-emu35-320-200-ledger.png`. API 35 1.0 emulator keyboard pass not
  completed (emulator exited during final 1.0 setup).
- 2026-12-18 API 26 default image
  (`Android/sdk_phone_x86_64/generic_x86_64:8.0.0/OSR1.180418.004/4931640:userdebug/test-keys`),
  320dp/200%: Ledger 10-tank six-digit count visible; AOSP keyboard Record
  dialog with reason focused keeps Cancel / Record the slip above the IME at
  both 1.0 and 2.0; screenshots `54-emu26-320-200-ledger.png` and
  `55-emu26-320-200-ledger-kb.png`.
- API 33 and 36 default images installed; full release smoke not yet run.
- 2026-12-18 physical phone, TECNO KJ6 (Android 13 / API 33, 360×820, dark,
  gesture nav, generated demo log only, real log restored byte-for-byte): this
  was run on the build before the final compact-padding refinement of the same
  dialog shell (normal-height layout values unchanged); the phone later went
  offline before the final re-smoke. Gboard at 1.0 and 2.0 on Record
  single/linked with reason focused, Rename, DeleteEverythingDialog,
  DeleteVesselDialog and TimePicker; actions stay above the keyboard;
  optional-reason empty/present flow, Confirm/receipt/Chronicle omit/show
  Reason, linked flow, v4/corrupt notices, Export record picker cancel and
  Delete everything dialog; screenshots 40–47 in
  `design/local/screens/030-phone/`. TalkBack still never verified; physical
  gesture-nav/inset API 35/36 pass still owed.
- 2026-12-19 non-phone release verification: signed release artifact
  `unhook-v0.3.0-release.apk` SHA-256 `ca1f492c…dfa`, 8,653,553 bytes, cert
  matches 0.2.1 (`992a2ab9…`), `allowBackup=false`, no `INTERNET`, only the
  AndroidX signature permission; full record in
  [`releases/v0.3.0.md`](releases/v0.3.0.md). API 26 final artifact: split
  flow, notices, 320dp/200% canary, API 26 Rename keyboard fix
  (`windowSoftInputMode=adjustResize`); API 33: split flow, notices, exact
  published 0.2.1 install-over with seeded v1/v2/v3 fixtures; API 35: split
  flow, 320dp/200% canary, 800dp landscape, mid-flow rotation; API 36: split +
  together flows, final-artifact store captures. Phone was offline; final
  phone smoke/TalkBack/gesture-nav passes remain owed. Store screenshots
  refreshed from neutral demo data (1080×1731, status/nav cropped) in
  `docs/images/` + `fastlane/`; changelog 4 and release notes drafted.
- 2026-12-19 physical phone final-artifact smoke and gesture-nav/inset pass,
  TECNO KJ6 (API 33, 360×820, gesture nav), signed release artifact
  `ca1f492c…dfa` verified on device, neutral demo data only, real log backed
  up and restored byte-for-byte (`0485d3d3…0db5`): split 2-tank setup, empty
  reason flow, time+reason flow (future time refused, Gboard dialog above IME),
  already-empty flow, switcher (Rename, New vessel, Export picker cancel,
  per-vessel delete, last-vessel typed delete), linked slips with Move
  down/up and same-day reason, Together cliff setup + receipt, force-stop
  relaunch kept the log, Chronicle rows/average, edge-back and home gestures.
  TalkBack was only briefly probed (initial focus on Setup title and Home
  switcher row); traversal via injected swipes stalled, so the full TalkBack
  pass is still owed. Phone state restored (original debug APK, accessibility
  services, touch exploration 0, colour-correction shortcut, font scale, nav
  mode); screenshots 70–102 in `design/local/screens/030-phone/`.
- 2026-12-19 final-tree v4/corrupt notice checks on the phone (debug build from
  the working tree, fixtures injected with `run-as`; release builds are not
  debuggable, documented limitation): v4 `READ ONLY` notice with schema v4
  body, Export record dialog → system picker cancel left fixture unchanged,
  typed-`DELETE` Delete everything emptied the file and returned to empty
  Setup; corrupt `UNREADABLE` notice with `Line 2 could not be read. The
  record is unchanged.` (no raw parser text), Keep left fixture unchanged,
  typed `DELETE` emptied the file and returned to empty Setup. Screenshots
  103–107. Real log restored byte-for-byte and original debug APK reinstalled.

Phone-only baseline debt:
- OEM keyboards other than Gboard; ADR 0010 manual visual matrix; store
  screenshots refresh with neutral demo reasons/times/chains.

TalkBack is not a gate (owner decision 2026-12-19): no screen-reader pass is
required and no accessibility claim is made.

Accepted gaps by policy: API 27–32 and 34 are not separately tested; 360/411/
480 dp, font 1.5, tablet portrait, multi-window and RTL/Arabic locales are not
routine gates. Revisit RTL when localization starts. A check that has never
passed (OEM keyboards, physical edge-to-edge) is baseline debt, not a
standing exception; exceptions are per release, dated, scoped to one
previously-passed check, and cannot auto-renew past two releases without dated
owner re-acceptance.

## What exists

- Gradle 8.14.7, AGP 8.13.2, Kotlin 2.5.0, Compose BOM 2025.12.01. JDK 17;
  Kotlin/JVM target 17. One `app` module; the template's catalog, detekt/ktlint,
  JVM tests and CI are kept. The MIT notice is in `THIRD_PARTY_NOTICES.md`.
  Lora and Raleway are bundled (SIL OFL 1.1, `res/font` and `assets/licenses`).
- One runtime third-party dependency: `kotlinx-serialization-json` 1.13.0. The
  test-only JUnit dependency remains.
- `record/`: `Event`/`EventData` (v3 setup/slip with optional time, optional
  slip reason, chainId/chainIndex), the `Rank` ladder, `EventCodec` (v1/v2→v3
  migration, mixed versions, unknown kinds verbatim, strict v3 validation), the atomic
  `EventLogFile`, `Replay.deriveAll` (grouped by vessel; time-aware nominal day
  counts), `Replay.previewSlips`, `chronicleGroups`, the `RecordRepository`
  (single and atomic linked-slip batch append, preview, setup/rename/undo,
  export/delete) and `AverageDaysHeld` (per slip).
- `vessel/`: pure `VesselGeometry`, display names with duplicate ordinals and the
  accessible summary.
- `ui/`: near-black page, bundled Lora/Raleway, 90-day cell glass with a terminal
  nub and day counts above, component names below, the clock-arm seal, Home
  (name/rank on the page, one full-width graphite shelf with the Chronicle row
  and the filled action), names-only switcher with the click target limited to
  name + chevron, Rename, Setup (line fields, mode group, 2–10, neutral 4+ line,
  together confirmation, optional time row, How it works dialog), Record/Fall/
  AlreadyDark dialogs (ordered linked-tank picker, optional time, reason field,
  chain summary receipt, Before → Now order), the Chronicle with linked-slip
  groups, time and reason, the average days held line, read-only/corrupt notices
  with Export record and Delete everything, Export/DeleteEverything dialogs,
  previews. Notice pages apply status/navigation insets; form dividers and
  headings are unified; placeholders use full muted contrast; error copy is
  plain (raw parser text never shown). The seal is a graphite plate with a plain
  ring, seven radial clock arms and an interior light at the mean's position
  inside the rank. The launcher is the separate drawn-down three-tank mark. The
  tank glass is the absolute record; the seal is the rank position. The app is
  dark-only and does not read the system light theme.
- Edge-to-edge: `enableEdgeToEdge`, dark status/navigation bars, the shelf below
  them, navigation-bar and IME padding. The merged-manifest gate still runs on
  `check` and `assemble`.
- Five Home states plus the backdated and delete surfaces are the manual phone
  matrix, all in the dark identity: 360×800 knight, 320×640 200% banneret, split
  one-empty squire, all-empty prisoner, 90-day champion, the 60-day banneret, the
  Setup How it works dialog, the per-vessel delete dialog and the last-vessel
  typed confirmation. The five older states were checked on the phone; the new
  states are owed. There is no screenshot framework and no stored screenshots.
  The states show the near-black page, the full-width
  graphite shelf, the tank cell with its terminal nub, the day counts above the
  90-day glass, the names below, the 56dp clock-arm seal and the filled action.
- Interim device check 2026-12-05 on the TECNO KJ6 (Android 13, 360×820, dark,
  gesture nav) covered the previous visual build: the v1 demo log migrated to
  the habit name `Vessel`; Home, Setup with the 4+ line, the Record dialog and
  the Chronicle were checked. The 2026-12-06 comparison installed the Senior,
  Haiku and Palette builds on the TECNO (360×820, dark, API 33) with the same
  generated eight-vessel record. The layout was chosen then; the identity moved
  to graphite/daylight on 2026-12-07. The phone is not live. The 90-day cell,
  the 10-tank/320dp layout, the seal's 1/45 banneret step, the fall dialog,
  TalkBack and the 320dp/200% pass were owed at that date.
- **Phone pass 2026-12-12, TECNO KJ6 (Android 13, 360×820, dark, gesture nav),
  USB debugging, generated log only.** Checked on the device: Home with the
  Chronicle row, the switcher without "History", the Rename screen, a habit
  rename on a together vessel (the tank label follows), the average line
  (`Average days held: 65 days` for 30/75/91), the together slip dialog with no
  chooser, and ten tanks with a six-digit count at 360dp and at 320dp/200% text.
  Two defects were found and fixed that day: the day count clipped at six digits
  (it now shrinks to fit its cell, 7sp floor at 200% text), and the keyboard
  covered Save on Rename (`imePadding` on the shell). The real log was backed up,
  replaced by the generated one and restored byte for byte. Still owed: the five
  older Home states re-checked after the shelf change, the Rename screen with the
  keyboard at 200% text, the seal's 1/45 banneret step, the fall dialog, TalkBack,
  and API 35/36 edge-to-edge (the TECNO is 33).

## The rule

`rank = highest rung whose threshold is ≤ floor(mean(tanks))`

Ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
banneret 45, champion 90. A slip empties one tank. All empty is prisoner. The
floor clamps; lost days are recorded, not stored as a penalty.

The one-empty-at-a-gate one-rank promise is stated for **three equal tanks**.
With 2 or 4+ tanks the fall is whatever the average says. Two equal tanks at
knight (30/0) average 15: soldier, two ranks. Four or ten equal tanks at knight
with one empty average 22.5 or 27: squire, one rank. The fall shows the actual
means.

## Decisions worth knowing

- **Many vessels, one log.** One setup per vessel; a second setup for the same
  vessel fails; a new vessel appends. Existing vessels are immutable in mode,
  count, ids, start date and habit name. Setup never overwrites the log.
- **The habit name is the stable headline; the rank is the title you can lose.**
  The switcher lists names only; it is not a dashboard.
- **Split is 2–10, default 3, hard maximum 10.** Four or more states the
  arithmetic, not advice. Together is one tank and keeps the cliff confirmation.
- **The rank is the average of all tanks.** The three-tank promise is labelled;
  the uneven examples are three-tank examples.
- **The floor clamps.** No debt, scar, cooldown or hidden counter.
- **v3 is the current schema.** Known v1/v2 events are rewritten as v3 on save
  with new fields absent; unknown kinds stay byte-for-byte at their version; a
  v4 line freezes the whole file read-only. `seq` is global; replay groups by
  vessel and sorts by `(localDate, seq, id)`; time is payload only and never a
  sort key.
- **The Chronicle is derived** per vessel, oldest replay order reversed into
  newest-first groups. Rows of a linked chain stay together in chain-index order
  under one marker. A late slip recomputes it; an undone slip disappears.
- **The 4+ line is arithmetic.** “Each one is a smaller part of the rank.” No
  nudge, no block; it is neutral ink, not an error.
- **The glass is an absolute 90-day scale**, not the fullest tank. A 30-day tank
  is a third, 60 is two thirds, 90 is full; the day count continues above 90.
  There is no average line or tag; the mean appears once in the rank line.
- **Time of day is optional and civil/nominal.** A slip or a new vessel's start
  may carry an optional hour and a 5-minute-stepped minute. When both ends of a
  span have a time, days = max(0, floor((dateDiff×1440 + minuteDiff)/1440));
  when either end is untimed, whole calendar days apply. No zone or DST is
  stored or read; 23:50→00:10 is 0 days. Existing vessels keep day-only anchors;
  v1/v2 events are never backfilled. The UI passes date + current time; the core
  never reads a clock. Owner decision 2026-12-30: choosing “No time” in Setup
  stamps the moment Begin is tapped (`setup.time` is always present on new
  vessels) so the tank starts at 00:00 and day 1 lands 24h later; existing
  untimed vessels and slips with no time keep the day-only calendar fallback.
  No schema change.
- **A slip reason is optional and never blocks recording.** Empty or
  whitespace-only input records as no reason and omits the `reason` field
  (never `""`). A present reason is trimmed, whitespace collapsed to single
  spaces, 1–120 code points, emoji allowed, immutable once written. Shown on
  confirmation, receipt and Chronicle only when present (the “Reason:” line is
  omitted otherwise). A blank-present or over-long present reason fails closed;
  historical/migrated slips may omit it. The form label is “Reason” with an
  empty placeholder and no helper line; it never says “optional”.
- **Linked slips share one occasion.** Two or more ordered tanks in one flow
  share a `chainId`, `chainIndex`, date, optional time and reason copied into
  each slip; no chain event kind and no stored chain size. The single atomic
  save writes all N slips. One summary receipt; per-slip rows in the Chronicle;
  no chain-level undo; Together never links. `relapse` stays out of UI copy.
- **Average days held is the average run, not the average gap.** Sum the days each
  slip ended and divide by the slip count; an already-dark slip adds 0. Over all
  time. Undone slips do not count. A linked occasion counts each slip. The label
  says "held" because the number is the tank's run, not the gap between slips;
  the word is not "relapse".
- **Export record is available normally in 0.3.0.** The switcher menu exposes
  Export record in the normal app; read-only and corrupt notices keep Export
  record and Delete everything (raw bytes via system document picker; includes
  reasons; not a backup, no import; typed `DELETE` no-load empty write). Full
  About/crisis/feedback/app lock stay 0.4.0 (crisis resources dropped by owner
  decision 2026-12-28, never built). Owner decision 2026-12-18:
  downgrading after a v3 write is out of scope; no warning or manual downgrade
  check is required.
- **Grill round decisions, 2026-12-25 (owner; local mock agents + web Claude
  Build grill + Qwen Domain grill, reconciled against the code).** Next
  update = 2-step Setup, the Home day-cycle line, and the reason UX fix;
  the Chronicle History graph follows; 0.4.0 About follows; the app lock is
  a separate later release behind ADR 0018. What we build and deliberately
  leave out is in the bullets below; overruled objections are named at the end.
  - **Setup is two steps.** Step 1 (name + mode, Together cliff confirmation)
    writes nothing and has `Next`, never `Begin`. Step 2 shows start date,
    optional time, and (Split) tank count/names before `Begin`, with a factual
    footer that mode/start date/time/tank count can't be changed after Begin.
    No new required fields (tank names stay optional/fallback, time optional,
    date defaulted). Every draft field becomes saveable (today only date/time
    are; name/mode/count/names/confirmation are lost on rotation today) and
    Begin revalidates the full rule at submit. IME actions never submit:
    name = Next to Step 2 when valid, components = Next between fields, Done
    on the last dismisses only. System Back: Step 2 → Step 1 preserving the
    draft; Step 1 with vessels → Cancel. RenameScreen IME is a follow-up, not
    bundled. Mock: `design/local/next/setup-flow/brief.md`.
  - **Home day-cycle line.** Pure `DayCycle` from the existing nominal-minute
    math; timed vessels only, untimed tanks/vessels show no line (no midnight
    guess, no carried-over anchor time). Common boundary:
    `0h 40m since 22:00 · next day in 23h 20m` under the unchanged rank
    subtitle; mixed boundaries name the soonest in the header, per-tank labels
    only on wide (≤3/row) layouts. Already-dark slips keep resetting the
    anchor (shipped Replay), so the boundary visibly moves on a 0-day slip.
    Refresh is static on load/resume/action — `onResume` already reloads with
    fresh `now` (`MainActivity`/`UnhookApp.reload`) — with no ticker (ADR 0017
    stands). Day numbers/mean/rank math unchanged; no schema change.
    Mock: `design/local/next/day-count/brief.md`.
  - **Reason cap stays 120 code points; UX fixed only.** Stop silently
    dropping input: accept the draft, show a live `N / 120` counter and a
    factual limit line, and disable Record while over. Counter/error copy is
    neutral, never rust (rust is destructive-only). Label stays "Reason" with
    an empty placeholder and never says "optional". Verified in code:
    `EventCodec.optionalReason` already fails closed on decode over 120, so a
    >120 v3 line is `Corrupt` in 0.3.0 — no raise is taken, so no compat or
    schema decision is needed this round.
  - **Chronicle graph is "History", inside Chronicle, exact vertices.**
    Card at the top of `ChronicleScreen`; Home shelf and the Chronicle row
    unchanged (2026-12-17). Sawtooth vertices at setup/slips/today from replay
    output — no week/month bucketing, no per-day series; Y capped at 90 with
    an inserted crossing vertex where a segment passes 90 and a visible
    "Y capped at 90" note. Mean is primary; 2–3 tanks get named lines
    (tone + dash), 4–10 get mean + a faint cloud; no tap-to-isolate and no
    marker tap in v1 (the ledger is directly below). Windows 30d/90d/1y/All,
    default 90d, window carry-in preserved. Linked slips: per-tank drops at
    the shared date, one net mean drop, one `Linked slips · N` marker;
    already-dark tanks count but show no drop; undone slips absent. Copy is
    factual only — no streak/progress/goal/insight/badge language, no new
    metrics; neutral palette only. Pure `RunGraph` derivation, Compose Canvas,
    no new dependency, no schema change. Mock:
    `design/local/next/chronicle-graph/brief.md`.
  - **About gets a quiet Home affordance; Export moves into About.**
    Top-right muted `About` (48dp target, no icon), separate from the habit
    name; switcher stays vessel-scoped (vessels, Rename, New vessel, Delete).
    Export record moves from the normal switcher into About > Record (dated
    amendment of the ADR 0017 interim placement, recorded here and in ADR
    0017's follow-up note when shipped) and stays on read-only/corrupt
    notices; notices keep Export record + Delete everything and gain About as
    a third action (the 0.4.0 brief's "exactly one action, About" is stale and
    does not govern). About sections: Record (Export, Delete everything),
    App lock, Support (Feedback, Discord, Star on GitHub), Crisis resources
    (absent entirely until the locale is chosen — independently gated, does
    not block the rest of About), Privacy (with mail/external-link/export
    carve-outs), Licence + Version footer. External links use `ACTION_VIEW` /
    `ACTION_SENDTO` with `ActivityNotFoundException` handling, no
    `resolveActivity`, no `<queries>`, no `INTERNET`. Feedback address was
    supplied 2026-12-25 and is rendered nowhere in the UI — mailto intent
    only (owner condition, overriding the brief's selectable-address failure
    fallback). Still gated before ship: crisis locale + verified sources —
    **superseded 2026-12-28: crisis resources dropped by owner; no section,
    link, locale or sources.** (Discord invite `7UaEZS7xWD` was verified live and never-expires on
    2026-12-25; the brief's "still to be supplied" remains drift to correct
    in `brief-0.4.0.md`.) Mock: `design/local/next/about-applock/brief.md`.
  - **App lock = KeyguardManager confirm-credential, opt-in, own ADR and own
    release.** `createConfirmDeviceCredentialIntent` on all API levels: no
    new runtime dependency, no `USE_BIOMETRIC` permission, no custom PIN
    (a forgotten custom PIN with no backup/account/import is an unrecoverable
    gate). Copy says "device screen lock" / "ask for your device lock before
    the record opens" and never promises biometrics, encryption, or
    protection; the log stays plain JSONL. Opt-in and off by default; when
    enabled it asks on each foreground entry (the 2026-12-20 "comes up every
    time" is read this way, not as mandatory). Gate sits above every
    record-derived screen including notices, with export launchers registered
    above the gate so a picker result cannot be lost; the unlocked flag lives
    in process memory (ViewModel), never `rememberSaveable`. No enrolled
    lock → toggle cannot be enabled with a factual explanation; lock removed
    after enabling → app opens, lock turns off, and says so. Preference lives
    outside the event log and survives Delete everything. `FLAG_SECURE`
    stays off with no toggle in this release (recents preview risk accepted
    and stated; `setRecentsScreenshotEnabled` API 33+ may be reconsidered in
    ADR 0018; it leaves ordinary screenshots working). ADR 0018 (mechanism,
    per-device credential-screen behavior incl. whether biometrics are
    offered, lockout/failure, no-credential handling, escape-path guarantees)
    is written before any lock code; a biometric dependency/permission path
    would be Tier 3 and needs separate explicit approval.
  - **Overruled objections (recorded so they are not re-litigated).**
    Claude's single-page Setup (cheaper, but the owner's logged "visible/
    stepwise" feedback and the irreversible-defaults risk favour two steps);
    Claude's boundary-only cycle line and `00:00` for untimed (would hide
    elapsed hours the flaw names, and imply a boundary the model did not
    record); Claude's switcher About row (Home affordance chosen, subject to
    the 320dp/200% long-name canary); Claude's schema-v4-for-a-raise (no
    raise taken; UX-only at 120); Qwen's per-API biometric lock (dependency/
    permission/Tier 3 cost not taken; KeyguardManager path chosen); the
    mocked "Run" title, bucketing, tap-isolate and marker tap (exact-vertex
    History v1 instead); `FLAG_SECURE` (off, recents risk accepted).
  - **Small verified defects folded into the same work:** Setup draft fields
    becoming saveable (above); `deleteAll()` does not sweep orphan temp files
    from a killed mid-write `save()` — temp-file cleanup rides with the
    storage-adjacent changes and is verified on device; the state line "IME
    Done can submit" is corrected in substance: no IME submit handler exists
    in code; Done only dismisses while Begin is already enabled (device
    reproduction still owed as a check, not a code claim).
- **The ladder is frozen.** Ranks are derived, so retuning a threshold would
  rewrite every past title and the whole Chronicle. Not retuned in the 0.2.x
  line or 0.3.0; the 45–90 banneret gap stays.
- **The crest is the seal seen from above.** A graphite plate with a plain
  rank-coloured ring; the interior light is the mean's position inside the
  current rank; seven **radial clock arms** at 3/7/12/20/30/45/90 light to the
  current rank; gold at banneret and above; the rank word stays for
  accessibility. The arms are the user's favourite detail; keep their geometry.
  No assets, no icon dependency.
- **The app is dark-only.** The graphite/daylight palette is the only theme; it
  ignores the system light theme. The launcher is the drawn-down three-tank mark,
  not the in-app seal.
- **The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.** Not a runtime permission, not a
  network path. The gate forbids `INTERNET`.
- **The public repository is generic.** Fixtures, screenshots and commits use
  neutral names; the motivating case stays private.
- **The public page follows the app's words.** Topics are `android, android-app,
  apk, foss, open-source, kotlin, jetpack-compose, offline, privacy, sideload,
  day-counter, habits`; not `habit-tracker` (promises targets/check-ins),
  `digital-detox` (narrows the habit, and "detox" is an efficacy word),
  `self-control`, nor health/recovery topics. About: “A quiet Android record of
  the habits you are stepping away from. Offline; no ads, no analytics, no
  accounts. Kotlin + Jetpack Compose. GPL-3.0-or-later.” The README's Privacy
  line carries the same three negatives so About cannot outrun it.
- **Every public claim is checkable.** SHA-256
  `3500148a…ebc1c1` (the v0.2.1 asset) is the primary APK check; `apksigner` is
  optional because it needs the SDK. "Signed" means the author key, not a store
  review. No "never leaves the device", "100% private" or efficacy wording.
- **No demo GIF.** It stages the slip, and the confirmation is a mechanic, not a
  proof. The six screenshots carry the page. CONTRIBUTING and an issue template wait until
  there are contributors.

## Built

- **0.4.1, 2026-12-26 (released as `v0.4.1`).** Tank History rebuilt into the
  current-hold card, history summary (held previously, completed holds, slips
  recorded, longest hold) and continuous hold timeline newest first; exact
  timed hold durations (`heldMinutes`/`heldTimed`, hours and minutes) flow
  through slip confirmation, receipt, Chronicle and Tank History; linked slips
  show their tanks, reasons stay optional, and `currentProgress` takes the
  last slip in replay order. Chronicle adds the vessel-history ledger by month
  with tappable tank rows. Design decision (owner, 2026-12-26): the rank
  transition left the right-hand capsule beside the hold duration and sits as a
  left-aligned `Rank before → after` line in the slip details — the capsule
  broke the timeline's single reading column and clipped at 200% font. Only the
  destination rank carries state colour (steel, gold from banneret, iron at the
  floor); the Raleway arrow is lifted 0.09em to the x-height centre. Verified
  Tier 2 (see Status); `04-chronicle.png` and its fastlane copy recaptured.
- **Next update build, 2026-12-25 (released as `v0.4.0`; see Status).** Implements the
  grill-round decisions above: 2-step Setup (Step 1 name+mode writes nothing;
  Step 2 date/time/tanks before Begin, immutability footer, Together cliff
  reminder, fully saveable draft, submit-time revalidation, IME Next/Done
  never submits, Step 2 system Back returns to Step 1 preserving the draft);
  the Home day-cycle line from a new pure `DayCycle` in `record/Model.kt`
  carried on `TankState`/`VesselTank` (timed only, soonest named when mixed,
  wide-layout per-tank `next HH:mm` labels, spoken cycle text in
  `accessibleSummary`, static on resume — no ticker, no schema change); and
  the reason field fix (input no longer silently dropped, live `N / 120`
  counter in neutral muted, factual limit line in text colour not rust,
  Record disabled while over). `./gradlew check assembleDebug` green
  (15 new tests: `DayCycleTest` boundary/equivalence/replay cases and
  `VesselGeometryTest` cycle-line cases), detekt, lint and the merged-manifest
  gate. The Chronicle **History graph** followed in the same build:
  `record/RunGraph.kt` derives exact sawtooth vertices from replay output
  (setup, each slip's peak and drop, today) with a 90-cap crossing vertex,
  window carry-in, and one net-drop marker per linked occasion; `ui/`
  `HistoryGraph.kt` renders it as the first Chronicle card (Home shelf
  unchanged) with 30d/90d/1y/All chips by vessel age, mean primary, named
  tone+dash lines for 2–3 tanks and a faint cloud for 4–10, gridline labels
  0/45/90, a TalkBack summary, and no tap interactions in v1; the no-slips
  Chronicle shows the rising line too. 11 `RunGraphTest` cases (linked net
  drop, already-dark in a chain, undone absent, crossing vertex, carry-in,
  window filtering, together, offered windows) bring the total to 198 JVM
  tests, `./gradlew check assembleDebug` green again. Tier 2 device/emulator
  verification (core flow, keyboard pass, 320dp/200% canaries incl. 10-tank
  and landscape History, rotation/process-death) is still owed before any
  release; Back-handler precedence (Step 2 Back vs the shell BackHandler) is
  to be confirmed on device then. **0.4.0 About followed in the same build
  (also not released):** quiet top-right `About` on Home (48dp, muted, separate
  from the habit-name switcher), switcher back to vessel-scoped only (Export
  record removed from the normal switcher per the 2026-12-25 decision), and a
  three-action escape path on read-only/corrupt notices (Export record,
  About, Delete everything). `AboutScreen` reuses the existing export and
  typed-`DELETE` dialogs unchanged; Discord and GitHub rows open externally
  via `ACTION_VIEW` with `ActivityNotFoundException` handling, no
  `resolveActivity`/`queries`/`INTERNET`; privacy copy carries the
  external-link and export carve-outs; GPL + runtime version in the footer.
  The Feedback row is present (address supplied 2026-12-25): it exists only
  as the `mailto:` intent target and is rendered nowhere in the UI, failure
  notices included. Deliberately absent: the Crisis resources section (dropped
  by owner 2026-12-28: never built, no section or link), and the App lock
  row/section (lock is a separate later release behind ADR 0018; the row
  appears with it).
  `./gradlew check assembleDebug` green again (lint's KTX `toUri` applied; no
  direct dependency added). No commit, tag or release was made.
- **Phone-feedback rebuild, 2026-12-25 (later the same day; owner tested on
  the TECNO KJ6 and rejected three grill-round pieces).** Supersedes the
  matching parts of "Grill round decisions" above:
  - **History graph removed.** On device the faint tank cloud was unreadable.
    `RunGraph.kt`/`HistoryGraph.kt` and their tests are deleted. Chronicle
    now opens with text reports instead (mocked first in FigCraft,
    `unhook-home-chronicle-v2`): one **Progress so far** card covering the
    whole run from the start date to today (every tank's days now, average +
    rank, slips · days lost totals, average days held), then compact
    **By month** rows in the ledger's own voice (newest first; the running
    month says "so far"): slips · days lost, average held, tanks affected,
    rank after last slip. Rows, not stacked cards — the ledger follows
    immediately. Pure derivation in `record/Reports.kt`.
  - **Home time sense is per tank, boundary-only.** A first phone pass put
    one vessel-wide line under the subtitle ("New day at 21:00 (News)"); the
    owner corrected this the same day: slips do not happen together, so
    there is no vessel-wide next-day time. Final form at the time: no header
    line at all; each tank carried a small `next HH:mm` under its day number
    showing *its own* boundary. **Corrected later on 2026-12-25 (owner):**
    only the word "next" goes — the fixed boundary time is replaced by the
    tank's *elapsed* clock, `HH:mm` into its current 24-hour span
    (`DayCycle.minutesIntoDay`): `00:00` at the anchor (a slip resets it
    there), climbing `01:00`, `19:00`, `21:30` toward the day completing.
    Untimed tanks run on the calendar day, elapsed since local midnight
    (their day ticks there). Home re-derives at each minute boundary while
    no dialog is open, so the clock — and the day count at the 24:00
    rollover — moves live instead of only on resume. The spoken summary
    matches: "elapsed HH:mm", never a fixed next time.
  - **Setup choices are explicit; tank names are required; the time picker
    is a real Material 3 picker.** Step 2 no longer pre-fills its way to an
    enabled Begin: the start date starts unchosen ("Choose a date"), the
    time starts unchosen ("Not chosen yet" — pick a time or explicitly
    choose no time), and every Split tank must be named ("Required. Name
    each tank."). `canBeginSetup` (pure, JVM-tested) gates Begin on all of
    it. The hand-rolled ± stepper dialog is replaced by Material 3
    `TimePicker`/`TimeInput` (dial or typed, 24-hour) — any minute is
    allowed; the old UI 5-minute quantization is gone (the model always
    accepted any minute). Slip recording keeps its standing optional time.
  - Verified on the TECNO KJ6 (Android 13) with a generated demo log (real
    log backed up and restored byte-for-byte, SHA-256 verified; Daltonizer
    shortcut and screen timeout restored): per-tank `next HH:mm` labels on
    Home, Progress-so-far card + compact month rows in Chronicle, Begin
    disabled until date/time/tank names are chosen, Material time picker.
    `./gradlew check assembleDebug` green (196 JVM tests).
- **Chronicle plain-language pass, 2026-12-25 (owner: developer could not
  parse his own Chronicle).** Copy/hierarchy only: Progress card tank rows
  now read "N days clean", the packed `5 · 35` values become labelled rows
  ("Slipped — 5 times", "Days lost to slips — 35 days", "Rank now"), the
  duplicated average-held figures (card, month rows, footer) are gone from
  the UI, month rows spell units out, and ledger entries read "Held N days
  before this slip" instead of a struck-through "Lost N days". No model or
  schema change; `averageDaysHeld` derivations stay in `record/` unused by
  the Chronicle. Reviewed with the impeccable clarify/critique lens against
  an August-shifted mimic of the real log on the TECNO. Superseded by the
  per-tank rebuild below; the August mimic was replaced on the phone by a
  fictional September-start log (real log remains backed up, unrestored).
- **Chronicle per-tank rebuild, 2026-12-25 (grill round: Claude build +
  Qwen domain, reconciled locally).** Decision: per-tank standing owns the
  top of the Chronicle (per tank: days since its own last slip ("days
  clean" per owner override, defined as no slip since anchor), slip count
  on that tank, last slip date/time; all post-undo replay, grouped by tank
  id), the chronological ledger stays below as history (reasons live
  there). Removed from the UI: By-month rows, vessel totals ("Slipped —
  7 times", "Days lost to slips"), "lost" wording everywhere, "Rank now"
  (Home already shows rank). Linked occasions show ONE combined rank
  change (first.before → last.after) instead of a pill per slip. Overruled:
  Claude's "longest hold" per tank (docs ban the streak hero; added to
  never-say list with clean/dirty-clinical, lost/debt, badge, failed);
  Qwen's numeric means on every ledger row (the before/after-mean promise
  is the Fall screen's, which shows them; Chronicle keeps rank titles);
  Qwen's "exception undefined" (three-equal-tanks gate arithmetic is
  defined in AGENTS/ADR 0005). Minute ticker now also refreshes Chronicle.
  Amended later the same day (owner): tank names are tappable on Home and
  in the Chronicle By-tank card, opening a per-tank history screen (that
  tank's standing, slips by month newest-first, linked slips marked with
  the tanks they linked with, one combined rank change per occasion);
  the Chronicle main screen is summary-only again, its long history list
  removed. Tank screen header also carries "Vessel rank now (all tanks)";
  Home carries a "Tap a tank name…" hint (Chronicle already had one). The
  time dialog is typed-input only — the dial/"Pick time" toggle is gone
  (owner, 2026-12-25); Setup and slip recording share the component.
- **Hero screenshot fix, 2026-12-20.** The store hero `docs/images/03-ninety-days.png`
  (and its fastlane copy) showed a Together vessel named `Stretch`, which reads as a
  good habit rather than one being stepped away from. `design/local/mkdemo_v3.py`
  now has a Social detox split (Facebook, Instagram, TikTok; 95 days each, champion)
  and a Gambling split (Bets, Slots, Cards, Lottery; 58/40/22/12 days, knight
  33 days). Both were recaptured on the API 36 default emulator (1080×1920,
  420 dpi, 1.0 text, cropped to 1080×1731); the Gambling capture is
  `docs/images/08-gambling.png`. README and site alt text updated, the site hero
  pair is now Social detox plus Gambling, and `og.png` was refreshed at 1280×640
  from those two captures (`design/local/mkog.py`, Lora/Raleway, graphite
  palette). Meta asset queries cache-bust at `20261220`. No app code change.
- **Public page refresh, 2026-12-19.** README brought in line with 0.3.0:
  optional time/reason, linked slips, Export record, per-vessel delete, past
  start date, wider screenshot table. `docs/index.html` drops the stale “an
  undo removes it” line for the no-undo confirmation wording, adds time/reason
  and linked slips to the slip and chronicle copy, adds a “Several tanks, one
  occasion.” linked-slips section with `docs/images/07-linked-slips.png` (the
  shipped 0.3.0 “Are you sure?” confirmation for two linked slips on Steps),
  and adds a native `<details>` Questions section before the close (nine
  questions, static HTML, no JS). README mirrors the linked-slips section and
  screenshot. `docs/images/02-slip.png` and its fastlane copy are temporarily
  the “Are you sure?” confirmation from the shipped signed 0.3.0 artifact on
  API 36 (neutral demo log, cropped 1080×1731). The 0.3.0 fall receipt’s `The
  vessel now` box squashes tanks (92dp-wide cells in a 110dp-tall box); fix the
  vessel layout in the next app release before restoring the receipt capture.
  `og.png` refreshed from the current 03-ninety-days and 01-vessel captures
  (1280×640, graphite palette and Lora/Raleway); meta URLs carry a cache-bust
  query and the site stylesheet/slip image are cache-busted the same way.
- **The public page.** 2026-12-10: README rebuilt with three badges, a Download
  line, a screenshot table, a worked Install section (SHA-256 plus optional
  `apksigner`), a Questions section and one privacy line the other surfaces
  inherit ("no ads, no analytics, no accounts"). `docs/index.html` is the
  landing page (legacy Pages from `main:/docs`), `docs/images/og.png` the
  1280×640 preview. Asset paths stay relative because the site lives under
  `/unhook/`. The page is a Hallmark Workbench build on the app's own graphite
  tokens; it says nothing the app cannot back.
- **Per-vessel delete.** The habit and all its tanks/rank/Chronicle are deleted
  as one object from the switcher, with a confirmation that names the habit. The
  last vessel is delete-everything and needs the habit name typed. A read-only
  file cannot lose one vessel (ADR 0012).
- **Existing progress.** Setup takes a past `Started on` date through the native
  date picker; the tanks and rank derive from it. The start is immutable; the
  Chronicle shows it. Prior slips are recorded with their own dates.
- **0.2.1, the record.** Tagged and released 2026-12-12 (v0.2.0's tag was cut
  but its draft release was withdrawn before publication; 0.2.1 is the shipped
  build). Rename of the habit and every tank from one Rename screen
  (`habitRenamed` + `tankRenamed`, no schema bump; ADR 0015); the Chronicle row
  moved from the switcher onto the Home shelf; "Average days held" at the foot of
  the Chronicle (sum of lost days over the slip count, all time); the slip dialog
  drops the tank chooser for one tank and stops stretching at two or three.
  "Record the slip" leads to one question, "Are you sure?", whose body carries the
  tank, the days held, the date and the rank before → after (or "already empty");
  Yes writes, No returns to the picker. The fall and already-dark dialogs are
  receipts with a single "Done". The sixty-second undo and its reopen-on-resume
  are gone. 135 JVM tests.
- **Repairing a mistaken slip.** The app has no undo, so a real record is fixed by
  appending a `slipUndone` line — never by editing or deleting an existing line.
  The payload is `{"slipId":"<the slip's id>"}` on the v2 envelope with the next
  `seq`; `design/local/logtool.py undo VESSEL SLIP_ID` does exactly that, backs up
  first and verifies the write. Replay already honours the line, and the
  repository's `undo()` remains as the programmatic path.
- **The 90-day cell.** The tank is a squared-shoulder cell with a terminal nub;
  the glass fills to 90 and the ladder tops at champion 90. The day count
  continues above 90; Setup's How it works explains the model and the cap. The
  seven etched ticks stay; the
  launcher and crest are unchanged (ADR 0014).
- **0.3.0 working draft (not released).** Schema v3 with optional `time` on
  setup and slip, optional normalized `reason` on new slips (empty/whitespace
  omitted, never `""`), and `chainId` + `chainIndex` on linked slips (ADR 0016,
  ADR 0017). Nominal-minute day counts
  when both ends are timed, calendar fallback otherwise; no midnight backfill;
  replay sort unchanged; UI passes date/current time to the clock-free core.
  Linked flow records 1–10 ordered tanks atomically with one confirmation, one
  summary receipt, grouped Chronicle rows and per-slip average; Together never
  links; no in-app undo. Backdated preview now replays to the chosen date/time
  and equals post-write replay. Read-only/corrupt notices gain Export record and
  typed-`DELETE` Delete everything; full About remains 0.4.0. UI pass: notice
  insets and plain error copy, IME-safe dialog shell (content/actions stay above
  the keyboard), switcher hit target limited to name + chevron, placeholder
  contrast, form divider/heading unification, Before → Now receipt order,
  minimal time/linked/reason copy. Reason is optional; empty box omits the field,
  label “Reason” with empty placeholder and no helper line. Version bumped to
  0.3.0/4 in the working tree; no tag, push or release.

## Known defects and open verification

- **#1 priority for the next update — day count has no sense of the 24-hour
  cycle (owner feedback 2026-12-21; decided 2026-12-25 — see "Grill round decisions").**
  The start day and optional time are logged, but Home only shows whole days.
  If the user is at 0 of 10 days, or any day count, there is no indication of
  when the current day started, how many hours have passed since the anchor/
  last boundary, or when the next day will be added. The user knows the start
  time they entered but cannot see elapsed time or the next-day boundary on
  Home. Owner calls this "one fatal flaw". Log only for now, no code changed.
- **#1 priority for the next update — Setup lets the habit start on the name
  alone (owner feedback 2026-12-21; decided 2026-12-25 — see "Grill round decisions").**
  After typing the habit name, Setup is ready and "Begin" is enabled while the
  default three tanks, start date, optional time and tank count/names sit
  below the fold. The user had to scroll to discover those inputs, and expects
  users to tap Begin or the keyboard's Done action by mistake, then create the
  same habit again. Must apply to both Split and Together (the "cliff" mode).
  The fix should make the rest of the required setup visible/stepwise rather
  than starting on name alone. Log only for now, no code changed.
- **#1 priority for the next update — keyboard hides Setup's remaining fields
  (owner feedback 2026-12-21; decided 2026-12-25 — see "Grill round decisions").** After typing
  the habit name the keyboard covers the fields below and the user had to
  fight it to see the rest of the screen; the IME Done action can submit and
  start the habit instead of moving to the next field. Log only for now, no
  code changed.
- **Chronicle is a flat long list; no long-term view or graph (owner
  feedback 2026-12-24; decided 2026-12-25 — see "Grill round decisions").**
  `ChronicleScreen` is a newest-first `LazyColumn` with every slip in full
  (date/time, tank, days lost, rank before → after, reason when present;
  linked slips grouped under one marker) and one summary line — Average
  days held — only at the foot, after the whole history. There is no
  grouping by day/week/month/year, no overview and no graph, so at
  months/years of slips the record is scroll-only and the pattern in the
  data is invisible. That is fine for exact lookup and short histories;
  it is not friendly for reading a long run. The owner cites
  Track & Graph (<https://github.com/SamAmco/track-and-graph>) — a
  time-windowed line graph over tracked series — as the concept he likes:
  with 2–10 tanks per vessel, a derived graph from the start date to
  today could show each tank's run (climbing, then dropping to 0 at a
  slip), the mean and the rank steps over weeks/months/years. No schema
  change is needed in principle: the series derives from the setup and
  slip anchors on read, as `Replay` already derives the current tanks.
  Log only for now, no code changed.
- **Reason box is capped (owner feedback 2026-12-20; fix needed).** The slip
  Reason field stops accepting input at 120 code points (`MAX_REASON_CODE_POINTS`
  in `Model.kt`; `RecordSlipDialog.kt` silently drops any value over the limit)
  and shows “At most 120 characters.” only after over-long text is rejected.
  The 120-code-point cap is a 0.3.0 decision (ADR 0017, `AGENTS.md`, decoder
  and repository validation), so raising or removing it touches the codec,
  validation, copy and tests; needs a dated decision before changing. Owner
  wants this fixed — log only for now, no code changed yet.
- **Process incident — unnecessary Orion Store launch (2026-12-19).** After
  publishing GitHub release `v0.3.0`, I wrongly read "push it to the store as
  well" as requiring an Orion listing update, and launched
  `com.orion.store` via adb to file an App Update Request. The Orion listing
  already auto-tracks the latest GitHub release (`releaseKeyword: "apk"`,
  `version`/`latestVersion: "Latest"`, `downloadUrl: "#"`) and showed 0.3.0
  without any store action. The owner stopped it; **nothing was submitted,
  filed, edited or changed on the store** (no issue, no automation payload, no
  listing edit). I force-stopped Orion Store and unhook and restored the
  colour-correction shortcut target. This was a high-severity process mistake:
  a live listing could have received a duplicate/incorrect request. Rule added
  to `AGENTS.md` Known traps: do not launch the Orion Store client or file an
  update request for this app without an explicit ask and a check of the
  listing's auto-tracking fields; "push to store" here means the existing
  listing already follows the GitHub release.
- **Six-digit day count at 320dp/200%** (fix verified 2026-12-18 on API 26 and
  API 35 default emulator images, screenshots 54 and 50). The 10-tank 200%
  vessel still compresses the glasses to slivers; that layout redesign is
  deferred.
- **Dialog keyboard coverage** (fixed 2026-12-18). The new `UnhookDialog` shell
  consumes safe-drawing/IME insets and uses compact padding when the available
  height is tight; Gboard on the TECNO at 1.0/2.0 and AOSP keyboard on API 26
  (1.0/2.0) and API 35 (2.0) keep dialog actions above the IME. TalkBack is not
  a gate (owner decision 2026-12-19); the physical gesture-nav/inset pass
  remains its own check.

## Not started / held

- **Emblem redesign — orbit (decided 2026-12-28; not built).** Owner picked the
  orbit concept from a generated variation sheet: 8 distinct rank emblems
  (prisoner→champion) with the same outer ring radius; iron at
  prisoner/peasant, steel-blue through knight, gold only at banneret/champion.
  Within-rank fill is an outer-ring **clockwise arc** starting at 12 o'clock
  (0–100%), not the center glass wedge; the dark glass center stays rank
  insignia. No persistent "fallen" state: a slip replays to the new rank plus
  its fill; the hairline crack stays prisoner-only (a transient fall-receipt
  visual is optional). Peasant needs a clearer step from prisoner and champion
  ornament count is capped for 48dp Canvas legibility. Tanks/vials were liked
  but are a separate decision: vial shape vs the current squared-shoulder
  cell/nub/no-cap DNA. Prompt:
  `design/local/orbit-arc-followup-prompt.md`.
- **Full About / settings (0.4.0) — built 2026-12-25, not released.**
  Home `About` affordance, vessel-scoped switcher, Export record in About
  (and still on the notices), Discord/GitHub rows, privacy, licence, version.
  Still absent: Crisis resources (dropped by owner 2026-12-28) and the App
  lock row (separate release behind ADR 0018). The
  Feedback row is present with the address supplied 2026-12-25 — mailto-only,
  never rendered in the UI — and the Discord invite was verified live and
  never-expires the same day, so those two gates are clear. See the Built
  entry and "Grill round decisions" (2026-12-25).
- **App lock (0.4.0).** Opt-in PIN/biometric gate; mechanism undecided, needs
  its own ADR. No encryption; the log stays plain text. Recents thumbnail /
  `FLAG_SECURE` trade-off and store screenshots must be settled before it ships.
- **Phone-only pass.** Emulator/OEM keyboard checks at 200%, ADR 0010 manual
  phone visual matrix, store screenshot refresh with neutral demo reasons/times/
  chains. Final-artifact smoke, gesture-nav/inset pass and final-tree notice
  checks ran on the API 33 phone 2026-12-19. TalkBack is not a gate (owner
  decision 2026-12-19).
- **Release and store.** Owner sign-off given 2026-12-19 for 0.3.0
  tag/push/release; release record `docs/releases/v0.3.0.md` is in the working
  tree; release signing keys exist at `~/.android/unhook.jks` /
  `unhook-signing.properties` (chmod 600, never commit). Orion submission/update
  still requires an explicit ask. Owner decision 2026-12-18: a downgrade to
  0.2.1 is out of scope; no release-note warning is needed.
- **Languages / i18n.** Copy is still inline; extraction, key-parity test,
  plural audit and the locale order are pending. All new 0.3.0 copy is inline
  too.
- **Import, encryption, overflow reserve.** Imports do not exist; the above-90
  reserve stays parked. F-Droid waits for public history.

## Next

Owner feedback 2026-12-21 (logged in Known defects, no code changed yet): the
**#1 priority for the next update** is the three Setup/day-count flaws — Home
gives no sense of elapsed hours or when the next day is added; Setup lets the
habit start on the name alone before the default tanks, date, time and tank
count are seen; and the keyboard hides those fields while Done can start it.
**Decided 2026-12-25** (grill round; see "Grill round decisions" under
Decisions worth knowing): 2-step Setup, the elapsed+boundary+next Home cycle
line (timed only, static on resume), and reason UX-only at 120 ship next;
the History graph, then 0.4.0 About, then the app lock (own ADR, own release)
follow in that order.

Releases: **0.3.0 is the latest published (2026-12-19)** — schema v3 with time
of day, linked slips, optional reason, backdated-preview fix, minimal escape
path and the UI pass; owner-signed and released. TalkBack is not a gate (owner
decision 2026-12-19). **0.4.0 is the exit and the
lock** — full About (export/feedback/privacy/licence/version) and the opt-in
app lock (crisis resources dropped, owner decision 2026-12-28).

1. **0.3.0 — released 2026-12-19 (tag `v0.3.0`).** Decisions and ADRs are
   recorded (ADR 0016 linked slips; ADR 0017 schema v3/time/optional-reason/
   migration). `./gradlew check assembleDebug` green (172 JVM tests + 7 gate
   tests); non-phone release checks completed 2026-12-19: signed artifact and
   cert, manifest, API 26/33/35/36 emulator smoke, canaries,
   fixtures/install-over, store captures, release record
   [`releases/v0.3.0.md`](releases/v0.3.0.md). Final-artifact phone smoke,
   physical-phone gesture-nav/inset pass and final-tree v4/corrupt notice
   checks completed on the TECNO (API 33) 2026-12-19. TalkBack is not a gate
   (owner decision 2026-12-19). Orion tracks the latest GitHub release and is
   already on 0.3.0; no store
   action was needed. Store submissions/edits still require an explicit ask.
2. **Chronicle placement.** Owner decision 2026-12-17: keep the Chronicle row on
   the bottom shelf for now. Do not move it in 0.3.0; revisit later.
3. **Deferred visual work.** 10-tank 320dp/200% sliver layout and the long How it
   works wall redesign; wording drift "Record a slip" vs "Record the slip".
4. **0.4.0 — About built (working tree, not released); app lock next.**
   About ships from a quiet Home affordance (decided 2026-12-25; switcher
   vessel-scoped, Export record in About and still on read-only/corrupt
   notices; see [`brief-0.4.0.md`](brief-0.4.0.md) for the original brief).
   Crisis resources were dropped by owner decision 2026-12-28 (never built,
   no section or link; the locale gate is gone with it). Feedback `mailto:` is
   built with the owner-supplied address as a mailto-only target (never
   rendered in the UI);
   Discord invite `https://discord.gg/7UaEZS7xWD` verified live/never-expires
   2026-12-25. App lock next: mechanism decided (opt-in KeyguardManager
   confirm-credential, no dependency/permission, `FLAG_SECURE` off) but ADR
   0018 must be written before code; own release after About.
5. **Languages.** No copy is extracted yet; all 0.3.0 copy is inline. Extraction,
   key-parity and plural audit remain; demand order `es` + `pt`, then `tr`/`hi`
   (`id` experiment, `ar` after a real RTL pass); vessel/tank/rank words need a
   per-language glossary pass.
6. **Later.** F-Droid listing waits for public history. Import, encryption and
   the parked above-90 overflow reserve remain out of scope.

## Open decisions

- Final rank names and the tone review.
- The exact fall/floor and 4+ copy.
- The exact carry-over/import copy.
- An overflow reserve above 90: designed, **parked** 2026-12-07, not built.
- **App lock (requested 2026-12-12; scheduled into 0.4.0 on 2026-12-13).** A PIN
  or biometric gate before the record opens; opt-in and off by default. This
  reverses the original brief's "no app lock" exclusion, so it needs its own
  decision and ADR; the mechanism is settled in the grills, not yet. See Next
  item 4.
- **Held for grills 2026-12-21 — switcher load and About placement.** Whether
  About gets its own quiet Home affordance, the switcher stays vessel-scoped
  (names, Rename, New vessel, Delete), and Export record moves out of the
  normal switcher into About (Export stays on read-only/corrupt notices).
  Would reverse the 2026-12-18/ADR 0017 switcher Export entry and the 0.4.0
  brief's "reachable from the switcher"; logged in brief-0.4.0, not decided,
  no code changed.
- **Held — long-term graph/overview (owner 2026-12-24).** Whether a vessel
  gets a derived history graph complementing (not replacing) the Chronicle
  ledger. Borrow the Track & Graph concept only (named repo above): a
  fixed per-vessel time-windowed line view, not its generic graph builder,
  features, statistics or Lua, and no new runtime dependency (Compose
  Canvas suffices). Decisions needed before any build: Y axis capped at
  the 90-day glass/ladder or true days above 90; mean line primary vs
  per-tank lines (2–10 lines are illegible at 10); time window and
  downsampling over years; placement relative to the Chronicle row; and
  the guard that it stays a factual record — no advice, insights,
  badges or streak framing. Linked slips (owner follow-up 2026-12-24) keep
  the ADR 0016 split: individual in the data, one occasion in the
  presentation. Each linked tank line drops to 0 at the shared date, other
  tanks climb through, and the mean is one net vertical drop (before the
  first slip to after the last; the per-slip steps share an x and would
  overdraw). One "Linked slips · N" marker at that date, grouped as
  `chronicleGroups` groups the Chronicle — tapping it would open the same
  per-slip rows (days lost, rank step, shared reason); without the marker
  a linked occasion looks like coincident same-day singles. An already-
  dark tank in the chain shows no drop but still counts, per slip, in the
  average; an undone slip leaves an index gap and no drop. Logged in
  Known defects; no code changed.
- **Discord invite URL (0.4.0).** Owner wants the app's Discord server linked
  from About plus a GitHub star request (motivates the author, helps others
  find the app). Invite URL supplied 2026-12-22:
  <https://discord.gg/7UaEZS7xWD> (README). The in-app About row is still
  unbuilt; no placeholder link.

Closed 2026-12-12: the habit rename (a new kind, current name), the ladder (frozen;
the 45–90 banneret gap stays), and the start entry (optional time, not date-only).
Closed 2026-12-17: 0.3.0 scope (schema v3 time, linked slips, reason, backdated
fix, minimal escape path, UI fixes); 5-minute picker step; free-text reason up
to 120 code points; one date/time/reason per linked occasion with cross-midnight
as two occasions; one summary receipt; per-slip average; no chain undo; no time
in replay order; nominal-minute time arithmetic; Chronicle stays on the bottom
shelf; no release until the owner tests on the phone.
Closed 2026-12-18: reason is optional and never blocks recording (empty/blank
omits `reason`, present normalized 1–120 code points, blank-present/over-long
fail closed); reason field label “Reason” with empty placeholder and no helper
line or “optional” label; dialog shell consumes IME insets so actions stay
above the keyboard; Export record reachable from the normal switcher menu
(full About stays 0.4.0); downgrade to 0.2.1 is out of scope and carries no
warning requirement.
Closed 2026-12-25 (grill round — Claude Build + Qwen Domain, owner-chosen;
see "Grill round decisions" above): Setup is 2-step with no new required
fields; the day-cycle line is elapsed+boundary+next for timed tanks only,
static on resume (no ticker, ADR 0017 stands); the reason cap stays 120 code
points with the silent drop fixed in UX only (decode already fails closed —
verified in `EventCodec.optionalReason`); the Chronicle graph is "History"
with exact sawtooth vertices, 90-cap with crossing vertex, no bucketing,
no tap-isolate/marker tap in v1; About gets a quiet Home affordance, Export
moves to About (staying on notices), notices keep Export + Delete everything
+ About; the app lock is opt-in KeyguardManager confirm-credential on all
APIs (no dependency, no `USE_BIOMETRIC`, no biometric promise, no custom
PIN), `FLAG_SECURE` off, own ADR 0018 and own release after About. Closed
2026-12-28 (owner): crisis resources dropped — no crisis section, link or
locale work. (Feedback
address supplied 2026-12-25 on the condition that it is never rendered in
the UI — it exists only as the `mailto:` intent target, visible in the mail
app, including no display in the failure notice; this overrides the brief's
selectable-address fallback. Discord invite cleared the same day: `7UaEZS7xWD`
verified live via the Discord invite API — never-expires, guild “Hammer1900
Support”, `#unhook` channel; owner re-supplied the code the same day.)
Closed 2026-12-28 (owner): crisis resources dropped — no crisis section, link,
locale or verified-sources work; not built and not planned.

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Achievement badges, daily check-ins, advice, coaching, medical claims.
- Google Play.

## Store channels — Zapstore (live 2026-12-27)

Zapstore: live since 2026-12-27 as `io.github.hammer1900.unhook`, 0.4.1
(versionCode 6), claimed under publisher
`npub1730u8pqhhdmyd6eu5nvmu38ukepqkvag86gcnwepce72fx3dyqaqjpm7d0`; proof
expires 2028-12-26; update mode "Let Zapstore publish them for you"
(indexer-managed). `zapstore.yaml` (GPL-3.0-or-later, fastlane text,
`docs/images/` icon and screenshots) and the `.env` ignore were committed and
pushed to `main` on 2026-12-27 (`d5419a0`); `zsp check` reports `listed: true`,
`authorized: true`, `published_version_code: 6`. Keystore files, `.env` and
passwords stay private (`chmod 600`, gitignored, never commit or print).
Playbook: `../zapstore.md`. Do not re-run the wizard; new GitHub releases reach
Zapstore automatically.

## Store channels — Open Source Play Store (live 2026-12-27)

Open Source Play Store: live since 2026-12-27 at
<https://www.opensourceplaystore.com/app/unhook/>. Manifest
`data/apps/unhook.json` was added to `ForPublicOrg/opensourceplaystore` in PR
#42 (auto-merged 2026-12-27), with no `status: "testing"` field, so the listing
is stable with no "In testing" badge and is not in `/testing/`. New GitHub
releases are picked up by the site's sync; listing edits need a PR (maintainer
review) and an explicit owner ask. Playbook: `../opensourceplaystore.md`.
