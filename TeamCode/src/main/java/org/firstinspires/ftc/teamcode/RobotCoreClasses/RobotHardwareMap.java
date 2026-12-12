package org.firstinspires.ftc.teamcode.RobotCoreClasses;


import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class RobotHardwareMap {
    // Define your hardware components

    public DcMotor leftFrontDrive = null;
    public DcMotor leftBackDrive = null;
    public DcMotor rightFrontDrive = null;
    public DcMotor rightBackDrive = null;

    public DcMotorEx intake = null;
    public DcMotorEx shooter = null;
    public double baseVelocity = 1555;
    public DcMotorEx transfer = null;
    public DcMotorEx feeder = null;
    public Servo hoodServo = null;
    public Servo flowerRampServo = null;
    public double downPos = 0;
    public double upPos = 0.42;
    public RevColorSensorV3 intakeSensor;
    public double openTransferDistance = 71.12;
    public boolean lastTransferDetected = false;
    public RevColorSensorV3 shooterSensor;
    public double openShooterDistance = 71.12;
    public boolean isShooterReady = false;
    public boolean lastShooterDetected = false;
    public int ballCount = 0; // uses both Transfer and Shooter sensors.
    public Limelight3A limelight = null;

    // Local copy of the hardware map
    private HardwareMap hwMap = null;

    // Constructor (can be left empty)
    public RobotHardwareMap() {
    }
    // Initialize the hardware
    public void init(HardwareMap ahwMap) {
        hwMap = ahwMap;

        // Define and Initialize Motors/Servos using the configuration names
        leftFrontDrive = hwMap.get(DcMotor.class, "left_front_drive");
        leftBackDrive = hwMap.get(DcMotor.class, "left_back_drive");
        rightFrontDrive = hwMap.get(DcMotor.class, "right_front_drive");
        rightBackDrive = hwMap.get(DcMotor.class, "right_back_drive");

        intake = hwMap.get(DcMotorEx.class, "intake");
        shooter = hwMap.get(DcMotorEx.class, "shooter");
        transfer = hwMap.get(DcMotorEx.class, "transfer");
        feeder = hwMap.get(DcMotorEx.class, "transfer_two");

        hoodServo = hwMap.get(Servo.class, "hood_servo");
        flowerRampServo = hwMap.get(Servo.class, "flower_ramp_servo");

        limelight = hwMap.get(Limelight3A.class, "limelight");
        intakeSensor = hwMap.get(RevColorSensorV3.class, "intake_sensor");
        shooterSensor = hwMap.get(RevColorSensorV3.class, "shooter_sensor");

        // Set motor directions
        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotorEx.Direction.REVERSE);
        transfer.setDirection(DcMotorEx.Direction.REVERSE);
        feeder.setDirection(DcMotorEx.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Set all motors to zero power
        leftFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightFrontDrive.setPower(0);
        rightBackDrive.setPower(0);
        intake.setPower(0);
        shooter.setPower(0);
        transfer.setPower(0);
        feeder.setPower(0);

        // Set servos to ready position
        hoodServo.setPosition(0.07); // *test*
        flowerRampServo.setPosition(0.45); // *test*

        // Set motor run modes (optional) - add other motors later
        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        limelight.pipelineSwitch(0);
        limelight.start();
    }
}
