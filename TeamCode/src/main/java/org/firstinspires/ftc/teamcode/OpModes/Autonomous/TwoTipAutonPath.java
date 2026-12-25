package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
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
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@Autonomous(name = "TwoTipAutoPath", group = "Autonomous")
public class TwoTipAutonPath extends LinearOpMode {

    private Follower follower;
    private Subsystems subsystems; // uses hardware map to form each subsystem

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // Poses
    private final Pose start = poseFactory.of(53, 8.6, 270);
    private final Pose shoot1 = poseFactory.of(58, 10.6, 270);

    private final Pose flowerFront1 = poseFactory.of(18.75, 47, 180);
    private final Pose flowerCollect1 = poseFactory.of(15, 47, 180);
    // Slight (X, Y) displacement (0.3 in) so Paths.line has non-zero length
    private final Pose flowerShake1A = poseFactory.of(14.75, 47.15, 180);
    private final Pose flowerShake1B = poseFactory.of(15, 46.85, 180);

    private final Pose shoot2 = poseFactory.of(58, 129, 90);
    private final Pose shoot2Control1 = poseFactory.of(17, 115.37, 0);

    private final Pose shoot2Control2 = poseFactory.of(59.1584, 100.6375, 0);

    private final Pose flowerFront2 = poseFactory.of(47.75, 119, 90);
    private final Pose flowerCollect2 = poseFactory.of(47.75, 125.75, 90);
    // Slight (X, Y) displacement (0.3 in) so Paths.line has non-zero length
    private final Pose flowerShake2A = poseFactory.of(48.05, 126, 95);
    private final Pose flowerShake2B = poseFactory.of(47.45, 125.50, 85);

    private final Pose park = poseFactory.of(7.75, 97.75, 90);

    private final ElapsedTime matchTimer = new ElapsedTime();

    public MultipleTelemetry tele = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

    public void resetOdometry() { // recalibrates odometry pods, pinpoint, and Limelight

    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                Command.build().setStart(() -> telemetry.addData("Auton Step", "0: Resetting")).setDone(() -> true),
                subsystems.rgbLight(3),
                subsystems.resetAll(),
                subsystems.spinUp(),
                waitMs(3500),

                // === SHOOT 1 ===
                Command.build().setStart(() -> telemetry.addData("Auton Step", "1: Shooting First")).setDone(() -> true),
                follow(follower, moveToShoot1()),
                subsystems.rgbLight(1),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 1 INTAKE & SHAKE ===
                Command.build().setStart(() -> telemetry.addData("Auton Step", "2: Intaking First Flower")).setDone(() -> true),
                subsystems.rgbLight(3),
                parallel(
                        follow(follower, moveToFlowerReady()),
                        subsystems.flowerDown()
                ),
                subsystems.pathwayOn(),
                waitMs(1000),
                follow(follower, moveToFlowerCollect1()),
                waitMs(250),
                // Shake 5 degrees to either side to agitate balls
                follow(follower, shake1A()),
                follow(follower, shake1B()),
                follow(follower, shake1Reset()),
                waitMs(500),
                follow(follower, backUp1()),
                subsystems.pathwayOff(),

                // === SHOOT 2 (FLOWER 1 BALLS) ===
                Command.build().setStart(() -> telemetry.addData("Auton Step", "3: Second Shooting")).setDone(() -> true),
                subsystems.flowerUp(),
                parallel(
                        subsystems.hoodUp(),
                        follow(follower, moveToShoot2())
                ),
                subsystems.rgbLight(1),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                // === FLOWER 2 INTAKE & SHAKE ===
                Command.build().setStart(() -> telemetry.addData("Auton Step", "4: Intaking Second Flower")).setDone(() -> true),
                subsystems.rgbLight(3),
                follow(follower, moveToFlowerReady2()),
                subsystems.flowerDown(),
                subsystems.pathwayOn(),
                waitMs(1000),
                follow(follower, moveToFlowerCollect2()),
                waitMs(250),
                // Shake 5 degrees to either side to agitate balls
                follow(follower, shake2A()),
                follow(follower, shake2B()),
                follow(follower, shake2Reset()),
                waitMs(500),
                follow(follower, backUp2()),
                subsystems.pathwayOff(),

                // === SHOOT 3 & PARK ===
                Command.build().setStart(() -> telemetry.addData("Auton Step", "5: Third Shooting")).setDone(() -> true),
                parallel(
                        follow(follower, flowerToShoot2()),
                        subsystems.flowerUp()
                ),
                subsystems.rgbLight(1),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),
                subsystems.stopSpin(),
                Command.build().setStart(() -> telemetry.addData("Auton Step", "6: Parking")).setDone(() -> true),
                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {

        RobotHardwareMap robot = new RobotHardwareMap(); // contains all motors and servos
        robot.initialize(hardwareMap);

        subsystems = new Subsystems(robot); // stores hardware into class with commands
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start); // try and use limelight for proper positioning
        follower.update();

        waitForStart();
        matchTimer.reset();
        resetOdometry(); // currently empty
        schedule(autoRoutine()); // primary run command

        while (opModeIsActive() && !isStopRequested()) {
            follower.update();
            subsystems.updateNumBalls();
            Scheduler.execute();

            tele.addData("Pose X (in)", "%.2f", follower.pose().x());
            tele.addData("Pose Y (in)", "%.2f", follower.pose().y());
            tele.addData("Heading (deg)", "%.1f°", Math.toDegrees(follower.pose().heading()));

            if (follower.currentPath() != null) {
                tele.addData("Dist to Target (in)", "%.2f", follower.distanceToEndpoint());
                tele.addData("Path number", follower.pathIndex());
                tele.addData("Follower Mode", follower.mode());
                tele.addData("Is Busy?", follower.isBusy());
            }

            tele.addData("Shooter Target Velocity", RobotHardwareMap.BASE_VELOCITY);
            tele.addData("Shooter Actual Velocity", robot.shooter.getVelocity());
            tele.addData("Is Shooting?", subsystems.isShooting);
            tele.addData("Match Time Remaining", "%.1fs", Math.max(0, 30.0 - matchTimer.seconds()));

            tele.update();
        }

        // save current position in OpModeStorage file to be used in TeleOp
        OpModeStorage.autonomousEndPose = follower.pose();

    }

    public Path moveToShoot1() {
        return Paths.line(start, shoot1).linear(start, shoot1);
    }

    public Path moveToFlowerReady() {
        return Paths.line(shoot1, flowerFront1).linear(flowerFront1, shoot1);
    }

    public Path moveToFlowerCollect1() {
        return Paths.line(flowerFront1, flowerCollect1).linear(flowerFront1, flowerCollect1);
    }

    public Path shake1A() {
        return Paths.line(flowerCollect1, flowerShake1A).linear(flowerCollect1, flowerShake1A);
    }

    public Path shake1B() {
        return Paths.line(flowerShake1A, flowerShake1B).linear(flowerShake1A, flowerShake1B);
    }

    public Path shake1Reset() {
        return Paths.line(flowerShake1B, flowerCollect1).linear(flowerShake1B, flowerCollect1);
    }

    public Path backUp1() {
        return Paths.line(flowerCollect1, flowerFront1).constant(flowerCollect1);
    }

    public Path moveToShoot2() {
        return Paths.curve(flowerFront1, shoot2Control1, shoot2Control2, shoot2).linear(flowerFront1, shoot2);
    }

    public Path moveToFlowerReady2() {
        return Paths.line(shoot2, flowerFront2).constant(flowerFront2);
    }

    public Path moveToFlowerCollect2() {
        return Paths.line(flowerFront2, flowerCollect2).constant(flowerFront2);
    }

    public Path shake2A() {
        return Paths.line(flowerCollect2, flowerShake2A).linear(flowerCollect2, flowerShake2A);
    }

    public Path shake2B() {
        return Paths.line(flowerShake2A, flowerShake2B).linear(flowerShake2A, flowerShake2B);
    }

    public Path shake2Reset() {
        return Paths.line(flowerShake2B, flowerCollect2).linear(flowerShake2B, flowerCollect2);
    }

    public Path backUp2() {
        return Paths.line(flowerCollect2, flowerFront2).constant(flowerCollect2);
    }

    public Path flowerToShoot2() {
        return Paths.line(flowerFront2, shoot2).constant(flowerFront2);
    }

    public Path park() {
        return Paths.line(shoot2, park).linear(shoot2, park);
    }
}