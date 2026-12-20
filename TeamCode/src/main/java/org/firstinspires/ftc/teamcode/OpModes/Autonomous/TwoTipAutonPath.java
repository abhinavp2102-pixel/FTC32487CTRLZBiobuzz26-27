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
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.commands.Commands.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@Autonomous(name = "TwoTipAutoPath", group = "Autonomous")
public class TwoTipAutonPath extends LinearOpMode {

    private Follower follower;
    private Subsystems subsystems; // uses hardware map to form each subsystem

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // *IMPORTANT* pedro docs says this is incorrect, visualizer values are below
    private final Pose start = poseFactory.of(53, 8.6, 90);
    private final Pose shoot1 = poseFactory.of(58, 22.5, 90);
    private final Pose flowerReady1Start = poseFactory.of(58, 22.5, 90);
    private final Pose flowerReady1 = poseFactory.of(16.75, 46.75, 0);
    private final Pose backUp1 = poseFactory.of(10.6, 46.75, 0);
    private final Pose flowerCollect1 = poseFactory.of(16.75, 46.75, 0);
    private final Pose shoot2Start = poseFactory.of(16.75, 46.75, 0);
    private final Pose shoot2 = poseFactory.of(58, 119, 270);
    private final Pose shoot2Control1 = poseFactory.of(16.75, 118.75, 0);
    private final Pose point6 = poseFactory.of(46.75, 124.75, 270);
    private final Pose backUp2 = poseFactory.of(46.75, 130.75, 270);
    private final Pose collectFlower2 = poseFactory.of(46.75, 124.75, 270);
    private final Pose readyFlower2 = poseFactory.of(58, 119, 270);
    private final Pose park = poseFactory.of(7.75, 118.75, 270);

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

                // === SHOOT 1 ===
                follow(follower, shoot1()),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 1 INTAKE ===
                follow(follower, flowerReady1()),
                follow(follower, backUp1()),
                subsystems.intakeOn(),
                subsystems.transferOn(),
                parallel(
                        follow(follower, flowerCollect1()),
                        subsystems.flowerDown()
                ),
                waitMs(1500),
                subsystems.intakeOff(),
                subsystems.transferOff(),
                subsystems.flowerUp(),

                // === SHOOT 2 (FLOWER 1 BALLS) ===
                follow(follower, shoot2()),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 2 INTAKE ===
                follow(follower, path6()),
                follow(follower, backUp2()),
                subsystems.intakeOn(),
                subsystems.transferOn(),
                parallel(
                        follow(follower, collectFlower2()),
                        subsystems.flowerDown()
                ),
                waitMs(1500),
                subsystems.intakeOff(),
                subsystems.transferOff(),
                subsystems.flowerUp(),

                // === SHOOT 3 & PARK ===
                follow(follower, readyFlower2()),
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
            subsystems.updateNumBalls();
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
        return Paths.line(start, shoot1).linear(start, shoot1);
    }

    public Path flowerReady1() {
        return Paths.line(flowerReady1Start, flowerReady1).linear(flowerReady1Start, flowerReady1);
    }

    public Path backUp1() {
        return Paths.line(flowerReady1, backUp1).constant(backUp1);
    }

    public Path flowerCollect1() {
        return Paths.line(backUp1, flowerCollect1).constant(flowerCollect1);
    }

    public Path shoot2() {
        return Paths.curve(shoot2Start, shoot2Control1, shoot2).linear(shoot2Start, shoot2);
    }

    public Path path6() {
        return Paths.line(shoot2, point6).constant(point6);
    }

    public Path backUp2() {
        return Paths.line(point6, backUp2).constant(backUp2);
    }

    public Path collectFlower2() {
        return Paths.line(backUp2, collectFlower2).constant(collectFlower2);
    }

    public Path readyFlower2() {
        return Paths.line(collectFlower2, readyFlower2).constant(readyFlower2);
    }

    public Path park() {
        return Paths.line(readyFlower2, park).constant(park);
    }
}