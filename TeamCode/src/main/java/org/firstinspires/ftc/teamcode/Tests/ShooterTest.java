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
@TeleOp(name = "TestShooter", group="Test")
public class ShooterTest extends OpMode {

    public static double TARGET_VELOCITY = 1000;
    private DcMotorEx shooter;

    private Servo hoodServo;
    public static double POSITION = 0;

    // Variables to track the previous state of the buttons for debouncing
    private boolean previousDpadUp = false;
    private boolean previousDpadDown = false;
    private boolean previousDpadRight = false;
    private boolean previousA = false;
    private boolean previousB = false;

    public static PIDFCoefficients FLYWHEEL_PIDF = new PIDFCoefficients(10.0, 0.0, 0.0, 12.0);


    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setVelocity(0);

        shooter.setVelocityPIDFCoefficients(
                FLYWHEEL_PIDF.p,
                FLYWHEEL_PIDF.i,
                FLYWHEEL_PIDF.d,
                FLYWHEEL_PIDF.f

        );

        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
        hoodServo.setPosition(0);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void loop() {
        // --- BUTTON DEBOUNCING LOGIC ---
        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed

        if (gamepad1.dpad_up && !previousDpadUp) {
            TARGET_VELOCITY += 25;
        }
        if (gamepad1.dpad_down && !previousDpadDown) {
            TARGET_VELOCITY -= 25;
        }
        if (gamepad1.dpad_right && !previousDpadRight) {
            TARGET_VELOCITY = 0;
        }


        // Save current states for the next loop comparison
        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;
        previousDpadRight = gamepad1.dpad_right;


        if (gamepad1.a && !previousA) {
            POSITION += 0.05;
            POSITION = Math.min(1.0, Math.max(0.0, POSITION));
            hoodServo.setPosition(POSITION);
        } else if (gamepad1.b && !previousB) {
            POSITION -= 0.05;
            POSITION = Math.min(1.0, Math.max(0.0, POSITION));
            hoodServo.setPosition(POSITION);
        }

        previousA = gamepad1.a;
        previousB = gamepad1.b;

        // --- SAFETY BOUNDS ---
        // Don't let target velocity drop below 0
        if (TARGET_VELOCITY < 0) {
            TARGET_VELOCITY = 0;
        }

        shooter.setVelocityPIDFCoefficients(
                FLYWHEEL_PIDF.p,
                FLYWHEEL_PIDF.i,
                FLYWHEEL_PIDF.d,
                FLYWHEEL_PIDF.f

        );

        // --- APPLY VELOCITY ---
        shooter.setVelocity(TARGET_VELOCITY);

        // --- TELEMETRY ---
        // Showing both target vs actual helps you tune or spot a struggling motor
        telemetry.addData("Target Velocity (ticks/sec)", TARGET_VELOCITY);
        telemetry.addData("Actual Velocity (ticks/sec)", shooter.getVelocity());
        telemetry.update();
    }
}
