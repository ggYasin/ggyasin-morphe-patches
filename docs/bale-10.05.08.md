# Bale 10.05.08 compatibility

## Input provenance

Original APK: `ir.nasim`, version `10.05.08 (180792)`, minimum SDK 24, target SDK 35.
Downloaded on 2026-11-30 from the publisher's link `https://bale.ai/apk/bale.apk`.
SHA-256: `5b55839a6a933e53fcd75ef65117bb4020f1df4e8b23e47c6e7629d14a7f6883`.
Publisher certificate SHA-256 (O=Elenoon):
`01e57ffe9c7250e08d804c3e6bdfce097807bf5a9b30577629c9eb1b0422494c`.
`https://download.ble.ir/apk/latest` serves the same version and certificate, but
its DEX files differ, so the patches are tested only against the bale.ai file.

The app is R8-obfuscated. Server calls are protobuf RPCs whose method paths
(`/bale.<service>.v1.<Service>/<Method>`) and `ai.bale.proto.*` classes keep their
names, and each fingerprint is anchored on one of them where the method has one.
Obfuscated class names are pinned to this build.

## Version-specific edits

| Patch | Method | Edit |
|---|---|---|
| (dependency) | `Lir/nasim/bg7;->O(Landroid/content/Context;)Z` | Returns false. Otherwise a non-publisher signature yields `WrongSignature` in `ng8`. |
| Hide read receipts | `Lir/nasim/mk6;->K0(Lir/nasim/ikh;J)V` (`Messaging/MessageRead`, its only sender) | Posts the success message `dk6` to its own actor and returns, so local read state is updated without a request. |
| Hide typing status | `Lir/nasim/axg;->Z(Ljava/lang/Object;)V` | Returns early for start-typing messages (`zwg`). Stop-typing is only scheduled after a start, so it is never sent either. |
| Appear offline | `Lir/nasim/uwg;->Z(Ljava/lang/Object;)V` | The single read of the online flag `l0` before `Presence/SetOnline` becomes `false`. |
| Hide story views | `Lir/nasim/qmp;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;` | Returns `Unit` before building the only `ReactToStory` request with reaction type `View`. Stories are still marked seen locally. |
| Do not count channel post views | `Lir/nasim/eqf;->d(...)` (`Abacus/GetMessagesViews`) | Removes the `setIncrement(true)` call; counts are still fetched. |
| Keep deleted messages | `Lir/nasim/l9p;->o(Lai/bale/proto/MessagingOuterClass$UpdateMessageDelete;)Lir/nasim/hap;` | Returns null, the value it already returns for an update without a peer. The update loop (`byf`, `qrl`) skips null updates and still advances its sequence state, so no resync is triggered. Own deletions go through `pte`/`fxe.m1` and remove messages locally first. |
| Allow copy, forward and save | `Lir/nasim/xya;->a(Ljava/lang/Object;Lir/nasim/i96;)Ljava/lang/Object;` | The restricted states `v76.e` (copy, forward, save) and `v76.f` (forward) become `v76.g` (none). This collector feeds both the chat screen and `ng8.G`. |
| Remove chat banner ads | `Lir/nasim/zge;->C(ILir/nasim/k96;)Ljava/lang/Object;` (`Advertisement/GetAdProvider`, spot `UNDER_PEER`) | Returns null, as on a failed request. |

## Verification

Statically verified only: all patches apply with Morphe CLI 1.19.1, the output
is signed and 16 KB-aligned, and the patched methods were checked by
disassembly. Not yet observed running.

Device checklist, with a second account to watch from:

1. Login works (SMS code autofill may not, as it depends on the signature).
2. Notifications arrive with the app closed. Firebase may reject a re-signed app.
3. No read tick, typing indicator or online status; story and channel post
   views are not counted.
4. A message the other account deletes for everyone stays, also after a restart.
5. Your own deletions still work.
6. In a protected group or channel, copy, save and forward are offered.
7. No banner under the chat title.

## Known limits

- Using **Mark as read** in the chat list still sends `MarkDialogsAsRead`.
- Unread counts can return after a full resync, because the server never hears
  about reads.
- Deletions from your other devices are ignored too.
- The server can still refuse to forward protected content.
