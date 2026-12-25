package org.firstinspires.ftc.teamcode.RobotCoreClasses;


import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
@Config
public class RobotHardwareMap {
    // Define your hardware components

    public DcMotor leftFrontDrive = null;
    public DcMotor leftBackDrive = null;
    public DcMotor rightFrontDrive = null;
    public DcMotor rightBackDrive = null;

    public DcMotorEx intake = null;
    public DcMotorEx shooter = null;
    public static double P = 25;
    public static double I = 0.13;
    public static double D = 0;
    public static double F = 13;
    public static double BASE_VELOCITY = 1525;
    public DcMotorEx transfer = null;
    public DcMotorEx feeder = null;
    public Servo hoodServo = null;

    public Servo flowerRampServo = null;
    public static double DOWN_POS = 0;
    public static double UP_POS = 0.47;
    public RevColorSensorV3 intakeSensor;
    public static double OPEN_TRANSFER_DISTANCE = 71.12;

    public RevColorSensorV3 shooterSensor;
    public static double OPEN_SHOOTER_DISTANCE = 71.12;

    public Limelight3A limelight = null;

    public Servo rgbLight = null;

    // Local copy of the hardware map
    private HardwareMap hwMap = null;

    // Constructor (can be left empty)
    public RobotHardwareMap() {
    }
    // Initialize the hardware
    public void initialize(HardwareMap ahwMap) {
        hwMap = ahwMap;

        // Define and Initialize Motors/Servos using the configuration names
        leftFrontDrive = hwMap.get(DcMotor.class, "left_front_drive");
        leftBackDrive = hwMap.get(DcMotor.class, "left_back_drive");
        rightFrontDrive = hwMap.get(DcMotor.class, "right_front_drive");
        rightBackDrive = hwMap.get(DcMotor.class, "right_back_drive");

        intake = hwMap.get(DcMotorEx.class, "intake");
        shooter = hwMap.get(DcMotorEx.class, "shooter");
        transfer = hwMap.get(DcMotorEx.class, "transfer");
        feeder = hwMap.get(DcMotorEx.class, "feeder");

        hoodServo = hwMap.get(Servo.class, "hood_servo");
        flowerRampServo = hwMap.get(Servo.class, "flower_ramp_servo");

        limelight = hwMap.get(Limelight3A.class, "limelight");
        intakeSensor = hwMap.get(RevColorSensorV3.class, "intake_sensor");
        shooterSensor = hwMap.get(RevColorSensorV3.class, "shooter_sensor");
        rgbLight = hwMap.get(Servo.class, "rgb_light");

        // Set motor directions
        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        shooter.setDirection(DcMotor.Direction.REVERSE);
        intake.setDirection(DcMotorEx.Direction.REVERSE);
        transfer.setDirection(DcMotorEx.Direction.REVERSE);
        feeder.setDirection(DcMotorEx.Direction.FORWARD);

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

        // Query current battery voltage from the Control Hub
        double batteryVoltage = hwMap.voltageSensor.iterator().next().getVoltage();

        // If battery is below 13.0V, scale F up slightly so the shooter keeps full RPM (1525)
        double adjustedF = F * (13.5 / Math.max(10.0, batteryVoltage));

        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        shooter.setVelocityPIDFCoefficients(P, I, D, adjustedF);
        // Set servos to ready position
        hoodServo.setPosition(0.06); // *test*
        flowerRampServo.setPosition(UP_POS); // *test*
        rgbLight.setPosition(0.475);

        // Set motor run modes (optional) - add other motors later


        limelight.pipelineSwitch(0);
        limelight.start();
    }
}
