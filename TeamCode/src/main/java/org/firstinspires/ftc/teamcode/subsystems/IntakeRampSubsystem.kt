package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.servos.ServoEx
import org.firstinspires.ftc.robotcore.external.Telemetry

class IntakeRampSubsystem(
    hardwareMap: HardwareMap,
    private val telemetry: Telemetry
) : SubsystemBase() {
    private val servo: ServoEx = ServoEx(hardwareMap, "intakeRamp", 360.0)
    var open: Boolean = false
        private set

    companion object {
        const val ANGLE_DEFAULT = 180.0
        const val ANGLE_90_CW = ANGLE_DEFAULT + 45.0
    }

    init {
        servo.set(ANGLE_DEFAULT)
    }

    fun setOpen(isOpen: Boolean) {
        this.open = isOpen
        if (isOpen) {
            servo.set(ANGLE_90_CW)
        } else {
            servo.set(ANGLE_DEFAULT)
        }
    }

    fun toggle() {
        setOpen(!open)
    }
    
    // --- Command Factories ---

    fun toggleCommand(): Command {
        return InstantCommand({ toggle() }, this)
    }
    
    fun openCommand(): Command {
        return InstantCommand({ setOpen(true) }, this)
    }

    fun closeCommand(): Command {
        return InstantCommand({ setOpen(false) }, this)
    }

    override fun periodic() {
        telemetry.addData("Intake Ramp Open", open)
        telemetry.addData("Intake Ramp Servo Pos", servo.get())
        telemetry.update()
    }
}