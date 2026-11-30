package app.template.patches.bale

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.bale.shared.COMPATIBILITY_BALE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val baleKeepDeletedMessagesPatch = bytecodePatch(
    name = "Keep deleted messages",
    description = "Ignores deletions made by others, so messages already on this phone stay. " +
        "Your own deletions still work. Deletions made from your other devices are ignored too.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        IncomingDeleteFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """,
        )
    }
}

@Suppress("unused")
val baleUnlockProtectedContentPatch = bytecodePatch(
    name = "Allow copy, forward and save in protected chats",
    description = "Removes the app's content protection limits in restricted groups and channels. " +
        "The server can still reject a forward.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        ContentRestrictionFingerprint.method.apply {
            val state = "Lir/nasim/v76;"
            // e = copy/forward/save restricted, f = forward restricted, g = unrestricted.
            val restricted = instructions.withIndex().filter { (_, instruction) ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.SGET_OBJECT && field?.definingClass == state &&
                    field.name in setOf("e", "f")
            }.map { (index, instruction) -> index to (instruction as OneRegisterInstruction).registerA }
            check(restricted.size == 2) { "Expected two restricted states, found ${restricted.size}" }
            restricted.forEach { (index, register) ->
                replaceInstruction(index, "sget-object v$register, $state->g:$state")
            }
        }
    }
}

@Suppress("unused")
val baleRemoveChatAdsPatch = bytecodePatch(
    name = "Remove chat banner ads",
    description = "Does not load the sponsored banner shown at the top of chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        // null is what the loader already returns when the ad request fails.
        UnderPeerAdFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """,
        )
    }
}
