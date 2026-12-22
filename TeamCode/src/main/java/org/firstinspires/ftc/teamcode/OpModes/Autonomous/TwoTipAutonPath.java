package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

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
    private final Pose flowerFront1 = poseFactory.of(16.75, 46.75, 0);
    private final Pose flowerCollect1 = poseFactory.of(10.6, 46.75, 0);
    private final Pose shoot2 = poseFactory.of(58, 119, 270);
    private final Pose shoot2Control = poseFactory.of(16.75, 118.75, 0);
    private final Pose flowerFront2 = poseFactory.of(46.75, 124.75, 270);
    private final Pose flowerCollect2 = poseFactory.of(46.75, 130.90, 270);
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
                follow(follower, moveToShoot1()),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 1 INTAKE ===
                follow(follower, moveToFlowerReady()),
                subsystems.pathwayOn(),
                parallel(
                        subsystems.flowerDown(),
                        sequential(
                                waitMs(1000),
                                follow(follower, moveToFlowerCollect1())
                        )
                ),
                waitMs(1500),
                follow(follower, backUp1()),
                subsystems.pathwayOff(),

                // === SHOOT 2 (FLOWER 1 BALLS) ===
                parallel(
                        follow(follower, moveToShoot2()),
                        subsystems.flowerUp()
                ),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 2 INTAKE ===
                follow(follower, moveToFlowerReady2()),
                subsystems.pathwayOn(),
                parallel(
                        subsystems.flowerDown(),
                        sequential(
                                waitMs(1000),
                                follow(follower, moveToFlowerCollect2())
                        )
                ),
                waitMs(1500),
                follow(follower, backUp2()),
                subsystems.pathwayOff(),


                // === SHOOT 3 & PARK ===
                parallel(
                        follow(follower, flowerToShoot2()),
                        subsystems.flowerUp()
                ),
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
        robot.initialize(hardwareMap);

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



    public Path moveToShoot1() {
        return Paths.line(start, shoot1).linear(start, shoot1);
    }

    public Path moveToFlowerReady() {
        return Paths.line(shoot1, flowerFront1).linear(shoot1, flowerFront1);
    }
    public Path moveToFlowerCollect1() {
        return Paths.line(flowerFront1, flowerCollect1).constant(flowerFront1);
    }
    public Path backUp1() {
        return Paths.line(flowerCollect1, flowerFront1).constant(flowerCollect1);
    }
    public Path moveToShoot2() {
        return Paths.curve(flowerFront1, shoot2Control, shoot2).linear(flowerFront1, shoot2);
    }

    public Path moveToFlowerReady2() {
        return Paths.line(shoot2, flowerFront2).constant(flowerFront2);
    }
    public Path moveToFlowerCollect2() {
        return Paths.line(flowerFront2, flowerCollect2).constant(flowerFront2);
    }
    public Path backUp2() {
        return Paths.line(flowerCollect2, flowerFront2).constant(flowerCollect2);
    }
    public Path flowerToShoot2() {
        return Paths.line(flowerFront2, shoot2).constant(flowerFront2);
    }

    public Path park() {
        return Paths.line(shoot2, park).constant(park);
    }
}