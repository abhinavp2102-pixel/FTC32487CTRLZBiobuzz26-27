package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="Auton Basic", group="Autonomous")
public class AutonBasic extends LinearOpMode {
    private ElapsedTime timer;
    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;
    private DcMotorEx shooter = null;
    private DcMotor intake = null;
    private DcMotor transfer = null;
    private DcMotor feeder = null;
    private Servo hoodServo = null;
    private double velocity = 1555;

    @Override
    public void runOpMode() {
        timer = new ElapsedTime();
        timer.reset();
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");


        intake = hardwareMap.get(DcMotor.class, "intake");
        feeder = hardwareMap.get(DcMotor.class, "transfer_two");
        transfer = hardwareMap.get(DcMotor.class, "transfer");

        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
        hoodServo.setPosition(0.07);

        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        feeder.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);
        transfer.setZeroPowerBehavior(BRAKE);

        waitForStart();

        shooter.setVelocity(velocity);

        while (opModeIsActive() && shooter.getVelocity() < velocity * 0.95 && timer.seconds() < 5.0) {
            idle();
            telemetry.addLine("Waiting for Spin Up");
        }
        if (opModeIsActive()) {
            intake.setPower(1);
            transfer.setPower(1);
            feeder.setPower(0.5);

            sleep(5000);

            leftFrontDrive.setPower(-0.5);
            rightFrontDrive.setPower(-0.5);
            leftBackDrive.setPower(-0.5);
            rightBackDrive.setPower(-0.5);

            sleep(1000);

            leftFrontDrive.setPower(0);
            rightFrontDrive.setPower(0);
            leftBackDrive.setPower(0);
            rightBackDrive.setPower(0);

            intake.setPower(0);
            transfer.setPower(0);
            feeder.setPower(0);
            shooter.setPower(0);

        }
    }
}
