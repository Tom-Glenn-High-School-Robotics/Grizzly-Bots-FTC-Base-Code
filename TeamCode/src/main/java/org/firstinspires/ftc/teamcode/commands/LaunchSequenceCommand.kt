package org.firstinspires.ftc.teamcode.commands

import com.seattlesolvers.solverslib.command.CommandBase
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TransferSubsystem

class LaunchSequenceCommand(
    private val launcherSubsystem: LauncherSubsystem,
    private val transferSubsystem: TransferSubsystem,
    private val intakeSubsystem: IntakeSubsystem
) : CommandBase() {

    private var isAtSpeed = false

    init {
        // Require all subsystems so they are exclusively used by this command
        addRequirements(launcherSubsystem, transferSubsystem, intakeSubsystem)
    }

    override fun initialize() {
        isAtSpeed = false

        // Start the launcher immediately
        launcherSubsystem.setTargetRpm(2600.0)
    }

    override fun execute() {
        if (!isAtSpeed) {
            if (launcherSubsystem.isAtSpeed(100.0) && launcherSubsystem.getCurrentRpm() > 2500.0) {
                isAtSpeed = true
            }
        }
        
        // Once at speed, run Transfer and Intake forward
        if (isAtSpeed) {
            transferSubsystem.setTargetRpm(312.0)
            intakeSubsystem.setTargetRpm(156.0)
        }
    }

    override fun isFinished(): Boolean {
        // Will be interrupted when the trigger is released
        return false
    }

    override fun end(interrupted: Boolean) {
        // Shut everything off when the trigger is released
        launcherSubsystem.stop()
        transferSubsystem.stop()
        intakeSubsystem.stop()
    }
}