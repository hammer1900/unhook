# unhook 0.3.0 — the times and the links

Written 2026-12-17 after the 0.3.0 grills. Schema v3. Held as a draft until the
owner tests on the physical phone; do not tag or publish from this brief.

## What this release is

1. **Optional time of day** on a start and on a slip, with nominal civil-day
   arithmetic when both ends are timed and calendar-day fallback otherwise.
2. **Linked slips**: one ordered occasion across several tanks, one atomic
   write, one summary receipt, grouped Chronicle rows.
3. **Optional slip reason** for newly recorded slips (never required; empty
   box omits the field), shown in the confirmation, receipt and Chronicle when
   present.
4. **Backdated-slip fix**: preview and receipt derive days/ranks at the chosen
   date/time, equal to replay after the write.
5. **Export record**: raw log copy from the normal switcher menu and from
   read-only/corrupt notices, alongside typed-`DELETE` delete-everything on
   those notices.
6. **UI pass**: notice insets and safe error copy; switcher hit target; AA
   placeholders; one-rule forms and unified section headings; Before → Now on
   the fall receipt; minimal factual copy for the new model.

Pinned payload/time/chain/migration decisions live in ADR 0016 and ADR 0017.

## Explicitly out of scope

- Moving Chronicle off the Home shelf (kept at the bottom for now).
- Redesigning the 10-tank 320dp/200% sliver layout or the long How it works
  dialog.
- "Record a slip" vs "Record the slip" wording drift.
- Full About screen, crisis resources, feedback, app lock (0.4.0).
- Any tag, push, GitHub release or store submission until the phone pass.

## Required checks before any future release tag

- `./gradlew check assembleDebug`.
- Seed fixtures: v1, v2, v3, v4 read-only, corrupt, empty, mixed versions,
  unknown kinds, long reason/time/chain/preview cases.
- Emulator smoke API 26, 33, 35, 36; 320dp/200% 10-tank six-digit canary on 26
  and 35; 800dp landscape; one rotation.
- First physical-phone **TalkBack** pass covering the switcher, ordered picker,
  time field, optional reason field, confirmations, receipts, notices and delete.
- Physical-phone gesture-nav/inset pass for API 35/36; emulator keyboard pass
  at 1.0/2.0 plus phone OEM keyboard when available.
- Refresh store screenshots with neutral demo reasons/times/chains only.
- Export is a raw copy, includes reasons, is not a backup and has no import.
  Owner decision 2026-12-18: downgrade to 0.2.1 is out of scope; no warning or
  downgrade check is required.
