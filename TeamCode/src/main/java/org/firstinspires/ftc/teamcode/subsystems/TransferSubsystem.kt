package org.firstinspires.ftc.teamcode.subsystems

import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.motors.Motor
import com.seattlesolvers.solverslib.hardware.motors.MotorEx

class TransferSubsystem(
    hardwareMap: HardwareMap,
    private val panelsTelemetry: TelemetryManager
) : SubsystemBase() {

    private val transferMotor: MotorEx = MotorEx(hardwareMap, "transferMotor")

    var speedRpm: Double = 0.0
        private set

    init {
        transferMotor.setRunMode(Motor.RunMode.VelocityControl)
        transferMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT)
        transferMotor.inverted = true
    }

    /** Sets the target speed for the transfer motor in RPM. */
    fun setTargetRpm(rpm: Double) {
        this.speedRpm = rpm
    }

    /** Stops the transfer motor. */
    fun stop() {
        this.speedRpm = 0.0
    }

    /** Toggles the transfer motor between 312 RPM and 0 RPM. */
    fun toggle() {
        if (speedRpm == 156.0) {
            stop()
        } else {
            setTargetRpm(156.0)
        }
    }

    // --- Command Factories ---

    fun runTransferCommand(): Command {
        return InstantCommand({ setTargetRpm(312.0) }, this)
    }

    fun stopCommand(): Command {
        return InstantCommand({ stop() }, this)
    }

    fun toggleCommand(): Command {
        return InstantCommand({ toggle() }, this)
    }

    override fun periodic() {
        val targetTicksPerSecond = speedRpm * 537.7 / 60.0
        transferMotor.setVelocity(targetTicksPerSecond)

        panelsTelemetry.addData("Transfer RPM", transferMotor.velocity)
    }
}