package org.firstinspires.ftc.teamcode.commands

import com.seattlesolvers.solverslib.command.CommandBase
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem

class PreSpinCommand(
    private val launcherSubsystem: LauncherSubsystem
) : CommandBase() {

    init {
        addRequirements(launcherSubsystem)
    }

    override fun initialize() {
        launcherSubsystem.setTargetRpm(2600.0)
    }

    override fun execute() {}

    override fun isFinished(): Boolean {
        return false
    }

    override fun end(interrupted: Boolean) {
        launcherSubsystem.stop()
    }
}
