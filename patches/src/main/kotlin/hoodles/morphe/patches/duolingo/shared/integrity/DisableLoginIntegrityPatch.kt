/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.duolingo.shared.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableLoginIntegrityPatch = patch {

    execute {
        val loginMethod = BasicLoginFingerprint.method.let {
            if (it.indexOfFirstInstruction(Opcode.SGET_OBJECT) >= 0) it else {
                val factory = BasicLoginFactoryFingerprint.method
                check(it.indexOfFirstInstruction {
                    getReference<MethodReference>()?.toString() == factory.toString()
                } >= 0) { "Email login does not call the identified request factory" }
                factory
            }
        }
        val emptySignalRef = loginMethod.let {
            it.getInstruction<Instruction21c>(
                it.indexOfFirstInstruction(Opcode.SGET_OBJECT)
            ).getReference<FieldReference>()
        }
        val abstractSignalClass = classDefBy(emptySignalRef!!.type).superclass

        LoginStateFingerprint.method.apply {
            val setSignalIndex = indexOfFirstInstruction {
                this.getReference<FieldReference>()?.type == abstractSignalClass
            }
            val signalParamReg = this.getInstruction<Instruction22c>(setSignalIndex).registerA
            this.addInstruction(
                setSignalIndex, "sget-object v$signalParamReg, $emptySignalRef"
            )
        }
    }
}
