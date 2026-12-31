package org.firstinspires.ftc.teamcode.OpModes;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "TeleOp Main", group = "TeleOp")
public class TeleOpMain extends OpMode {

    private Follower follower;

    private Servo rgbLight;

    private RobotHardwareMap robot; // contains all motors and servos
    Subsystems subsystems; // uses hardware map to form each subsystem

    public void resetSubsystems() { // resets all hardware to a "zero" position (no expansion)
        subsystems = new Subsystems(robot); // needs update
        if (subsystems.resetMaster()) {
            telemetry.addData("Reset?", "Yes");
        } else {
            telemetry.addData("Reset?", "No");
        }
    }

    @Override
    public void init() {

        follower = Constants.create(hardwareMap);

        robot = new RobotHardwareMap();
        robot.initialize(hardwareMap);

        resetSubsystems();

        rgbLight = hardwareMap.get(Servo.class, "rgb_light");

        rgbLight.setPosition(0.388);

        Scheduler.reset();
        follower.update();
    }

    @Override
    public void start() {
        robot.shooter.setVelocity(RobotHardwareMap.BASE_VELOCITY);
        if (OpModeStorage.autonomousEndPose != null) {
            follower.setPose(OpModeStorage.autonomousEndPose);
        } else {
            follower.setPose(new Pose(7.75, 97.75, 90));
        }
        follower.update();
    }

    @Override
    public void loop() {

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x,
                follower.pose().heading()
        );

        if (powers.forward() != 0 || powers.strafe() != 0 || powers.turn() != 0) {
            follower.manual(powers);
        } else if (follower.mode() != Follower.Mode.HOLD) {
            follower.hold(follower.pose());
        }

        if (gamepad1.aWasPressed()) {
            if (robot.pathway.getPower() == 0) Scheduler.schedule(subsystems.pathwayOn());
            else Scheduler.schedule(subsystems.pathwayOff());

        }



        if (gamepad1.xWasPressed()) {
            if (robot.feeder.getPower() == 0) Scheduler.schedule(subsystems.feederOn());
            else Scheduler.schedule(subsystems.feederOff());
        }

        if (gamepad1.dpad_right) {
            if (robot.flowerRampServo.getPosition() < 0.25) {
                Scheduler.schedule(subsystems.flowerUp());
            } else {
                Scheduler.schedule(subsystems.flowerDown());
            }
        }

        if (gamepad1.options || gamepad1.back) {
            follower.setPose(new Pose(follower.pose().x(), follower.pose().y(), 0));
        }

        if (gamepad1.dpad_up) {
            subsystems.hoodPos = Math.min(1.0, subsystems.hoodPos + 0.01);
            robot.hoodServo.setPosition(subsystems.hoodPos);
        } else if (gamepad1.dpad_down) {
            subsystems.hoodPos = Math.max(0.0, subsystems.hoodPos - 0.01);
            robot.hoodServo.setPosition(subsystems.hoodPos);
        }


        subsystems.updateNumBalls();

        telemetry.addData("Num Balls", subsystems.getNumBalls());
        telemetry.addData("Pathway: ", robot.pathway.getPower());
        telemetry.addData("Shooter Velocity: ", robot.shooter.getVelocity());
        telemetry.addData("Heading Deg", Math.toDegrees(follower.pose().heading()));
        follower.update();
        Scheduler.execute();
    }
}