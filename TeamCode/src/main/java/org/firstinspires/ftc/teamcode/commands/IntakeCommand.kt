package org.firstinspires.ftc.teamcode.commands

import com.seattlesolvers.solverslib.command.CommandBase
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TransferSubsystem

class IntakeCommand(
    private val intakeSubsystem: IntakeSubsystem,
    private val transferSubsystem: TransferSubsystem,
    private val isOuttake: Boolean = false
) : CommandBase() {

    init {
        // Requires both subsystems so it claims exclusive access to them while running
        addRequirements(intakeSubsystem, transferSubsystem)
    }

    override fun initialize() {
        // Runs once when the button is first pressed
        if (isOuttake) {
            intakeSubsystem.setTargetRpm(-156.0)
            transferSubsystem.setTargetRpm(-60.0)
        } else {
            intakeSubsystem.setTargetRpm(156.0)
            transferSubsystem.setTargetRpm(10.0)
        }
    }

    override fun execute() {
        // We don't need to do anything repeatedly here since setting the target RPM 
        // in initialize() is enough. The subsystems' periodic() methods will handle the motor powers.
    }

    override fun isFinished(): Boolean {
        // Returning false means this command will never finish on its own.
        // It will only stop when interrupted (e.g., when the button is released if bound with whileHeld).
        return false
    }

    override fun end(interrupted: Boolean) {
        // Runs once when the button is released (or the command is otherwise interrupted)
        intakeSubsystem.stop()
        transferSubsystem.stop()
    }
}
