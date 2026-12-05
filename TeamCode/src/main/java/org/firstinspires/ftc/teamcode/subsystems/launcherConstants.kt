package org.firstinspires.ftc.teamcode.subsystems

import com.bylazar.configurables.annotations.Configurable

@Configurable
object LauncherConstants {
    @JvmField var kF: Double = 0.0
    @JvmField var kP: Double = 0.0
    @JvmField var kI: Double = 0.0
    @JvmField var kD: Double = 0.0
}