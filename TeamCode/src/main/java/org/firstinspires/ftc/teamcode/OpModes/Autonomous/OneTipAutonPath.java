// *Shoot, Park*

package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static com.pedropathing.api.Paths.*;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;
import static com.pedropathing.ivy.commands.Commands.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@Autonomous(name = "Auton1", group = "Autonomous")
public class OneTipAutonPath extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // *IMPORTANT* pedro docs says this is incorrect, visualizer values are below
    private final Pose start = poseFactory.of(53, 8.6, 90);
    private final Pose path1 = poseFactory.of(58, 22.5, 90);
    private final Pose point2Start = poseFactory.of(58, 22.5, 90);
    private final Pose point2 = poseFactory.of(7.75, 97.75, 90);
    private final Pose point2Control1 = poseFactory.of(7.75, 22.75, 0);
    Subsystems subsystems; // uses hardware map to form each subsystem

    public void resetSubsystems() { // resets all hardware to a "zero" position (no expansion)
        if (subsystems.resetMaster()) {
            telemetry.addData("Reset?", "Yes");
        } else {
            telemetry.addData("Reset?", "No");
        }
    }

    public void resetOdometry() { // recalibrates odometry pods, pinpoint, and Limelight

    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                subsystems.resetAll(),
                subsystems.spinUp(),
                follow(follower, shoot()),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),
                subsystems.stopSpin(),
                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {

        RobotHardwareMap robot = new RobotHardwareMap(); // contains all motors and servos
        robot.init(hardwareMap);

        subsystems = new Subsystems(robot); // stores hardware into class with commands
        resetSubsystems(); // resets all subsystems to zero before auton
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start); // try and use limelight for proper positioning
        follower.update();

        waitForStart();

        resetOdometry(); // currently empty
        schedule(autoRoutine()); // primary run command

        while (opModeIsActive() && !isStopRequested()) {
            follower.update();
            Scheduler.execute();
            subsystems.updateNumBalls();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
                telemetry.addData("Follower Mode", follower.mode());
            }

            telemetry.update();
        }

        // save current position in OpModeStorage file to be used in TeleOp
        OpModeStorage.autonomousEndPose = follower.pose();

    }



    public Path shoot() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path park() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }
}