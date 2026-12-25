package org.firstinspires.ftc.teamcode.RobotCoreClasses;

import com.pedropathing.math.Pose;

public class OpModeStorage { // saves info between opmodes (end of auton pose, etc.)

    public static Pose autonomousEndPose = new Pose(0, 0, 0);
    // default pose to avoid null errors
}
