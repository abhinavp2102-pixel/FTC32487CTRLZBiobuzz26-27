package org.firstinspires.ftc.teamcode.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
@Config
@TeleOp(name = "ShooterTest", group="Test")
public class ShooterTest extends OpMode {

    public static double TARGET_VELOCITY = 1600;
    private DcMotorEx shooter;
    private DcMotor intake;
    private DcMotor transfer;
    private DcMotor feeder;
    private Servo hoodServo;
    public static double POSITION = 0;

    // Variables to track the previous state of the buttons for debouncing
    private boolean previousDpadUp = false;
    private boolean previousDpadDown = false;
    private boolean previousDpadRight = false;
    private double servoPos = 0.24;


    @Override
    public void init() {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        feeder = hardwareMap.get(DcMotorEx.class, "transfer_two");
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setVelocity(1600);


        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);

        intake.setPower(1);
        transfer.setPower(1);
        feeder.setPower(0.5);


        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
        hoodServo.setPosition(0.24);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        telemetry.update();
    }

    @Override
    public void loop() {
        // --- BUTTON DEBOUNCING LOGIC ---
        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed

        if (gamepad1.dpad_up && !previousDpadUp) {
            TARGET_VELOCITY += 5;
        }
        if (gamepad1.dpad_down && !previousDpadDown) {
            TARGET_VELOCITY -= 5;
        }
        if (gamepad1.dpad_right && !previousDpadRight) {
            TARGET_VELOCITY = 0;
        }


        // Save current states for the next loop comparison
        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;
        previousDpadRight = gamepad1.dpad_right;


        if (gamepad1.a) {
            servoPos += 0.01;
            hoodServo.setPosition(servoPos);
        }

        if (gamepad1.b) {
            servoPos -= 0.01;
            hoodServo.setPosition(servoPos);
        }
        // --- SAFETY BOUNDS ---
        // Don't let target velocity drop below 0
        if (TARGET_VELOCITY < 0) {
            TARGET_VELOCITY = 0;
        }

        // --- APPLY VELOCITY ---
        shooter.setVelocity(TARGET_VELOCITY);

        // --- TELEMETRY ---
        // Showing both target vs actual helps you tune or spot a struggling motor
        telemetry.addData("Target Velocity (ticks/sec)", TARGET_VELOCITY);
        telemetry.addData("Actual Velocity (ticks/sec)", shooter.getVelocity());
        telemetry.addData("Servo Position", servoPos);
        telemetry.update();
    }
}
