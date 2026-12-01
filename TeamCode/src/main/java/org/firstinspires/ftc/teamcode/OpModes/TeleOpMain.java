package org.firstinspires.ftc.teamcode.OpModes;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "TeleOp Main", group = "TeleOp")
public class TeleOpMain extends OpMode {

    private Follower follower;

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

    private double convertRPM(double value) {
        double newvalue = (value/60.0)*28; // take target RPM, divide by 60 for secs, then multiply by 28 for ticks
        return newvalue;
    }

    @Override
    public void init() {

        follower = Constants.create(hardwareMap);

        robot = new RobotHardwareMap();
        robot.init(hardwareMap);

        resetSubsystems();

        follower.setPose(OpModeStorage.autonomousEndPose); // sets position to end of auton
        Scheduler.reset();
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

        follower.manual(powers);

        if (gamepad1.aWasPressed()) {
            Scheduler.schedule(subsystems.intakeOn());
        }

        if (gamepad1.bWasPressed()) {
            Scheduler.schedule(subsystems.intakeOff());
        }

        if (gamepad1.xWasPressed()) {
            Scheduler.schedule(subsystems.transferOn());
        }

        if (gamepad1.yWasPressed()) {
            Scheduler.schedule(subsystems.transferOff());
        }

        if (gamepad1.dpadRightWasPressed()) {
            Scheduler.schedule(subsystems.shooterOn(convertRPM(1720)));
        }

        if (gamepad1.dpadUpWasPressed()) {
            Scheduler.schedule(subsystems.openTurret());
        }

        if (gamepad1.dpadDownWasPressed()) {
            Scheduler.schedule(subsystems.blockTurret());
        }

        if (gamepad1.rightBumperWasPressed()) {
            Scheduler.schedule(subsystems.shoot());
        }

        if (gamepad1.leftBumperWasPressed()) {
            Scheduler.schedule(subsystems.stopShoot());
        }

        subsystems.updateNumBalls();

        telemetry.addData("Num Balls", subsystems.getNumBalls());
        telemetry.addData("Intake: ", robot.intake.getPower());
        telemetry.addData("Transfer: ", robot.transfer.getPower());
        telemetry.addData("Shooter Velocity: ", robot.shooter.getVelocity());

        Scheduler.execute();
        follower.update();
    }
}