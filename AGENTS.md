# unhook — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

Test phone access — the phone is on Wi-Fi (not USB), `adb devices` starts
empty, and the SDK adb must be pinned — read [`../phone-access.md`](../phone-access.md)
before saying there is no device.

## Identity

- A quiet Android record of the habits you are stepping away from: each habit is
  one vessel with a required habit name, 2–10 tanks in split or one in together,
  a rank that is the average of the tanks, and a fall that empties one tank and
  takes the rank with it. Several vessels share one local log.
- Display name: `unhook`; package id: `io.github.hammer1900.unhook`; repository:
  `unhook`. All three are fixed for the release.
- Repo: <https://github.com/hammer1900/unhook> · GPL-3.0-or-later ·
  minSdk 26, compile/target SDK 36.
- Version `0.1.0` (versionCode 1), `0.2.1` (versionCode 3) and `0.3.0`
  (versionCode 4) are tagged; GitHub releases live. The v0.2.0 tag exists but
  its draft release was withdrawn before publication; 0.3.0 is the shipped
  build (released 2026-12-19). The Orion listing tracks the latest GitHub
  release (`releaseKeyword: apk`) and is already on 0.3.0; no store action was
  needed. Store submissions/edits still require an explicit ask.

## Status

The published identity is **unhook** (v2, 2026-12-05; identity 2026-12-07): a
dark-only graphite/daylight record with the full-width shelf, day counts above,
a filled action, the 56dp clock-arm seal and the drawn-down three-tank launcher.
The Haiku shelf layout remains; the green palette, the paper-page refinement and
the ink/lamplight palette were rejected. 0.2.1 added per-vessel delete, the
existing-progress start date, habit/tank rename, the Chronicle row on the Home
shelf and average days held.

**0.3.0 working draft (schema v3, 2026-12-17/18)** implements optional time of
day, linked slips (ADR 0016), an optional slip reason — never required, empty
box omits the field — with the backdated-preview fix (ADR 0017), the minimal
Export record entry in the switcher plus the typed-`DELETE` Delete everything
escape path on read-only/corrupt notices, the IME-safe dialog shell, and the UI
fixes (notice
insets, plain error copy, switcher hit target, placeholder contrast, form
rules/headings, Before → Now receipt order, factual model copy). The
final-artifact phone smoke, physical-phone gesture-nav/inset pass and
final-tree v4/corrupt notice checks (debug injection) ran on the TECNO (API 33)
2026-12-19; owner sign-off was given 2026-12-19 for tag/push/release. The
TalkBack pass is not a gate (owner decision 2026-12-19): no screen-reader pass
is required and the app makes no accessibility claim. Do not push tags
other than one by name; Orion submissions/edits still require an explicit ask. Full About/export UI
beyond the escape path, crisis/feedback and the app lock remain 0.4.0. The
2026-12-15 exhaustive device pass is retired by the 2026-12-17 assurance policy
below; phone-only checks remain dated baseline debt in
[`docs/state.md`](docs/state.md). Detail:
[`docs/state.md`](docs/state.md); model: [`docs/brief-v2.md`](docs/brief-v2.md);
0.3.0: [`docs/brief-0.3.0.md`](docs/brief-0.3.0.md).

## Grill policy

- Per `../AGENTS.md` (user instruction 2026-12-10): no local grill agents.
  Two web-only grillers — Qwen
  (domain/UX/scope) and DeepSeek (build/Android-mechanics). Prompts are
  dropped in chat, self-contained (they have no repo access: same context
  block, per-agent job card); the user couriers prompts and pastes answers
  back. Run only when the user explicitly asks.
- The local skill's moves live in the prompt template, not in agents: ask the
  whole frontier in one round, recommendations in ❓/➡️ form worded so "yes"
  accepts, facts verified locally against the repo (never taken from the web
  on faith), decisions left to the user. The rounds loop runs here: prompt →
  pasted answers → local reconcile (keep what's solid, push back with
  evidence) → decisions recorded in `docs/state.md` (+ glossary/ADRs as
  touched) → next round. All local work and all building stays here.

## Local workspace

- The checkout is this repository (`unhook`). Run sessions and builds here; do
  not bury the project in a nested folder or a `/tmp` path.
- Working artifacts stay at the repo root: design mocks in `design/mocks/`;
  device tooling, log backups and phone screenshots in `design/local/`. Both
  folders are gitignored; a `/tmp/...` path is not the project.

## Build and verify

- Base: `cortinico/kotlin-android-template` (MIT), pinned at fork time and
  trimmed to one `app` module. Retain the MIT notice. Decision: ADR 0004.
- One runtime dependency: `kotlinx-serialization-json`. Do not add another
  without asking.
- JDK 17 (or a newer JDK targeting 17); Kotlin/JVM target 17. Android SDK
  platform 36: `./gradlew testDebugUnitTest assembleDebug`.
- Full local gate: `./gradlew check assembleDebug`.
- Visual proof is the device: the phone for hardware/OEM/assistive evidence,
  and default emulator images for layout canaries and behavioural smoke. There
  is no screenshot framework and no stored screenshots; the five Home states
  are a manual phone matrix. `ui/Previews.kt` holds the IDE preview matrix.
- **Phone pass hygiene — TECNO KJ6 colour-correction shortcut (owner,
  2026-12-18).** Reach the phone per [`../phone-access.md`](../phone-access.md)
  (Wi-Fi, pin SDK adb, `adb connect`; `adb devices` starts empty). First thing
  on every phone touch: record the current
  accessibility shortcut state, then turn off TECNO's colour-correction
  floating shortcut (the pencil icon, an Accessibility floating button targeting
  `com.android.server.accessibility/Daltonizer`). It sits over top-right app
  controls (e.g. Setup Cancel) and can turn the whole screen grayscale, so never
  test or screenshot with it on. Save the original values, then:
  `settings get secure accessibility_button_targets` (expect
  `com.android.server.accessibility/Daltonizer`) and
  `settings get secure accessibility_button_mode` (expect `1`); clear the target
  with `settings delete secure accessibility_button_targets`. Confirm
  `accessibility_display_daltonizer_enabled=0` and that the SystemUI
  `NAVIGATION_BAR_PANEL` overlay window is gone. When the phone work is done,
  restore the shortcut exactly as it was:
  `settings put secure accessibility_button_targets com.android.server.accessibility/Daltonizer`
  (and the saved mode, normally `1`). Leave the phone as found.
- **Agent stay-awake over adb — no Coffee/tile app needed (verified
  2026-12-22, TECNO KJ6 Android 13).** For long agent-driven phone sessions
  (builds/installs, UI flows, screenshot passes): leave the phone **unlocked**,
  face up and untouched, record the current timeout
  (`settings get system screen_off_timeout`, normally `30000`), then raise it:
  `settings put system screen_off_timeout 3600000` (1 h in ms). Verified live:
  unlocked + untouched stayed `mWakefulness=Awake` at every 15 s sample for
  3 minutes. **Locked is different:** secure-locked and woken by shell, HiOS
  ignores the timeout and forces sleep in ~5 s (`Dozing` ~6 s, `Asleep` ~8 s,
  proximity/face-down ruled out), and `svc power stayon` does nothing while
  unplugged (`mIsPowered=false`) — adb cannot dismiss a secure lockscreen, so
  if the phone locks mid-session the owner must unlock it. While plugged in,
  `svc power stayon usb` is the tethered alternative. At session end, restore
  the recorded timeout (and `svc power stayon false` if it was changed); if a
  previous session died leaving `3600000` behind, restore `30000` instead and
  say so. Never leave the raised timeout behind.
- Green means the JVM tests in [`docs/testing.md`](docs/testing.md) and the
  merged-manifest gate pass. The rank model and vessel geometry are
  JVM-testable; nothing needs a device for them.
- The merged-manifest gate runs on `check` and `assemble`.

## Assurance policy — owner decision 2026-12-17

This permanently supersedes the 2026-12-15 device-coverage gate. The exhaustive
API × width × font grid is retired; do not reopen it. "Confidence" means only:
these checks passed on this configuration on this artifact — never a claim
about untested devices, versions, locales or assistive tech.

- Every change: `./gradlew check assembleDebug` green (JVM tests + merged
  manifest gate). A rendering defect closes only with dated screenshots on the
  configuration that reproduced it; a JVM test alone never closes one.
- Before every GitHub release, tag or Orion submission/update, run the release
  smoke on the signed release artifact with default x86_64 emulator images
  (`-gpu software`; never AOSP ATD, which renders blank): API 26 (floor), 33
  (baseline), 35 (Android 15 edge-to-edge), 36 (target). Record each image build
  fingerprint. Flow: clean install → launch → Setup split (2 tanks) and together
  (1 tank) → slip → Are you sure? → fall receipt → Home rank/average line →
  Chronicle entry → Rename → Home; corrupt and v4 read-only notices; system
  bars/insets. One force-stop/relaunch keeps the log. Install over the exact
  published previous GitHub artifact with seeded v1, v2 and v3 logs (migrates /
  intact); verify the signing cert matches the published key; check the release
  manifest still has `allowBackup=false`, no `INTERNET`, and only the expected
  permissions. Use the same signed artifact/key for GitHub and Orion, or
  document in both listings that switching sources requires an uninstall and
  loses the record.
- Layout canary, part of the release record, on API 26 and API 35: 320dp
  portrait, 200% font, 10-tank split, six-digit day count (support ceiling
  999999 days); 800dp landscape at 1.0; one rotation mid-flow on API 35.
- Phone-only evidence, never closed by an emulator: Lora/hardware legibility,
  OEM cutouts/gesture-nav conflicts, Gboard/IME resize and pan, touch feel, and
  the ADR 0010 manual visual matrix. Until a real phone pass exists,
  `docs/state.md` lists these as dated baseline debt; no listing claims "works
  on other devices", "tested on Android 8–16" or "accessible". Permitted:
  "Requires Android 8.0 or newer", plus actual emulator/phone evidence once a
  release record exists.
- Change-forced checks (block release until done): fonts/text/Canvas/day labels/
  rank/seal → 26+35 320dp/200% canary; insets/system bars/edge-to-edge/navigation
  mode → 35+36 inset pass and a physical phone gesture-nav pass (no exception:
  block without a phone); text input/keyboard → emulator keyboard pass at 1.0
  and 2.0, plus phone OEM keyboard when available; storage/schema/codec → seeded
  v1/v2/v3/v4/corrupt/empty fixtures, update-with-data, read-only and corrupt
  notices (debug-build injection is acceptable; record the release-build
  limitation); visual UI change → refresh store screenshots if visible.
- TalkBack / screen-reader passes are not a gate (owner decision 2026-12-19):
  no screen-reader pass is required and no accessibility claim is made.
  Accessible labels and content descriptions remain normal code hygiene, not a
  release gate.
- Exceptions are per release, dated, scoped to one previously-passed check, and
  name the residual user-visible risk and forcing trigger; never-verified checks
  are baseline debt, not exceptions. No auto-renewal past two releases without
  dated owner re-acceptance.
- One dated record per tag/store update lives in `docs/releases/vX.Y.Z.md`:
  commit, signed artifact SHA-256 and size, previous published version,
  versionCode/versionName, emulator fingerprints, checks and results,
  screenshots, failures, exceptions and owner sign-off. Tag only after the
  record exists. One record covers GitHub and Orion.
- A newly found defect is reproduced on its configuration, given a targeted
  regression test plus the nearest API/width check, fixed, and the policy is not
  widened without owner authorization. Only a dated owner decision in
  `docs/state.md` changes this policy; sessions execute it and do not re-derive
  it.

## Signing

- Keystore: `~/.android/unhook.jks`; secrets:
  `~/.android/unhook-signing.properties` (chmod 600, keys `storeFile`,
  `storePassword`, `keyAlias`, `keyPassword`). Created 2026-12-07; back it up.
- The build reads the properties file only if it exists; without it the release
  variant is unsigned. That is what F-Droid wants.
- Never generate, replace or export a release key without asking.

## Release

1. Bump `versionCode` and `versionName` together in `app/build.gradle.kts`.
2. Tag one tag by name; never `git push --tags`:

   ```sh
   git tag -a vX.Y.Z -m "unhook X.Y.Z"
   git push origin vX.Y.Z
   ```

3. Build the signed release, verify it, then create the release with the APK
   attached. Never attach `app-release-unsigned.apk` or a debug APK:

   ```sh
   ./gradlew assembleRelease
   apksigner verify app/build/outputs/apk/release/app-release.apk
   cp app/build/outputs/apk/release/app-release.apk \
     app/build/outputs/apk/release/unhook-vX.Y.Z-release.apk
   gh release create vX.Y.Z app/build/outputs/apk/release/unhook-vX.Y.Z-release.apk \
     --repo hammer1900/unhook --title "unhook X.Y.Z" --notes-file <notes>
   ```

This is a greenfield app, so tags carry no app prefix. A pushed tag or release
is immutable.

## Store channels

- **GitHub releases:** live, 0.3.0 (0.2.1 and 0.1.0 kept).
- **Orion:** submitted 2026-12-08 from the Orion Store app as #4266; approved
  and closed the same day (label `approved`) and live in the catalogue. The
  earlier hand-filed #4226 is closed as superseded.
  The listing auto-tracks the latest GitHub release (`releaseKeyword: "apk"`,
  `version`/`latestVersion: "Latest"`, `downloadUrl: "#"`), so it is already on
  0.3.0 with no client action. **Do not launch the Orion Store client or file
  an update request for this app unless the owner explicitly asks after
  checking those fields** (see Known traps).
  The JSON, the 512 icon and six screenshots live in
  `docs/orion-submission.json`, `docs/images/` and `fastlane/`; the status bar
  is cropped and `releaseKeyword` is `"apk"`. The physical phone edge-to-edge
  pass on Android 15/16 remains phone-only baseline debt in `docs/state.md`;
  emulator 35/36 insets are part of the release smoke.
- **F-Droid:** the fastlane title, descriptions, icon, changelog and phone
  screenshots are prepared. Application after the repository has a public
  history; do not promise a date.
- **Google Play:** not planned.

## Code map

- `record/` — `Event`/`EventData` (v3), the `Rank` ladder table, `EventCodec`,
  `EventLogFile`, `Replay` (including `previewSlips`), `ChronicleGroups`,
  `RecordRepository`, `AverageDaysHeld`.
- `vessel/` — pure `VesselGeometry`, display names and the accessible summary.
- `ui/` — theme and bundled type, seal crest, 90-day cell glass, Home, Setup,
  Rename, Record/Fall, Chronicle, notices and escape dialogs, TimePicker,
  previews, the app shell.
- `buildSrc/` — the merged-manifest checker and gate task.
- `docs/adr/0006-multiple-vessels-v2.md`, `0007-native-chrome-crest.md`,
  `0009-haiku-shelf.md`, `0010-phone-visual-proof.md`,
  `0011-graphite-daylight.md`, `0012-per-vessel-delete-and-start-date.md`,
  `0013-seal-within-rank.md`, `0014-tank-cell-90.md`,
  `0015-habit-rename.md`, `0016-linked-slips.md` and
  `0017-schema-v3-time-reason.md` — the current model, visual and verification
  decisions.

## Known traps

- **Never launch the Orion Store client or file an update request for unhook
  on a "push to the store" instruction alone (owner incident 2026-12-19).**
  The live listing already tracks the latest GitHub release
  (`releaseKeyword: "apk"`, `version`/`latestVersion: "Latest"`,
  `downloadUrl: "#"`); 0.3.0 appeared there automatically. Launching
  `com.orion.store` via adb to request an update was unnecessary and could
  have opened a duplicate/incorrect live-listing request; it was stopped with
  nothing submitted/edited. Check those fields and ask explicitly first.

- Store the chosen `LocalDate`, never derive the date from an instant. Travel and
  timezone changes must not re-date history. No `systemDefault()` in the core.
- The write protocol is a temp file in the same directory, `FileChannel.force(true)`,
  then `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. Do not copy chatsweep's
  `DecisionStore` copy fallback; it truncates the target.
- An unknown schema version is read-only for the **whole file**: never replay the
  part you understand and show a partial vessel.
- Rank = the highest rung whose threshold is at or below `floor(mean(tanks))`. It
  is derived from the log, never stored as a streak.
- One empty tank at a gate costs one rank **only in split mode, with three equal
  tanks, from peasant through knight**. Two tanks, four or more, or uneven tanks
  fall by whatever the average says; the fall shows the actual before/after mean.
  Two equal tanks at knight (30/0) is 15, soldier: two ranks.
- Two empty tanks at knight average 10, which is freeman: three ranks, not two.
  This is a three-tank example and is accepted; do not "fix" it without asking.
- All tanks empty is prisoner. The floor clamps; no debt, scar, cooldown or
  hidden counter.
- **Split is the default. Together is a cliff** and needs an explicit
  confirmation at setup. State both plainly.
- A slip on an already-empty tank is logged, moves no rank and opens no fall
  screen.
- The habit name is stored once in setup and changed by an append-only
  `habitRenamed`; the rank is derived; the chronicle is derived at each slip
  date. A late slip recomputes it; a slip is confirmed with Yes/No before it is
  written, and there is no in-app undo. Do not store a rank or a streak.
- Day count: the anchor day is 0; the next day is 1. A slip on the anchor day
  held 0.
- Champion fill is 1. Promotion resets the new rung to 0; each rung starts dark.
- Setup is exactly once **per vessel**; a second setup for the same vessel fails,
  a new `vesselId` appends. Split has 2–10 tanks with ids `0..n-1`; together has
  one. Mode, count, ids, start date and start time are immutable; habit and tank
  names are renameable (ADR 0015). The setup write must save `events + setup`,
  never a lone setup. No rank, title, streak, fill or glow field is ever encoded.
- Optional time of day is payload only: `{hour, minute}` on setup and slip; both
  fields present or omitted. Nominal civil minutes when both anchors and the
  as-of end have a time (`max(0, floor((dateDiff×1440 + minuteDiff)/1440))`);
  otherwise whole calendar days. No zone/DST; no midnight backfill; 23:50→00:10
  is 0 days. The UI passes date + current time; the core never reads a clock.
  Replay sort stays `(localDate, seq, id)`; time never reorders events.
- A slip reason is optional and never locked behind a requirement: empty or
  whitespace-only input records as no reason and omits the `reason` field from
  new v3 events (never `""`). A present reason is normalized (trimmed,
  whitespace/newlines collapsed) to 1–120 code points; historical/migrated
  slips may omit it, and a blank-present or over-120 present reason fails
  closed (corrupt/fail-closed). The form label is “Reason” with an empty
  placeholder, no helper line and no “optional” wording. Shown in the
  confirmation, receipt and Chronicle only when present.
- Linked slips (ADR 0016): shared `chainId` + `chainIndex` on each slip, no
  chain event/chainSize; one date/time/reason per occasion (cross-midnight is
  two occasions); one atomic multi-line write (existing appendMany pattern);
  one confirmation; one summary receipt; per-slip Chronicle rows grouped in
  index order; average stays per slip; no chain-level undo. Single tank omits
  chain fields; Together never links. UI copy says "linked slips", not "relapse".
- Backdated preview must come from `Replay.previewSlips` (replay to chosen date/
  time plus proposed events), never a second days/rank formula; preview equals
  post-write replay.
- No built-in habit preset. The user types the habit and component names; the
  private case is never shipped in the public source. Fixtures and screenshots
  use neutral names.
- Export is a raw copy of the log, not a backup: there is no import. In 0.3.0
  **Export record** is reachable from the switcher menu in the normal app, and
  from the read-only/corrupt notices alongside Delete everything (system
  document picker, raw bytes, cancel no-op, failing stream leaves the log
  untouched). Delete everything requires typed `DELETE` (no-load empty write).
  Copy states it includes reasons, is not a backup and cannot be imported. Full
  About/crisis/feedback remains 0.4.0.
- A future-schema log is read-only in the **whole file**: recording disabled;
  no vessel is shown in part. Export raw bytes and delete-everything must work
  without loading. A future file cannot lose one vessel. A corrupt file is
  strictly no-write on open; notices stay generic and never show raw parser
  text, JSON fragments, habits or reasons.
- A downgrade to shipped 0.2.1 after the first v3 slip leaves 0.2.1 on its
  buttonless read-only screen; no 0.3.0 change can fix that build. Owner
  decision 2026-12-18: downgrading is out of scope and not a warning we carry;
  do not add a manual downgrade check or release-note warning.
- The vessel is Compose geometry, not an asset. A tank is a **cell**: squared
  shoulders, a terminal nub outside the glass, no cap, no internal bars; the
  seven absolute ticks stay. The in-app crest is the seal with seven **radial
  clock arms**; keep the geometry, only recolour the plate, ring and arms. The
  launcher is the separate three-tank mark and does not get nubs. No icon
  dependency (`material-icons-core` is not on the classpath), no plant, branch
  rig, Rive or Lottie.
- The tank glass is an absolute 90-day scale, not the fullest tank. There is no
  average line or tag; the mean appears once in the rank line. The day count
  continues above 90; the glass caps. Only the seal's interior is within-rank
  (`Ladder.fill`, fractional): a promotion restarts it near the bottom and a fall
  can raise it. Its seven clock arms use `Ladder.topDays` (90) and light to the
  current rank. Gold only at banneret and above; rust only for an irreversible
  destructive action (the together and delete confirmations).
- The app is **dark-only**. Use `DarkPalette`; never read the system light theme
  or add a light palette. The palette is graphite/daylight: neutral paper is
  gone, the fill is colourless daylight, and chroma appears only for rank/rust.
  The three-tank launcher is `ic_launcher_foreground`; the crest is not the icon.
- Lora/Raleway are bundled (res/font + assets/licenses, SIL OFL 1.1). Do not add
  a runtime font download or a Google Fonts request. No tracked-capital labels
  below 12sp except the 320dp/200% component caption (7sp base = 14sp physical).
- Home is a near-black page with one full-width graphite shelf, day counts above
  the glass, a Chronicle row and a filled 48dp action on the shelf; no gradient
  masthead, wordmark, average line, fill meter or full-width mint CTA.
- `allowBackup` defaults to true. Set it false and ship both
  `backup_rules.xml` and `data_extraction_rules.xml`; one flag is not enough on
  Android 12+.
- "No network" is a claim about the merged manifest, not the source manifest.
  Add a build check that fails on `INTERNET`.
- Do not copy chatsweep's Gradle `9.0-milestone-1`. Pin stable Gradle/AGP/Kotlin.
- Copy code only from MIT, Apache-2.0, BSD or GPL-3.0-or-later, and keep the
  notice. GPL-3.0-only code and NC assets are reading material.
- There is no screenshot framework. The phone is the visual proof; the five Home
  states plus the 90-day champion, the 60-day banneret and both delete dialogs
  are a manual matrix.
- **Any screenshot is cropped to the app window before it is kept.** The status
  bar leaks the carrier, SIM, Wi-Fi, battery and clock; the nav pill is harmless
  but the top strip never stays. On the 1080-wide phone:
  `adb exec-out screencap -p > raw.png && convert raw.png -gravity North -chop 0x140 shot.png`.
  Check it by eye; a remaining strip means crop more. Store screenshots already
  follow this.
- **Never screenshot the real record.** The phone holds real data: replace the
  log with a generated one, capture that, then restore the real file byte for
  byte and compare the checksum. Captures in `design/local/` are generated data
  only.
  Keep one device screenshot pass. The 2026-12-12 TECNO (API 33) pass claimed the
  320dp/10-tank six-digit day count fixed; that claim was withdrawn 2026-12-17
  when the clip reproduced on the API 26 default emulator at 320dp/200% (the
  fit assumed 0.55em per Lora digit; Lora Medium is up to 0.626em). It closes
  only with dated screenshots on API 26 and API 35 per the assurance policy.
  That old pass does not cover Android 15/16 edge-to-edge enforcement.
- The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. It is not a runtime permission and
  not a network path. The gate forbids `INTERNET`; it does not claim zero
  permissions.
- The launcher icons live in `mipmap-anydpi` because minSdk is 26; a `-v26`
  folder is flagged as obsolete.
- The signing properties are read only if the file exists; a malformed file
  fails the build rather than producing an unsigned release by accident.
- The 4+ tank line is arithmetic (“each one is a smaller part of the rank”), not
  advice; 10 is the hard maximum. Setup appends vessels.
- Per-vessel delete is a whole-file filter through `readForWrite` and the atomic
  save: require the setup, drop the vessel's events, keep survivor unknown lines
  byte-for-byte. A read-only or corrupt file refuses before bytes move. The last
  vessel is delete-everything: empty the file after a typed habit-name
  confirmation. Do not tombstone; do not leave orphan lines.
- `seq` after a delete is `max(survivor seq)+1`; it is not globally monotonic and
  replay does not need it to be.
- Setup's `Started on` date defaults to today, allows any past date and rejects
  the future. An optional `Time (optional)` row uses a 5-minute picker; today
  with a time later than the UI's current time is refused. Start date and time
  are immutable; existing vessels keep day-only anchors. The glass caps at 90
  and the rank line carries the real mean. A backdated start above 90 can lose
  a tank without losing the rank, and the fall says so.
- Setup's **How it works** dialog explains the vessel, the tanks, the slip, time,
  linked slips, the reason, the ladder, the 90-day glass and the local record.
  Keep it factual, with a plain example (a habit with parts), no advice, no
  streak language and no private case. Its static copy is not a reason to skip
  updating the factual sentences when the model changes.
- v1/v2 migrate in memory: known v1/v2 events become v3 on the next save with
  new optional fields absent; unknown kinds stay byte-for-byte at their version;
  mixed files are accepted; a v4 line is read-only for the whole file. Optional
  reason on new slips: empty/blank omits the field; a present range/blank rule
  applies to new writes and to decoding, while migrated slips may omit it.
- The public repository is generic. Do not put the private motivating case in
  docs, fixtures, tests or commit messages. Keep it out of the repository.
- The display name, package id and repository are `unhook`.

## Do not

- No network permission, analytics, ads, notifications, accounts, or new
  permissions without asking. No light theme: the app is dark-only by decision.
- No runtime dependency beyond `kotlinx-serialization-json` without asking.
- No plant, illustration pack, branch rig, Rive, Lottie or 3D pipeline.
- No debt, scar, cooldown or hidden rank penalty at the floor.
- No daily check-in, nudge, achievement badge, streak hero, or advice. Silence is
  neutral. The rank crest is a state indicator, not a collectible.
- No medical or efficacy claims. The app reflects a record and a title; it does
  not treat, cure, or prescribe.
- No real personal data in screenshots, fixtures, or tests.
- No private-case naming in the public repository.
- Do not generate or export a release key without asking.
