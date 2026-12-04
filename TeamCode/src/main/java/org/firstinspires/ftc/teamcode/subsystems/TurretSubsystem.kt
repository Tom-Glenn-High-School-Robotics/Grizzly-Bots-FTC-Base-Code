package org.firstinspires.ftc.teamcode.subsystems

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.motors.Motor
import com.seattlesolvers.solverslib.hardware.motors.MotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class Alliance { RED, BLUE }

enum class Goal(val x: Double, val y: Double) {
    RED_BOTTOM_BASKET(60.0, 48.0),
    RED_TOP_BASKET(60.0, 96.0),
    BLUE_BOTTOM_BASKET(84.0, 48.0),
    BLUE_TOP_BASKET(84.0, 96.0),
}

class TurretSubsystem(
    hardwareMap: HardwareMap,
    private val follower: Follower,
    private val telemetry: Telemetry,
    var alliance: Alliance = Alliance.RED,
) : SubsystemBase() {

    companion object {
        // Drivetrain: 312 RPM goBILDA motor, 64T pinion driving a 176T turret gear
        const val TICKS_PER_MOTOR_REV = 537.7
        const val PINION_TEETH = 64.0
        const val TURRET_TEETH = 176.0
        const val GEAR_RATIO = TURRET_TEETH / PINION_TEETH
        const val TICKS_PER_DEGREE = TICKS_PER_MOTOR_REV * GEAR_RATIO / 360.0

        // Soft limits, kept inside the physical/cable limit. 0 = straight ahead, + = CCW
        const val MIN_ANGLE_DEG = -175.0
        const val MAX_ANGLE_DEG = 175.0

        // Turret pivot position relative to robot center, in robot frame (inches).
        // +x = forward, +y = left
        const val OFFSET_X = 0.0
        const val OFFSET_Y = 0.0

        // Position control (tune these)
        const val KP = 0.005
        const val TOLERANCE_TICKS = 3.0
        const val MAX_POWER = 1.0

        // Pose is only "top half" above this y (field is 144in)
        const val FIELD_MID_Y = 72.0
    }

    private val motor = MotorEx(hardwareMap, "turretMotor", Motor.GoBILDA.RPM_312)

    /** Set false to let the turret go limp (e.g. while hand-centering it). */
    var enabled = true

    var targetAngleDeg = 0.0
        private set

    init {
        // Turret must be physically centered when this runs: encoder 0 == straight ahead.
        motor.resetEncoder()
        motor.setRunMode(Motor.RunMode.PositionControl)
        motor.setPositionCoefficient(KP)
        motor.setPositionTolerance(TOLERANCE_TICKS)
        motor.setTargetPosition(0)
        // If positive ticks spin the turret clockwise, uncomment:
        // motor.inverted = true
    }

    /** Turret angle in degrees, read from the encoder. 0 = straight ahead, + = CCW. */
    val currentAngleDeg: Double
        get() = motor.currentPosition / TICKS_PER_DEGREE

    fun getTargetGoal(): Goal {
        val isTopHalf = follower.pose().y() >= FIELD_MID_Y
        return when (alliance) {
            Alliance.RED -> if (isTopHalf) Goal.RED_TOP_BASKET else Goal.RED_BOTTOM_BASKET
            Alliance.BLUE -> if (isTopHalf) Goal.BLUE_TOP_BASKET else Goal.BLUE_BOTTOM_BASKET
        }
    }

    /** Robot-relative turret angle (degrees) needed to face [goal], clamped to soft limits. */
    fun desiredAngleDeg(goal: Goal): Double {
        val pose = follower.pose()
        val heading = pose.heading()

        // Turret pivot in field coordinates (robot pose + rotated offset)
        val turretX = pose.x() + OFFSET_X * cos(heading) - OFFSET_Y * sin(heading)
        val turretY = pose.y() + OFFSET_X * sin(heading) + OFFSET_Y * cos(heading)

        // Field-relative bearing to goal, then make it relative to the robot
        val fieldAngle = atan2(goal.y - turretY, goal.x - turretX)
        val relative = fieldAngle - heading

        // Wrap to [-PI, PI]
        val wrapped = atan2(sin(relative), cos(relative))

        return Math.toDegrees(wrapped).coerceIn(MIN_ANGLE_DEG, MAX_ANGLE_DEG)
    }

    override fun periodic() {
        val goal = getTargetGoal()
        val angle = desiredAngleDeg(goal)
        targetAngleDeg = angle

        val targetTicks = (angle * TICKS_PER_DEGREE).toInt()

        if (enabled) {
            motor.setTargetPosition(targetTicks)
            motor.set(MAX_POWER) // must be called every loop or position control won't run
        } else {
            motor.stopMotor()
        }

        val atLimit = angle <= MIN_ANGLE_DEG || angle >= MAX_ANGLE_DEG

        telemetry.addData("Turret Alliance", alliance.name)
        telemetry.addData("Turret Goal", goal.name)
        telemetry.addData("Turret Target (deg)", "%.1f".format(angle))
        telemetry.addData("Turret Current (deg)", "%.1f".format(currentAngleDeg))
        telemetry.addData("Turret Error (deg)", "%.1f".format(angle - currentAngleDeg))
        telemetry.addData("Turret Target Ticks", targetTicks)
        telemetry.addData("Turret Current Ticks", motor.currentPosition)
        telemetry.addData("Turret Clamped", if (atLimit) "YES" else "no")
        telemetry.addData("X: ", follower.pose().x())
        telemetry.addData("Y: ", follower.pose().y())
    }
}