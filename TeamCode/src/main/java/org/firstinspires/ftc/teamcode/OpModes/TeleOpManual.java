/*   MIT License
 *   Copyright (c) [2025] [Base 10 Assets, LLC]
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy
 *   of this software and associated documentation files (the "Software"), to deal
 *   in the Software without restriction, including without limitation the rights
 *   to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *   copies of the Software, and to permit persons to whom the Software is
 *   furnished to do so, subject to the following conditions:

 *   The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.

 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *   IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *   FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *   AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *   LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *   OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *   SOFTWARE.
 */


package org.firstinspires.ftc.teamcode.OpModes;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Tests.RGBLightTest;

/*
 * This file includes a teleop (driver-controlled) file for the goBILDA® Robot in 3 Days for the
 * 2025-2026 FIRST® Tech Challenge season DECODE™!
 */
@Config
@TeleOp(name = "ManualTeleOp")
//@Disabled
public class TeleOpManual extends OpMode {
    final double FEED_TIME_SECONDS = 0.80; //The feeder servos run this long when a shot is requested.
    final double STOP_SPEED = 0.0; //We send this power to the servos when we want them to stop.
    final double FULL_SPEED = 1.0;

    // Declare OpMode members.
    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;



    private enum IntakeState {
        ON,
        OFF
    }

    private final IntakeState intakeState = IntakeState.OFF;

    // Set up a variable for each drive wheel to save power level for telemetry
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    public DcMotorEx pathway = null;
    public DcMotorEx shooter = null;

    private final boolean previousDpadUp = false;
    private final boolean previousDpadDown = false;

    public static double P = 25;
    public static double I = 0.13;
    public static double D = 0;
    public static double F = 13;

    public static double targetVelocity = 1550;

    private double lastP = 0;
    private double lastI = 0;
    private double lastD = 0;
    private double lastF = 0;
    public DcMotorEx feeder = null;


    public Servo hoodServo = null;

    private double currentHoodServoPos;

    public Servo flowerRampServo = null;
    private double currentFlowerRampPos;

    public IMU imu = null;

    private Servo rgbLight;

    private ElapsedTime feederTimer = new ElapsedTime(ElapsedTime.Resolution.SECONDS);

    public enum STATES {
        ERROR,
        READY,
        LESS_BALLS,
        NOT_AIMED,
    }

    private RGBLightTest.STATES states;

    public double feederPower = 1;

    public RevColorSensorV3 intakeSensor = null;
    private final ElapsedTime intakeTimer = new ElapsedTime();
    private boolean intakeTimerStarted = false;
    public int ballCount = 0;

    public MultipleTelemetry tele = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

    /*
     * Code to run ONCE when the driver hits INIT
     */
    @Override
    public void init() {

        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");

        pathway = hardwareMap.get(DcMotorEx.class, "pathway");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        feeder = hardwareMap.get(DcMotorEx.class, "feeder");
        intakeSensor = hardwareMap.get(RevColorSensorV3.class, "intake_sensor");

        flowerRampServo = hardwareMap.get(Servo.class, "flower_ramp_servo");
        hoodServo = hardwareMap.get(Servo.class, "hood_servo");

        imu = hardwareMap.get(IMU.class, "imu");

        /*
         * To drive forward, most robots need the motor on one side to be reversed,
         * because the axles point in opposite directions. Pushing the left stick forward
         * MUST make robot go forward. So adjust these two lines based on your first test drive.
         * Note: The settings here assume direct drive on left and right wheels. Gear
         * Reduction or 90 Deg drives may require direction flips
         */
        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        shooter.setDirection(DcMotorEx.Direction.REVERSE);
        feeder.setDirection(DcMotorEx.Direction.FORWARD);
        pathway.setDirection(DcMotorEx.Direction.REVERSE);

        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        pathway.setPower(0);
        shooter.setPower(0);
        feeder.setPower(0);
        currentFlowerRampPos = 0.47;

        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        shooter.setVelocityPIDFCoefficients(P, I, D, F);
        lastP = P;
        lastI = I;
        lastD = D;
        lastF = F;
        shooter.setVelocity(1555);
        flowerRampServo.setPosition(currentFlowerRampPos);

        currentHoodServoPos = 0.08;
        hoodServo.setPosition(currentHoodServoPos); // *test*

        // Set motor run modes (optional) - add other motors later



        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        ));
        imu.initialize(parameters);

        /*
         * Tell the driver that initialization is complete.
         */
        telemetry.addData("Status", "Initialized");
    }

    /*
     * Code to run REPEATEDLY after the driver hits INIT, but before they hit START
     */
    @Override
    public void init_loop() {
    }

    /*
     * Code to run ONCE when the driver hits START
     */
    @Override
    public void start() {
    }

    /*
     * Code to run REPEATEDLY after the driver hits START but before they hit STOP
     */
    @Override
    public void loop() {

        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        // --- INTAKE SENSOR & PATHWAY TIMER LOGIC ---
        double intakeDistance = intakeSensor.getDistance(DistanceUnit.MM);

        if (!Double.isNaN(intakeDistance) && intakeDistance <= 45.0) {
            if (!intakeTimerStarted) {
                intakeTimer.reset();
                intakeTimerStarted = true;
            }

            if (intakeTimer.milliseconds() >= 75) {
                ballCount = 4;
//                pathway.setPower(0); // Stop pathway when ball sensed continuously >= 75 ms
            }
        } else {
            intakeTimerStarted = false;
            if (!gamepad1.a && !gamepad1.right_bumper) {
                pathway.setPower(1); // Keep pathway ON otherwise
            }
        }

        if (gamepad1.b) {
            pathway.setPower(0.75);
        }

        if (gamepad1.a) {
            pathway.setPower(0);
        }

        if (gamepad1.left_bumper) {
            feeder.setPower(-1);
        }

        if (gamepad1.right_bumper) {
            pathway.setPower(-1);
        }

        if (gamepad1.x) {
            boolean timerPassed;
            feederTimer.reset();
            timerPassed = false;
            feeder.setPower(feederPower);
            while (!timerPassed) {
                if (feederTimer.milliseconds() >= 750) {
                    timerPassed = true;
                    feeder.setPower(0);
                }
            }
        }

        if (P != lastP || I != lastI || D != lastD || F != lastF) {
            shooter.setVelocityPIDFCoefficients(P, I, D, F);
            lastP = P;
            lastI = I;
            lastD = D;
            lastF = F;
        }
        shooter.setVelocity(targetVelocity);

        if (gamepad1.dpad_right) {
            flowerRampServo.setPosition(0);
        }

        if (gamepad1.dpad_left) {
            flowerRampServo.setPosition(0.47);
        }

        if (gamepad1.dpad_up) {
            currentHoodServoPos += 0.01;
            hoodServo.setPosition(currentHoodServoPos);
        }

        if (gamepad1.dpad_down) {
            currentHoodServoPos -= 0.01;
            hoodServo.setPosition(currentHoodServoPos);
        }
        if (gamepad2.dpad_up) {
            targetVelocity += 5;
            shooter.setVelocity(targetVelocity);
        }

        if (gamepad2.dpad_down) {
            targetVelocity -= 5;
            shooter.setVelocity(targetVelocity);
        }
        if (gamepad2.y) {
            feederPower += 0.05;
            feeder.setPower(feederPower);
        }

        if (gamepad2.a) {
            feederPower -= 0.05;
            feeder.setPower(feederPower);
        }

        if (gamepad1.options || gamepad1.back) {
            imu.resetYaw();
        }

        tele.addData("Shooter Velocity: ", targetVelocity);
        tele.addData("Actual Velocity:", shooter.getVelocity());
        tele.addData("PIDF F Value: ", F);
        tele.addData("Feeder Speed: ", feederPower);
        tele.update();
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }

    void mecanumDrive(double forward, double strafe, double rotate) {

        // 2. Normalize wheel powers
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1);

        // 3. Wheel power equations (works with your current init() directions)
        double leftFrontPower  = (forward + strafe + rotate) / denominator;
        double rightFrontPower = (forward - strafe - rotate) / denominator;
        double leftBackPower   = (forward - strafe + rotate) / denominator;
        double rightBackPower  = (forward + strafe - rotate) / denominator;

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);
    }

}