package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@TeleOp(name = "TestServo", group="Test")
public class ServoTest extends OpMode { // temporary file to test servo positions

    public Servo servo = null;
    private double pos;

    @Override
    public void init() {

        servo = hardwareMap.get(Servo.class, "flower_ramp_servo");
        pos = 0;
        servo.setPosition(pos);

    }

    @Override
    public void loop() {

        if (gamepad1.aWasPressed()) {pos += 0.01; servo.setPosition(pos);}
        if (gamepad1.bWasPressed()) {pos -= 0.01; servo.setPosition(pos);}
        if (servo.getPosition() < 0) {pos = 0; servo.setPosition(pos);}
        telemetry.addData("Servo Actual Position", servo.getPosition());

        telemetry.update();
    }

}
