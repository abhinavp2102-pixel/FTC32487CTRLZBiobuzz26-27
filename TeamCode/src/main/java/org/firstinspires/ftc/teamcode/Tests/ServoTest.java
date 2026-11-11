package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@TeleOp(name = "ServoTest", group="TeleOp")
public class ServoTest extends OpMode { // temporary file to test servo positions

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

        robot = new RobotHardwareMap();
        robot.init(hardwareMap);

        resetSubsystems();
    }

    @Override
    public void loop() {
        robot.limelightServo.setPosition(gamepad1.left_stick_y);
        robot.blockerServo.setPosition(gamepad1.right_stick_x);
        telemetry.addData("limelight servo position", robot.limelightServo.getPosition());
        telemetry.addData("blocker servo position", robot.blockerServo.getPosition());

        telemetry.update();
    }

}
