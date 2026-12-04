package org.firstinspires.ftc.teamcode.teleop

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.seattlesolvers.solverslib.command.CommandOpMode
import com.seattlesolvers.solverslib.command.RunCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import com.seattlesolvers.solverslib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem
import org.firstinspires.ftc.teamcode.subsystems.LaunchStopperSubystem
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TransferSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem

@TeleOp(name = "Main OpMode")
class MainOpMode : CommandOpMode() {

    private lateinit var driveSubsystem: DriveSubsystem
    private lateinit var launcherSubsystem: LauncherSubsystem
    private lateinit var intakeSubsystem: IntakeSubsystem
    private lateinit var transferSubsystem: TransferSubsystem
    private lateinit var launchStopperSubsystem: LaunchStopperSubystem
    private lateinit var turretSubsystem: TurretSubsystem

    private lateinit var driveGamepad: GamepadEx
    private lateinit var launchGamepad: GamepadEx
    private lateinit var follower: Follower

    override fun initialize() {
        follower = Constants.createFollower(hardwareMap)

        driveGamepad = GamepadEx(gamepad1) // User 1
        launchGamepad = GamepadEx(gamepad2) // User 2

        driveSubsystem = DriveSubsystem(follower, telemetry)
        intakeSubsystem = IntakeSubsystem(hardwareMap)
        launcherSubsystem = LauncherSubsystem(hardwareMap, telemetry)
        transferSubsystem = TransferSubsystem(hardwareMap)
        launchStopperSubsystem = LaunchStopperSubystem(hardwareMap, telemetry)
        turretSubsystem = TurretSubsystem(hardwareMap, follower, telemetry)

        register(driveSubsystem, launcherSubsystem, intakeSubsystem, transferSubsystem, launchStopperSubsystem, turretSubsystem)

        // --- Default Commands ---
        // Drive with gamepad 1 joysticks
        driveSubsystem.defaultCommand = RunCommand(
            {
                driveSubsystem.drive(
                    driveGamepad.leftY,
                    -driveGamepad.leftX,
                    -driveGamepad.rightX
                )
            },
            driveSubsystem
        )

        // --- Button Bindings ---
        
        // Gamepad 1 Bindings
        // Intake toggle on Gamepad 1 A
        driveGamepad.getGamepadButton(GamepadKeys.Button.A)
            .toggleWhenPressed(intakeSubsystem.toggleCommand())

        // Transfer toggle on Gamepad 1 B
        driveGamepad.getGamepadButton(GamepadKeys.Button.B)
            .toggleWhenPressed(transferSubsystem.toggleCommand())
            
        // Launcher toggle on Gamepad 1 X
        driveGamepad.getGamepadButton(GamepadKeys.Button.X)
            .whenPressed(launcherSubsystem.toggleCommand())

        driveGamepad.getGamepadButton(GamepadKeys.Button.DPAD_UP)
            .whenPressed(launcherSubsystem.increaseSpeedCommand())

        driveGamepad.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
            .whenPressed(launcherSubsystem.decreaseSpeedCommand())
    }
}