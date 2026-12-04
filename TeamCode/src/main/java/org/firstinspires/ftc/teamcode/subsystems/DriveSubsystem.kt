package org.firstinspires.ftc.teamcode.subsystems

import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.seattlesolvers.solverslib.command.SubsystemBase
import org.firstinspires.ftc.robotcore.external.Telemetry

class DriveSubsystem(
    val follower: Follower,
    val telemetry: Telemetry
) : SubsystemBase() {
    init {
        follower.setPose(Pose(0.0, 0.0, Math.PI/2))
    }

    /** Drives the robot with given forward, left, and turn inputs. */
    fun drive(forward: Double, left: Double, turn: Double) {
        follower.manual(forward, left, turn)
    }

    override fun periodic() {
        follower.update()
    }
}