package app.template.patches.bale

import app.morphe.patcher.Fingerprint

// Class names are R8-obfuscated and only valid for Bale 10.05.08 (180792).
// RPC path strings and protobuf class names are not obfuscated and anchor each match.

/** Read-receipt sender: K0(peer, date). */
internal object MessageReadFingerprint : Fingerprint(
    definingClass = "Lir/nasim/mk6;",
    returnType = "V",
    parameters = listOf("Lir/nasim/ikh;", "J"),
    strings = listOf("/bale.messaging.v2.Messaging/MessageRead"),
)

/** Presence actor message handler. */
internal object SetOnlineFingerprint : Fingerprint(
    definingClass = "Lir/nasim/uwg;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("/bale.presence.v1.Presence/SetOnline"),
)

/** Typing actor message handler. */
internal object TypingFingerprint : Fingerprint(
    definingClass = "Lir/nasim/axg;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("/bale.presence.v1.Presence/Typing"),
)

/** Parser for the server's "messages deleted" update. Already returns null for unusable updates. */
internal object IncomingDeleteFingerprint : Fingerprint(
    definingClass = "Lir/nasim/l9p;",
    returnType = "Lir/nasim/hap;",
    parameters = listOf("Lai/bale/proto/MessagingOuterClass\$UpdateMessageDelete;"),
)

/** Flow collector that turns group/channel protection flags into the chat's restriction state. */
internal object ContentRestrictionFingerprint : Fingerprint(
    definingClass = "Lir/nasim/xya;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lir/nasim/i96;"),
)

/** Coroutine that reports a story view (ReactToStory with the "view" reaction type). */
internal object StoryViewFingerprint : Fingerprint(
    definingClass = "Lir/nasim/qmp;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/** Channel post view counter request. */
internal object MessageViewsFingerprint : Fingerprint(
    definingClass = "Lir/nasim/eqf;",
    returnType = "Ljava/lang/Object;",
    strings = listOf("/bale.abacus.v1.Abacus/GetMessagesViews"),
)

/** Loader of the sponsored banner shown under a chat's title bar. */
internal object UnderPeerAdFingerprint : Fingerprint(
    definingClass = "Lir/nasim/zge;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Lir/nasim/k96;"),
    strings = listOf("/bale.advertisement.v1.Advertisement/GetAdProvider"),
)

/** Bale's own signing certificate check: true means "not signed by the publisher". */
internal object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lir/nasim/bg7;",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("f3r+DpgBgPku7zibAY3thpdMcxw=\n"),
)
