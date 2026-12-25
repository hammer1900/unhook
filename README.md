# unhook

**The quiet record of the days you stay away.**

An Android app that keeps one record for each habit you are stepping away from. One vessel per habit, a tank for each of its parts, a rank that is their average.

[![Release](https://img.shields.io/github/v/release/hammer1900/unhook?label=release)](https://github.com/hammer1900/unhook/releases/latest)
[![License](https://img.shields.io/github/license/hammer1900/unhook?label=license)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#install)

[**Install from Orion Store**](https://orionstore.pages.dev)
· [latest APK](https://github.com/hammer1900/unhook/releases/latest)
· Android 8.0+ · 8.7 MB · signed

<p align="center">
  <img src="docs/images/03-ninety-days.png?v=2" width="260" alt="Social detox, a split vessel at champion: Facebook, Instagram and TikTok each at 95 days, the crest ringed in gold.">
</p>

## What it looks like

| A vessel | A slip | The chronicle |
| --- | --- | --- |
| <img src="docs/images/01-vessel.png" width="240" alt="Evening scroll, a split vessel at knight: four tanks at 55, 40, 22 and 10 days"> | <img src="docs/images/02-slip.png?v=2" width="240" alt="The Are you sure? confirmation before a slip on Work: it empties the tank, held 56 days on Dec 19, 2026, knight to soldier, with the reason late night"> | <img src="docs/images/04-chronicle.png" width="240" alt="The Evening scroll chronicle with dates, times and reasons"> |

## The vessel

One vessel holds one thing you are staying away from, and that thing has parts. Social media detox is Instagram, TikTok, X and YouTube. Sobriety is beer, wine, spirits, bars and parties. Split gives the vessel 2 to 10 tanks, one per part.

Each tank keeps its own count above the glass. The rank under the name is the average of those counts, not the best tank. Several vessels share one log; the switcher at the top moves between them and can rename or delete one. Renaming changes the label only — dates, day counts and ranks stay as they were. Deleting the last vessel asks for its habit name.

## The slip

A slip empties one tank. The other tanks keep their days, so one bad evening does not erase the whole record. The rank falls to what the new average says.

A slip can carry an optional time and a short reason; leaving either out records the slip without it. Select several tanks in one flow to record linked slips from one occasion: they share a date, time and reason, are written together, and stay grouped in the chronicle.

The fall screen shows the tank, the days it took and the rank before and after. Nothing is written until you answer Yes to “Are you sure?”. A slip on an already empty tank is written down and moves no rank.

## Linked slips

<p align="center">
  <img src="docs/images/07-linked-slips.png" width="260" alt="The Are you sure? confirmation for two linked slips on Steps: Evening and Walk each held 30 days, squire to prisoner, average 20 to 0 days.">
</p>

Pick two or more tanks in one flow to record linked slips from one occasion. They share one date, optional time and optional reason; one confirmation writes them together as one summary receipt, and each slip keeps its own row in the Chronicle, grouped in the order you picked. Together has one tank, so it never links.

## The record

Each vessel keeps its own chronicle, newest first: the date and optional time, the tank, the days lost, the reason when given, and the rank before and after. Linked slips stay grouped in order. At its foot it shows the average days held — the lost days summed and divided by the number of slips. A slip recorded with a past date is written at that date and the chronicle is recomputed. There is no in-app undo; the confirmation comes before the write. Nothing is stored as a streak; the chronicle is read from the log each time.

Export record in the switcher writes the raw log to a file you pick; it is not a backup and there is no import. Delete a vessel from the switcher; deleting the last vessel needs its habit name typed.

## The start

<p align="center">
  <img src="docs/images/05-setup-top.png" width="330" align="top" alt="Setup, top: split or together, the habit name, and the start date.">
  <img src="docs/images/06-setup-bottom.png" width="330" align="top" alt="Setup, bottom: the tank count, the component names, and the Begin action.">
</p>

Setup runs once per vessel. Name the habit, name the parts, choose split or together, and set the date you began. A past date is allowed, so you can start from the day you actually stopped and record the slips that came before. How it works explains the model from the same screen.

Split is the default. Together is a single tank and a cliff: a slip empties the vessel and the rank is prisoner. Setup says so and asks you to confirm.

## The model

The rank is the highest rung whose threshold is at or below the average of the tank days.

| Rank | Average held days |
| --- | ---: |
| prisoner | 0 |
| peasant | 3 |
| freeman | 7 |
| soldier | 12 |
| squire | 20 |
| knight | 30 |
| banneret | 45 |
| champion | 90 |

All tanks empty is prisoner. The floor clamps; nothing is carried as debt, scar or cooldown. The glass beside a tank is a 90-day scale, and the day count continues above it. The crest is the vessel seen from above: its seven arms mark the rank, and its interior light shows where the average sits inside that rank.

| Mode | Split | Together |
| --- | --- | --- |
| Tanks | 2 to 10 | 1 |
| A slip | empties one tank, the rest keep their days | empties the vessel, the rank is prisoner |
| Chosen | by default | confirmed at setup |

## What it will not do

- No targets, reminders, streaks, badges, advice or programme.
- No built-in preset; you name the habit and its parts.
- No accounts, network permission, analytics, ads or cloud backup.
- No streak number presented as the truth.
- No debt, scar, cooldown or hidden penalty at the floor.
- No plant, illustration pack, branch rig, Rive, Lottie or 3D.

## Questions

**Does it need the internet or any permissions?**
No. The app has no `INTERNET` permission and asks for no runtime permissions. The record is one local file.

**What does it cost?**
Nothing. No ads, no analytics, no accounts. GPL-3.0-or-later.

**What happens to my record if I uninstall or change phones?**
The record is one local file in the app's private storage, with no backup or sync. Export record copies the raw log to a file you pick, but there is no import. Uninstalling or clearing the app removes the record; a new phone starts a new one.

**What happens when I slip?**
A slip empties one tank. In split, the other tanks keep their days and the rank falls to the new average. In together, a slip empties the vessel and the rank is prisoner. A slip can carry an optional time and reason; select several tanks to record linked slips from one occasion.

**Can I start from a past date?**
Yes. Setup takes today or any past date as the start, and past slips can be recorded with their own dates. The chronicle is recomputed at each slip date. The start date and mode stay fixed for that vessel.

**Why are there no ready-made habits?**
There are no built-in habits. You name the habit and its parts.

**Is this treatment? Will it help me quit?**
It is a record and a title, not medical advice. It does not treat, cure or prescribe.

**Where do I report a bug or a wording problem?**
Open an issue at [github.com/hammer1900/unhook/issues](https://github.com/hammer1900/unhook/issues), or join the [unhook Discord](https://discord.gg/7UaEZS7xWD). Issues are public; please keep personal details out.

## Privacy

The record is one local event log in the app's private storage. The app has no `INTERNET` permission and asks for no runtime permissions, so it cannot send the record anywhere. There are no ads, no analytics and no accounts. The log is not encrypted; the device lock and the app sandbox are the boundary. There is no import.

## Install

**Orion Store** is the easiest way: install the store from
<https://orionstore.pages.dev>, find unhook, and it updates itself from this
repository's releases. No account, no Play Store.

Or download the signed APK from the
[latest release](https://github.com/hammer1900/unhook/releases/latest).
Android 8.0 or newer; no Play Store, no account.

The release is signed by `CN=unhook`. Check the download against the SHA-256 published with it:

```sh
sha256sum unhook-v0.3.0-release.apk
# ca1f492cda85ece548b7ab61148b886a95d512da2c17f72d4fa807d315becdfa
```

With the Android SDK build tools you can also check the certificate:

```sh
apksigner verify --print-certs unhook-v0.3.0-release.apk
# Signer #1 certificate DN: CN=unhook, OU=Android, O=hammer1900
```

Signed means the same author key signed this APK as the previous release. It is not a store review and not a safety guarantee. Android will ask you to allow installs from your browser or file manager; that prompt is Android's, not a permission the app asks for.

A local `assembleRelease` without `~/.android/unhook-signing.properties` produces an unsigned APK, so `apksigner verify` will fail as expected.

## Building

JDK 17 (or a newer JDK targeting 17) and Android SDK platform 36.

```sh
./gradlew testDebugUnitTest     # the JVM tests
./gradlew assembleDebug         # APK, with the merged-manifest gate
./gradlew check                 # tests, detekt, lint, the gate
```

The record, rank and storage decisions are in [`docs/adr/`](docs/adr/); the model is in [`docs/brief-v2.md`](docs/brief-v2.md); the current state is in [`docs/state.md`](docs/state.md). The release key is at `~/.android/unhook.jks`; without `~/.android/unhook-signing.properties` the release variant is unsigned, which is what F-Droid wants.

## Also

[ChatSweep](https://github.com/hammer1900/chatsweep) — a WhatsApp media cleaner
for Android that shows where the storage went.

## Status

Version 0.3.0 is on GitHub. The package id is `io.github.hammer1900.unhook`. The licence is GPL-3.0-or-later; see [`LICENSE`](LICENSE).

The app is a record, not medical advice. It does not treat, cure or prescribe.
