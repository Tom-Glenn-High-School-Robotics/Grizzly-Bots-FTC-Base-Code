package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.motors.Motor
import com.seattlesolvers.solverslib.hardware.motors.MotorEx

class IntakeSubsystem(
    hardwareMap: HardwareMap
) : SubsystemBase() {

    private val intakeMotor: MotorEx = MotorEx(hardwareMap, "intakeMotor")

    var speedRpm: Double = 0.0
        private set

    init {
        intakeMotor.setRunMode(Motor.RunMode.VelocityControl)
        intakeMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT)
        intakeMotor.inverted = true
    }

    /** Sets the target speed for the intake motor in RPM. */
    fun setTargetRpm(rpm: Double) {
        this.speedRpm = rpm
    }

    /** Stops the intake motor. */
    fun stop() {
        this.speedRpm = 0.0
    }

    /** Toggles the intake motor between 156 RPM and 0 RPM. */
    fun toggle() {
        if (speedRpm == 156.0) {
            stop()
        } else {
            setTargetRpm(156.0)
        }
    }

    // --- Command Factories ---

    fun runIntakeCommand(): Command {
        return InstantCommand({ setTargetRpm(156.0) }, this)
    }

    fun stopCommand(): Command {
        return InstantCommand({ stop() }, this)
    }

    fun toggleCommand(): Command {
        return InstantCommand({ toggle() }, this)
    }

    override fun periodic() {
        val targetTicksPerSecond = speedRpm * 537.7 / 60.0
        intakeMotor.setVelocity(targetTicksPerSecond)
    }
}