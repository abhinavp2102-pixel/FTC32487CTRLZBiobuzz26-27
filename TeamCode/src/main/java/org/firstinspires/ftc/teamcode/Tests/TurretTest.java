package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

@TeleOp(name = "TestTurret", group="Test")
public class TurretTest extends OpMode { // temporary file to test servo positions

    public Servo angleServo = null;
    public DcMotorEx turretMotor = null;
    public DcMotorEx shooter= null;
    private double angle;
    private double rotation;
    private double targetVelocity;

    @Override
    public void init() {

        angleServo = hardwareMap.get(Servo.class, "angle_servo");
        turretMotor = hardwareMap.get(DcMotorEx.class, "turret_motor");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");

        turretMotor.setPower(0);
        turretMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        turretMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

    }

    @Override
    public void loop() {




        telemetry.update();
    }

}
