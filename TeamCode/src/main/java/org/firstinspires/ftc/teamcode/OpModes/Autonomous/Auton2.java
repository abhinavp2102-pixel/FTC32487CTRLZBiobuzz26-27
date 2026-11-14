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

@Autonomous(name = "BasicAutoPath", group = "Autonomous")
public class Auton2 extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // *IMPORTANT* pedro docs says this is incorrect, visualizer values are below
    private final Pose start = poseFactory.of(54.775, 8.05, 90);
    private final Pose shoot1 = poseFactory.of(58.5, 24, 90);
    private final Pose intake1 = poseFactory.of(8.4, 8.1, 180);
    private final Pose intake1Control1 = poseFactory.of(58.3, 7.6, 0);
    private final Pose parkStart = poseFactory.of(58.5, 24, 90);
    private final Pose park = poseFactory.of(9, 97, 0);
    private final Pose parkControl1 = poseFactory.of(22, 40, 0);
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
                subsystems.shooterOn(1720), // 1720 rpm, not ticks
                follow(follower, shoot1()),
                subsystems.shoot(),
                waitMs(3000),
                subsystems.stopShoot(),
                subsystems.stopShoot(),
                follow(follower, park()),
                subsystems.shooterOff()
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



    public Path shoot1() {
        return line(start, shoot1).constant(shoot1);
    }

    public Path intake1() {
        return Paths.curve(shoot1, intake1Control1, intake1).tangent();
    }

    public Path park() {
        return curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
}