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

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import org.firstinspires.ftc.teamcode.RobotCoreClasses.RobotHardwareMap;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.Subsystems;

/*
 * This file includes a teleop (driver-controlled) file for the goBILDA® Robot in 3 Days for the
 * 2025-2026 FIRST® Tech Challenge season DECODE™!
 */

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

    public DcMotorEx intake = null;
    public DcMotorEx shooter = null;

    private final boolean previousDpadUp = false;
    private final boolean previousDpadDown = false;
    private double targetVelocity;
    public DcMotorEx transfer = null;
    public DcMotorEx transfer2 = null;


    public Servo hoodServo = null;

    private double currentHoodServoPos;

    public Servo flowerRampServo = null;
    private double currentFlowerRampPos;

    public IMU imu = null;

    public double feederPower = 0.8;

    /*
     * Code to run ONCE when the driver hits INIT
     */
    @Override
    public void init() {

        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");

        intake = hardwareMap.get(DcMotorEx.class, "intake");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        transfer2 = hardwareMap.get(DcMotorEx.class, "transfer_two");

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
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        shooter.setDirection(DcMotorEx.Direction.REVERSE);
        transfer2.setDirection(DcMotorEx.Direction.REVERSE);

        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        intake.setPower(0);
        shooter.setPower(0);
        transfer.setPower(0);
        currentFlowerRampPos = 0.42;
        targetVelocity = 1555;
        flowerRampServo.setPosition(currentFlowerRampPos);

        currentHoodServoPos = 0.08;
        hoodServo.setPosition(currentHoodServoPos); // *test*

        // Set motor run modes (optional) - add other motors later
        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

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

        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x, imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));

        if (gamepad1.a) {
            intake.setPower(1);
            transfer.setPower(1);
        }

        if (gamepad1.b) {
            intake.setPower(0);
            transfer.setPower(0);
        }

        if (gamepad1.left_bumper) {
            transfer2.setPower(-1);
        }

        if (gamepad1.right_bumper) {
            intake.setPower(-1);
            transfer.setPower(-1);
        }

        if (gamepad1.x) {
            transfer2.setPower(0.75);
        }
        if (gamepad1.y) {
            transfer2.setPower(0);
        }

        shooter.setVelocity(targetVelocity);

        if (gamepad1.dpad_right) {
            flowerRampServo.setPosition(0);
        }

        if (gamepad1.dpad_left) {
            flowerRampServo.setPosition(0.42);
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
            transfer2.setPower(feederPower);
        }

        if (gamepad2.a) {
            feederPower += 0.05;
            transfer2.setPower(feederPower);
        }
        telemetry.addData("Shooter Velocity: ", targetVelocity);
        telemetry.addData("Feeder Speed: ", feederPower);
        telemetry.update();
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }

    void mecanumDrive(double forward, double strafe, double rotate, double heading) {
        // Rotate the forward and strafe inputs by the negative heading (in radians)
        double rotX = strafe * Math.cos(-heading) - forward * Math.sin(-heading);
        double rotY = strafe * Math.sin(-heading) + forward * Math.cos(-heading);

        // Optional: compensate for imperfect strafing traction on mecanum wheels
        // rotX = rotX * 1.1;

        // Use rotY as the new forward and rotX as the new strafe
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rotate), 1);

        double leftFrontPower = (rotY + rotX + rotate) / denominator;
        double rightFrontPower = (rotY - rotX - rotate) / denominator;
        double leftBackPower = (rotY - rotX + rotate) / denominator;
        double rightBackPower = (rotY + rotX - rotate) / denominator;

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);

    }

}