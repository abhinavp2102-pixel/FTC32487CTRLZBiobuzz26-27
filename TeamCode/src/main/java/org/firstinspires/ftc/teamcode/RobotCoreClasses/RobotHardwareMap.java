package org.firstinspires.ftc.teamcode.RobotCoreClasses;


import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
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
    public DcMotorEx transfer = null;

    public Servo limelightServo = null;
    public double limelightUp = 0.65;
    public double limelightDown = 0.35;

    public Servo blockerServo = null;
    public double blockPos = 0.5;
    public double openPos = 0.75;

    public Servo hoodServo = null;

    public Servo flowerRampServo = null;
    public double downPos = 0.25;
    public double upPos = 0.75;

    public DistanceSensor transferSensor;
    public double openTransferDistance = 71.12;

    public boolean lastTransferDetected = false;

    public DistanceSensor shooterSensor;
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

//        limelightServo = hwMap.get(Servo.class, "limelight_servo");
        blockerServo = hwMap.get(Servo.class, "blocker_servo");
        hoodServo = hwMap.get(Servo.class, "hood_servo");
        flowerRampServo = hwMap.get(Servo.class, "flower_ramp_servo");

        limelight = hwMap.get(Limelight3A.class, "limelight");
        transferSensor = hwMap.get(RevColorSensorV3.class, "transfer_sensor");
        shooterSensor = hwMap.get(RevColorSensorV3.class, "shooter_sensor");

        // Set motor directions
        leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        rightBackDrive.setDirection(DcMotor.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Set all motors to zero power
        leftFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightFrontDrive.setPower(0);
        rightBackDrive.setPower(0);
        intake.setPower(0);
        shooter.setPower(0);
        transfer.setPower(0);

        // Set servos to ready position
//        limelightServo.setPosition(limelightUp);
        blockerServo.setPosition(1); // *test*
        hoodServo.setPosition(1); // *test*
        flowerRampServo.setPosition(0.25); // *test*

        // Set motor run modes (optional) - add other motors later
        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        limelight.pipelineSwitch(0);
        limelight.start();

    }
}
