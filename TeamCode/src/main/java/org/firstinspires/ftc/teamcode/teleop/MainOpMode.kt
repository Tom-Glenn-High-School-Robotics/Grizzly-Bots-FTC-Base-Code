package org.firstinspires.ftc.teamcode.teleop

import com.bylazar.telemetry.PanelsTelemetry
import com.bylazar.telemetry.TelemetryManager
import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.seattlesolvers.solverslib.command.CommandOpMode
import com.seattlesolvers.solverslib.command.RunCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import com.seattlesolvers.solverslib.gamepad.GamepadKeys
import com.seattlesolvers.solverslib.command.button.Trigger
import org.firstinspires.ftc.teamcode.commands.IntakeCommand
import org.firstinspires.ftc.teamcode.commands.LaunchSequenceCommand
import org.firstinspires.ftc.teamcode.commands.PreSpinCommand
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem
import org.firstinspires.ftc.teamcode.subsystems.IntakeRampSubsystem
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem
import org.firstinspires.ftc.teamcode.subsystems.LauncherSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TransferSubsystem
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem

@TeleOp(name = "Main OpMode")
class MainOpMode : CommandOpMode() {

    private lateinit var driveSubsystem: DriveSubsystem
    private lateinit var launcherSubsystem: LauncherSubsystem
    private lateinit var intakeSubsystem: IntakeSubsystem
    private lateinit var transferSubsystem: TransferSubsystem
    private lateinit var intakeRampSubsystem: IntakeRampSubsystem
    private lateinit var turretSubsystem: TurretSubsystem

    private lateinit var driveGamepad: GamepadEx
    private lateinit var launchGamepad: GamepadEx
    private lateinit var follower: Follower

    private var panelsTelemetry: TelemetryManager = PanelsTelemetry.telemetry

    override fun initialize() {
        follower = Constants.createFollower(hardwareMap)

        driveGamepad = GamepadEx(gamepad1) // User 1
        launchGamepad = GamepadEx(gamepad2) // User 2

        driveSubsystem = DriveSubsystem(follower, telemetry)
        intakeSubsystem = IntakeSubsystem(hardwareMap)
        launcherSubsystem = LauncherSubsystem(hardwareMap, panelsTelemetry)
        transferSubsystem = TransferSubsystem(hardwareMap, panelsTelemetry)
        intakeRampSubsystem = IntakeRampSubsystem(hardwareMap, telemetry)
        turretSubsystem = TurretSubsystem(hardwareMap, follower, telemetry)

        register(driveSubsystem, launcherSubsystem, intakeSubsystem, transferSubsystem, intakeRampSubsystem, turretSubsystem)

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

        // Left Bumper (Hold): Outtake / Unjam (Intake and Transfer run reverse)
        launchGamepad.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
            .whileHeld(IntakeCommand(intakeSubsystem, transferSubsystem, isOuttake = true))
            
        // Right Bumper (Hold): Pre-Spin Launcher to target RPM
        launchGamepad.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
            .whileHeld(PreSpinCommand(launcherSubsystem))

        // Left Trigger (> 0.1): Intake / Collect (Intake and Transfer forward, Launcher off)
        Trigger { launchGamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.1 }
            .whileActiveOnce(IntakeCommand(intakeSubsystem, transferSubsystem, isOuttake = false))

        // Right Trigger (> 0.1): Launch Sequence (Launcher spins up, then feeds)
        Trigger { launchGamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.1 }
            .whileActiveOnce(LaunchSequenceCommand(launcherSubsystem, transferSubsystem, intakeSubsystem))

        // D-Pad Up/Down: Manual launcher speed adjustments
        launchGamepad.getGamepadButton(GamepadKeys.Button.DPAD_UP)
            .whenPressed(launcherSubsystem.increaseSpeedCommand())

        launchGamepad.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
            .whenPressed(launcherSubsystem.decreaseSpeedCommand())

        driveGamepad.getGamepadButton(GamepadKeys.Button.A)
            .whenPressed(intakeRampSubsystem.toggleCommand())
    }
}