package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TestShooter", group="Test")
public class ShooterTest extends OpMode {

    private double targetVelocity;
    private DcMotorEx shooter;

    private Servo hoodServo;

    // Variables to track the previous state of the buttons for debouncing
    private boolean previousDpadUp = false;
    private boolean previousDpadDown = false;
    private boolean previousDpadLeft = false;
    private boolean previousDpadRight = false;
    private boolean previousALeft = false;
    private boolean previousBRight = false;


    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setVelocity(0);

        targetVelocity = 1000;

        hoodServo = hardwareMap.get(Servo.class, "hoodservo");
        hoodServo.setPosition(0.5);
    }

    @Override
    public void loop() {
        // --- BUTTON DEBOUNCING LOGIC ---
        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed

        if (gamepad1.dpad_up && !previousDpadUp) {
            targetVelocity += 50;
        }
        if (gamepad1.dpad_down && !previousDpadDown) {
            targetVelocity -= 50;
        }
        if (gamepad1.dpad_right && !previousDpadRight) {
            targetVelocity += 5;
        }
        if (gamepad1.dpad_left && !previousDpadLeft) {
            targetVelocity -= 5;
        }

        if (gamepad1.a && !previousALeft) {

        }

        // Save current states for the next loop comparison
        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;
        previousDpadLeft = gamepad1.dpad_left;
        previousDpadRight = gamepad1.dpad_right;

        // --- SAFETY BOUNDS ---
        // Don't let target velocity drop below 0
        if (targetVelocity < 0) {
            targetVelocity = 0;
        }

        // --- APPLY VELOCITY ---
        shooter.setVelocity(targetVelocity);

        // --- TELEMETRY ---
        // Showing both target vs actual helps you tune or spot a struggling motor
        telemetry.addData("Target Velocity (ticks/sec)", targetVelocity);
        telemetry.addData("Actual Velocity (ticks/sec)", shooter.getVelocity());
        telemetry.update();
    }
}
