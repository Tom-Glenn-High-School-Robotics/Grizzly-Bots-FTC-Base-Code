package org.firstinspires.ftc.teamcode.subsystems

import com.bylazar.telemetry.PanelsTelemetry.telemetry
import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.VoltageSensor
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.motors.Motor
import com.seattlesolvers.solverslib.hardware.motors.MotorEx
import kotlin.math.abs

class LauncherSubsystem(
    hardwareMap: HardwareMap,
    private val panelsTelemetry: TelemetryManager
) : SubsystemBase() {

    private val rawMotor: MotorEx = MotorEx(hardwareMap, "launcherMotor")
    private val voltageSensor: VoltageSensor = hardwareMap.voltageSensor.iterator().next()
    
    // The battery voltage your tuning values were derived at
    private val TUNING_VOLTAGE = 13.06

    var targetSpeedRpm: Double = 0.0
        private set

    private var errorSum = 0.0
    private var lastError = 0.0

    init {
        rawMotor.setRunMode(Motor.RunMode.RawPower)
        rawMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT)
        rawMotor.inverted = true
    }
    
    fun setTargetRpm(rpm: Double) {
        this.targetSpeedRpm = rpm.coerceIn(0.0, 5500.0)
    }
    
    fun stop() {
        this.targetSpeedRpm = 0.0
    }

    fun toggle() {
        if (targetSpeedRpm != 0.0) {
            stop()
        } else {
            setTargetRpm(2400.0)
        }
    }
    
    fun increaseSpeed(amount: Double = 50.0) {
        setTargetRpm(targetSpeedRpm + amount)
    }

    fun decreaseSpeed(amount: Double = 50.0) {
        setTargetRpm(targetSpeedRpm - amount)
    }

    // Allows commands to read the current speed
    fun getCurrentRpm(): Double {
        val currentTicksPerSecond = rawMotor.velocity
        return currentTicksPerSecond * 60.0 / 28.0
    }
    
    fun isAtSpeed(toleranceRpm: Double = 100.0): Boolean {
        return abs(getCurrentRpm() - targetSpeedRpm) < toleranceRpm
    }
    
    // --- Command Factories ---

    fun toggleCommand(): Command {
        return InstantCommand({ toggle() }, this)
    }
    
    fun setRpmCommand(rpm: Double): Command {
        return InstantCommand({ setTargetRpm(rpm) }, this)
    }
    
    fun increaseSpeedCommand(): Command {
        return InstantCommand({ increaseSpeed() }, this)
    }

    fun decreaseSpeedCommand(): Command {
        return InstantCommand({ decreaseSpeed() }, this)
    }
    
    fun stopCommand(): Command {
        return InstantCommand({ stop() }, this)
    }

    override fun periodic() {
        val targetTicksPerSecond = targetSpeedRpm * 28.0 / 60.0
        val currentTicksPerSecond = rawMotor.velocity

        val error = targetTicksPerSecond - currentTicksPerSecond

        // Prevent overshooting: only track total error when within ~200 RPM of target
        if (abs(error) < (200.0 * 28.0 / 60.0)) {
            errorSum += error
        } else {
            errorSum = 0.0
        }

        val derivative = error - lastError
        lastError = error

        // this pulls your final tuned numbers straight from LauncherConstants
        val feedforward = targetTicksPerSecond * LauncherConstants.kF
        val proportional = error * LauncherConstants.kP

        val integral = errorSum * LauncherConstants.kI
        val derivTerm = derivative * LauncherConstants.kD

        // Apply voltage compensation
        val currentVoltage = voltageSensor.voltage
        val voltageMultiplier = TUNING_VOLTAGE / currentVoltage

        // make sure power is clamped between 0 and 1
        val baseMotorPower = feedforward + proportional + integral + derivTerm
        val compensatedPower = baseMotorPower * voltageMultiplier
        var motorPower = compensatedPower.coerceIn(-1.0, 1.0) // Allow negative power to decelerate if needed

        if (targetSpeedRpm == 0.0) {
            rawMotor.set(0.0)
            errorSum = 0.0
        } else {
            // Apply inverted power because the motor's physical direction 
            // is opposite to the encoder's positive direction.
            rawMotor.set(motorPower)
//            rawMotor.setVelocity(targetTicksPerSecond)
        }

        val actualRpm = currentTicksPerSecond * 60.0 / 28.0
        panelsTelemetry.addData("Target RPM", targetSpeedRpm)
        panelsTelemetry.addData("Actual RPM", actualRpm)
        panelsTelemetry.addData("Motor Power", motorPower)
        panelsTelemetry.addData("Battery Voltage", currentVoltage)
        panelsTelemetry.addData("P: ", LauncherConstants.kP)
        panelsTelemetry.addData("I: ", LauncherConstants.kI)
        panelsTelemetry.addData("D: ", LauncherConstants.kD)
        panelsTelemetry.addData("F: ", LauncherConstants.kF)
        panelsTelemetry.update()
    }
}