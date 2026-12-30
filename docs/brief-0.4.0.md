# unhook 0.4.0 — the exit

Written 2026-12-12 after the second grill round; renumbered to 0.4.0 when the
times moved ahead of it. This is the destructive and external-intent release,
kept apart from `brief-0.2.0.md` on purpose: nothing here shares a tag with the
rename.

## What this release is

1. **About.** One page: export, delete everything, privacy, licence, version.
2. **Export.** The log file, byte for byte, to a file the user picks.
3. **Delete everything.** The existing `deleteAll()`, behind a typed confirmation.
4. **Crisis resources — dropped 2026-12-28 (owner).** Never built; no section
   or link ships, and the locale/source gate is cancelled.
5. **Feedback.** An empty mail draft to the author.
6. **Discord.** A link to the app's Discord server, invite
   `https://discord.gg/7UaEZS7xWD` (verified live, never-expires, 2026-12-25).
7. **GitHub.** A request to star the repository, saying it motivates the
   author and helps others find the app.

### Held for grills (2026-12-21): switcher load and About placement

The 0.4.0 line "About is reachable from the switcher" is now contested. The
switcher (ADR 0006/0009) was names-only navigation and already carries Rename,
New vessel, Export record (ADR 0017 interim escape path) and Delete
(ADR 0012). Proposal to grill before building:

- Keep the switcher vessel-scoped: names, Rename, New vessel, Delete.
- Move Export record out of the normal switcher into About now that About
  exists; keep Export on the read-only/corrupt notices.
- Give About its own quiet Home affordance, separate from the habit name.

This would reverse the 2026-12-18/ADR 0017 position that Export is in the
normal switcher and the brief's "reachable from the switcher" entry. Not
decided, no code changed.

## 1. About and the dead ends

About is reachable from the switcher menu, and from the **read-only notice**, which
today is a dead end: a user whose file was written by a newer build can neither
export nor start over. The read-only page gains exactly one action, "About", and
About offers export and delete-everything there. Recording stays disabled.

The **corrupt notice** also gains "About", with export and delete-everything only.
Export of a broken file is a raw rescue, not a repair; delete-everything is the
repair. Rename, slip and setup stay unavailable in both states.

After delete-everything, the app lands on the empty Setup screen — the same state
as a first run. Confirm this is reachable and does not flash the old record.

## 2. Export

`ACTION_CREATE_DOCUMENT` with a `text/plain` file name, then copy the log's bytes
to the returned `content://` stream. No storage permission on any supported API;
the system picker owns the write. Cancellation is a no-op, not an error.

The copy comes from `EventLogFile.copyTo`, which streams the file as it sits: a v1
file exports as v1, unknown kinds stay verbatim, and a broken file exports broken.
That is the point — it is a rescue, not a validated format.

**Copy** must say, in this order: this is every vessel in one plain file; it is the
record, not a backup; there is no import, so it cannot be restored into the app;
names and dates are readable by anyone who opens it. Never "safe", "backup",
"restore" or "sync".

A destination that fails mid-write surfaces the existing error dialog and leaves
the log untouched; the destination is the user's file, so a partial half is
possible and acceptable.

## 3. Delete everything

`RecordRepository.deleteAll()` writes an empty file without loading, so it works on
a read-only and on a corrupt log. That is the escape hatch; it is also why the
confirmation cannot rely on replay.

Two scopes, two confirmations:

- **The last vessel** (existing, ADR 0012): the habit name is typed, and deleting
  it is the whole record.
- **Delete everything** from About with several vessels: the word `DELETE` is
  typed. The copy names the scope — every vessel, every slip, every name — and
  says it is permanent and cannot be restored from an export.

After either, the empty state, not a blank Home.

## 4. Crisis resources — dropped 2026-12-28 (owner)

Dropped: not planned, not built; no crisis section, link or locale work. The
text below is kept as history only.

A static list: names, numbers, hours, and one line saying the services are
external and unaffiliated. Opened with `ACTION_VIEW` on `https:` or `tel:`; no
`INTERNET` permission is needed, and the browser or dialer does the work.

Every launch is wrapped in `try/catch (ActivityNotFoundException)` with a short
notice if nothing handles it. No `resolveActivity` preflight, so no `<queries>`
entry and no API 30+ package-visibility trap.

May: names, numbers, hours, "external", "unaffiliated", the locale.
May not: "reach out", "you are not alone", "if you feel", "free" or
"confidential" as a third-party claim, any efficacy claim, any endorsement, any
screening.

Ships only when the locale is decided. Conditional rendering is fine; a placeholder
translated badly is not.

## 5. Feedback

One row: "Feedback". It launches `mailto:` to the author with no subject, no body,
no version and no vessel data — an empty draft the user writes from scratch.

If no mail app exists, the row does not crash: it shows a short notice with the
address, selectable so it can be copied. No address on the page until the tap, as
decided; it is still readable by anyone who unpacks the APK, which is accepted.

The privacy block must admit what can leave: the mail app sends what the
user types, and tapping the Discord or GitHub row opens an external app or
site. Nothing leaves automatically; the app has no network code.

## 6. Discord

One row: "Discord" (or the decided label) launching the app's Discord server
invite with `ACTION_VIEW` on `https:`; no `INTERNET` permission. Same
`ActivityNotFoundException` fallback as crisis links (short notice, no crash,
no `resolveActivity` preflight). The invite URL is `https://discord.gg/7UaEZS7xWD`
(verified live, never-expires, 2026-12-25); never ship a placeholder link. Copy says the browser or Discord app opens and the
server is external to the app; no "join us" pressure. Privacy block must also
admit that tapping an external link leaves the app.

## 7. GitHub star request

One row: "Star on GitHub" (or the decided label) opening
`https://github.com/hammer1900/unhook` with `ACTION_VIEW`; no `INTERNET`
permission, same missing-handler fallback. Copy may say plainly that a star
motivates the author and helps others find the app. No count, no badge, no
nag, no rating prompt, no "free" claim. The app never checks whether the repo
is starred. Privacy block accounts for the external link like Discord.

## Tests

- Export: the written bytes equal the log's bytes for a v2 file, a v1 file, a file
  with an unknown kind, and a corrupt file; a cancelled picker writes nothing; a
  failing stream leaves the log untouched.
- Delete: `deleteAll` empties a read-only file and a corrupt file; the app lands on
  Setup; the typed word is required and case-sensitive.
- Intents: a missing mail app and a missing browser are handled without a crash.
  The gate cannot see this, so the device matrix carries it.
- Notices: About is reachable from read-only and corrupt; recording stays disabled.

## Verification

`./gradlew check assembleDebug`. Device work is the bulk of this release: API 26,
30 and 36; no mail app; no browser; the system file picker cancelled and completed;
a read-only file; a corrupt file; delete-everything from both.

## Release

`0.4.0`, versionCode 4, one tag. Notes spell out what is exported, that there is no
import, and that deleting is permanent. A developer-signed APK and an F-Droid build
with the same versionCode cannot update each other; say so where the downloads are
listed.
