package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static com.pedropathing.api.Paths.*;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.pedro.Constants;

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
import static com.pedropathing.ivy.pedro.PedroCommands.hold;
import static com.pedropathing.ivy.commands.Commands.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class TwoTipAutonPath extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // *IMPORTANT* pedro docs says this is incorrect, visualizer values are below
    private final Pose point1 = poseFactory.of(9, 9, 90);
    private final Pose shootingPoint1 = poseFactory.of(58, 9, 90);
    private final Pose point2 = poseFactory.of(94, 15, 270);
    private final Pose shootingPoint2 = poseFactory.of(58, 123, 270);
    private final Pose shootingPoint2Control1 = poseFactory.of(59.2484, 47.6992, 0);
    private final Pose point4 = poseFactory.of(47, 125, 90);
    private final Pose point5 = poseFactory.of(58, 123, 270);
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
                subsystems.shooterOn(1555), // 1720 rpm, not ticks
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                subsystems.intakeOn(),
                follow(follower, collectBalls1()),
                follow(follower, shoot2()),
                subsystems.shoot(),
                parallel(waitMs(2000), subsystems.flowerDown()),
                subsystems.stopShoot(),

                subsystems.intakeOn(),
                follow(follower, collectFlowerBalls1()),
                follow(follower, shoot2()),
                subsystems.shoot(),
                waitMs(2000),
                subsystems.stopShoot(),

                subsystems.intakeOn(),
                follow(follower, collectFlowerBalls2()),
                follow(follower, shoot1()),
                subsystems.shoot(),
                waitMs(2000),

                subsystems.stopShoot(),
                subsystems.shooterOff(),
                subsystems.transferOff(),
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
        follower.setPose(shootingPoint1); // try and use limelight for proper positioning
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



    public Path collectBalls1() { // go to balls on the start side on the field (start intake before)
        return line(shootingPoint1, point1).constant(point1);
    }

    public Path shoot1() { // return to starting position, which is shootPose
        return line(point1, shootingPoint1).constant(shootingPoint1);
    }

    public Path collectFlowerBalls1() { // go to nearest flower
        return line(shootingPoint1, point2).linear(shootingPoint1, point2);
    }

    public Path shoot2() { // curve to other side and shoot (may hit other robots)
        return curve(point2, shootingPoint2Control1, shootingPoint2).constant(shootingPoint2);
    }

    public Path collectFlowerBalls2() { // go to nearest flower
        return line(shootingPoint2, point4).linear(shootingPoint2, point4);
    }

    public Path shoot3() { // return to shooting pose
        return line(point4, point5).linear(point4, point5);
    }

    public static Command turnTo(Follower follower, double x, double y, double degrees) {
        return hold(follower, new Pose(x, y, Math.toRadians(degrees)));
    }
    public Path park() {
        return curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
}