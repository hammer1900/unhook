# unhook — state

Last verified 2026-12-19 (0.3.0 working draft; all non-phone release checks done; phone passes pending; not released). This is the public resumption point; private details
stay out of this repository.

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
unchanged. About/export-crisis/feedback and the opt-in app lock remain 0.4.0.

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
| Tests | 172 JVM tests; 7 buildSrc gate tests |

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
  never reads a clock.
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
  About/crisis/feedback/app lock stay 0.4.0. Owner decision 2026-12-18:
  downgrading after a v3 write is out of scope; no warning or manual downgrade
  check is required.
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

- **Full About / settings (0.4.0).** Crisis resources (only once the locale is
  picked), feedback `mailto:`, privacy, licence, version, full export/delete
  surface. 0.3.0 ships the normal-switcher Export record entry plus
  typed-`DELETE` Delete everything on read-only and corrupt notices.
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

Releases: **0.3.0 is the latest published (2026-12-19)** — schema v3 with time
of day, linked slips, optional reason, backdated-preview fix, minimal escape
path and the UI pass; owner-signed and released. TalkBack is not a gate (owner
decision 2026-12-19). **0.4.0 is the exit and the
lock** — full About (export/crisis/feedback/privacy/licence/version) and the
opt-in app lock.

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
4. **0.4.0 — About and app lock.** Full About screen reachable from the switcher,
   read-only and corrupt notices; crisis resources only once the locale is
   picked; feedback `mailto:`; privacy/licence/version. App lock remains
   mechanism-undecided and needs its own ADR; without encryption it is a
   hand-over gate. See [`brief-0.4.0.md`](brief-0.4.0.md).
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
- The crisis link and locale.
- **App lock (requested 2026-12-12; scheduled into 0.4.0 on 2026-12-13).** A PIN
  or biometric gate before the record opens; opt-in and off by default. This
  reverses the original brief's "no app lock" exclusion, so it needs its own
  decision and ADR; the mechanism is settled in the grills, not yet. See Next
  item 4.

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

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Achievement badges, daily check-ins, advice, coaching, medical claims.
- Google Play.
