package org.firstinspires.ftc.teamcode.OpModes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.InterPLUT;
import org.firstinspires.ftc.teamcode.RobotCoreClasses.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
@TeleOp(name = "TeleOp Turret", group = "TeleOp")
public class TeleOpTurret extends OpMode {

    // --- FTC DASHBOARD TUNABLE CONSTANTS ---
    public static int PIPELINE_INDEX = 0;
    public static boolean INVERT_TURRET_MOTOR = false;

    // Turret Gearing (goBILDA 1150 RPM = 145.1 PPR, 2.75:1 turret reduction)
    public static double MOTOR_PPR = 145.1;
    public static double TURRET_GEAR_RATIO = 2.75;

    // Turret PD & Speed Limits (Capped low for 1150 RPM + 2.75:1 reduction)
    public static double MAX_TURRET_POWER = 0.30;
    public static double TURN_KP = 0.014;
    public static double TURN_KD = 0.0004;
    public static double AIM_DEADBAND_DEG = 0.75;
    public static double CROSSHAIR_BIAS_DEG = 0.0;

    // Turret Soft Limits (Degrees) to protect Limelight USB-C & shooter wires
    public static double MIN_TURRET_ANGLE_DEG = -170.0;
    public static double MAX_TURRET_ANGLE_DEG = 170.0;

    // Field Target Coordinates (Inches) for Odometry-Based Turret Tracking
    public static double TARGET_X = 72.0;
    public static double TARGET_Y = 144.0;
    public static double ODOM_AIM_KP = 0.015;

    // Limelight Filtering & AprilTag Geometry (Inches & Degrees)
    public static double MIN_TARGET_AREA_TA = 0.15;
    public static double MAX_STALENESS_MS = 150.0;
    public static double LENS_HEIGHT_IN = 14.0;
    public static double APRILTAG_HEIGHT_IN = 36.0;
    public static double LENS_PITCH_DEG = 25.0;

    // --- DISTANCE INTERPOLATION LOOKUP TABLES (InterPLUT: Distance in inches -> Target) ---
    public static InterPLUT shooterVelTable = new InterPLUT()
            .add(24.0,  1350.0)
            .add(48.0,  1500.0)
            .add(72.0,  1650.0)
            .add(96.0,  1800.0)
            .add(120.0, 1950.0);

    public static InterPLUT hoodPosTable = new InterPLUT()
            .add(24.0,  0.24)
            .add(48.0,  0.36)
            .add(72.0,  0.48)
            .add(96.0,  0.60)
            .add(120.0, 0.72);

    // Manual Fallback Defaults (Used when not holding Right Bumper)
    public static double MANUAL_SHOOTER_VEL = 1600.0;
    public static double MIN_HOOD_POS = 0.20;
    public static double MAX_HOOD_POS = 0.80;

    // Servo Positions
    public static double FLOWER_UP_POS = 0.47;
    public static double FLOWER_DOWN_POS = 0.0;

    // Shooter PIDF
    public static double P = 25.0;
    public static double I = 0.13;
    public static double D = 0.0;
    public static double F = 13.0;

    // --- HARDWARE MEMBERS ---
    private Follower follower = null;

    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;

    private DcMotorEx turretMotor = null;
    private DcMotorEx shooter = null;
    private DcMotorEx pathway = null;
    private DcMotorEx feeder = null;

    private Servo hoodServo = null;
    private Servo flowerRampServo = null;
    private Servo rgbLight = null;

    private Limelight3A limelight = null;
    private IMU imu = null;

    // State & Control Variables
    private double targetVelocity = MANUAL_SHOOTER_VEL;
    private double hoodServoPos = 0.24;
    private boolean flowerRampUp = true;
    private boolean pathwayOn = false;

    // Debouncing button states
    private boolean previousA = false;
    private boolean previousX = false;
    private boolean previousDpadUp = false;
    private boolean previousDpadDown = false;
    private boolean previousDpadLeft = false;
    private boolean previousDpadRight = false;

    private MultipleTelemetry tele;

    @Override
    public void init() {
        // 1. Initialize Drive Motors
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");

        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);

        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // 2. Initialize Turret Motor
        turretMotor = hardwareMap.get(DcMotorEx.class, "turret");
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turretMotor.setDirection(INVERT_TURRET_MOTOR
                ? DcMotorSimple.Direction.REVERSE
                : DcMotorSimple.Direction.FORWARD);

        // 3. Initialize Mechanism Motors
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        pathway = hardwareMap.get(DcMotorEx.class, "pathway");
        feeder = hardwareMap.get(DcMotorEx.class, "feeder");

        shooter.setDirection(DcMotorEx.Direction.REVERSE);
        pathway.setDirection(DcMotorEx.Direction.REVERSE);
        feeder.setDirection(DcMotorEx.Direction.FORWARD);

        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        pathway.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        double batteryVoltage = hardwareMap.voltageSensor.iterator().next().getVoltage();
        double adjustedF = F * (13.5 / Math.max(10.0, batteryVoltage));
        shooter.setVelocityPIDFCoefficients(P, I, D, adjustedF);

        // 4. Initialize Servos
        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
        flowerRampServo = hardwareMap.get(Servo.class, "flower_ramp_servo");
        rgbLight = hardwareMap.get(Servo.class, "rgb_light");

        hoodServoPos = hoodPosTable.get(24.0);
        hoodServo.setPosition(hoodServoPos);
        flowerRampServo.setPosition(FLOWER_UP_POS);
        rgbLight.setPosition(0.30); // Red-Orange (Manual / Standby)

        // 5. Initialize IMU
        imu = hardwareMap.get(IMU.class, "imu");
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        ));
        imu.initialize(parameters);

        // 6. Initialize Limelight 3A
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(PIPELINE_INDEX);
        limelight.setPollRateHz(100);

        // 7. Initialize Pedro Pathing Follower for Localization
        follower = Constants.create(hardwareMap);
        follower.update();

        tele = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        tele.addLine("Initialized! Center turret to 0 deg before hitting Start.");
        tele.update();
    }

    @Override
    public void start() {
        if (limelight != null) {
            limelight.start();
        }
        if (OpModeStorage.autonomousEndPose != null) {
            follower.setPose(OpModeStorage.autonomousEndPose);
        } else {
            follower.setPose(new Pose(7.75, 97.75, Math.toRadians(90)));
        }
        follower.update();
        shooter.setVelocity(MANUAL_SHOOTER_VEL);
    }

    @Override
    public void loop() {
        // ==================== 0. PEDRO LOCALIZATION UPDATE ====================
        if (follower != null) {
            follower.update();
        }

        // ==================== 1. MECANUM FIELD-CENTRIC DRIVE ====================
        fieldCentricDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        // Gamepad 1: Zero heading only (preserve X, Y odometry)
        if (gamepad1.y || gamepad1.options || gamepad1.back) {
            imu.resetYaw();
            if (follower != null) {
                follower.setPose(new Pose(follower.pose().x(), follower.pose().y(), 0.0));
            }
        }

        // Gamepad 2: Reset full pose to (8.6, 6.0, 0°)
        if (gamepad2.options || gamepad2.back || gamepad2.start) {
            imu.resetYaw();
            if (follower != null) {
                follower.setPose(new Pose(8.6, 6.0, 0.0));
            }
        }

        // ==================== 2. TURRET & AUTO-AIM LOGIC ====================
        double ticksPerTurretDeg = (MOTOR_PPR * TURRET_GEAR_RATIO) / 360.0;
        double currentTicks = turretMotor.getCurrentPosition();
        double currentAngleDeg = currentTicks / ticksPerTurretDeg;
        double currentVelDegPerSec = turretMotor.getVelocity() / ticksPerTurretDeg;

        double turretPower = 0.0;
        double distanceIn = 0.0;
        double tx = 0.0;
        double ty = 0.0;
        double ta = 0.0;
        double aimError = 0.0;
        boolean validTarget = false;
        boolean usingLimelight = false;

        // RIGHT BUMPER = HOLD FOR AUTO-AIM
        if (gamepad1.right_bumper) {
            LLResult result = (limelight != null) ? limelight.getLatestResult() : null;

            // 1. Check if Limelight has a valid vision target
            if (result != null
                    && result.isValid()
                    && result.getStaleness() < MAX_STALENESS_MS
                    && result.getTa() >= MIN_TARGET_AREA_TA) {

                usingLimelight = true;
                validTarget = true;
                tx = result.getTx();
                ty = result.getTy();
                ta = result.getTa();

                // a. Turret Yaw Control using Limelight tx
                aimError = tx + CROSSHAIR_BIAS_DEG;
                if (Math.abs(aimError) > AIM_DEADBAND_DEG) {
                    double pTerm = aimError * TURN_KP;
                    double dTerm = currentVelDegPerSec * TURN_KD;
                    turretPower = Range.clip(pTerm - dTerm, -MAX_TURRET_POWER, MAX_TURRET_POWER);
                }

                // b. Distance Calculation using Limelight ty
                double totalAngleRad = Math.toRadians(LENS_PITCH_DEG + ty);
                double tanAngle = Math.tan(totalAngleRad);
                if (tanAngle > 0.01) {
                    distanceIn = (APRILTAG_HEIGHT_IN - LENS_HEIGHT_IN) / tanAngle;
                    targetVelocity = shooterVelTable.get(distanceIn);
                    hoodServoPos = hoodPosTable.get(distanceIn);
                }
            } else {
                // 2. Fallback to Odometry-Based Target Point Tracking
                double robotX = (follower != null) ? follower.pose().x() : 0.0;
                double robotY = (follower != null) ? follower.pose().y() : 0.0;
                double robotHeading = (follower != null)
                        ? follower.pose().heading()
                        : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

                double dx = TARGET_X - robotX;
                double dy = TARGET_Y - robotY;
                double fieldAngleRad = Math.atan2(dy, dx);
                double targetTurretRad = fieldAngleRad - robotHeading;

                // Wrap target angle to [-PI, PI]
                while (targetTurretRad > Math.PI) targetTurretRad -= 2.0 * Math.PI;
                while (targetTurretRad < -Math.PI) targetTurretRad += 2.0 * Math.PI;

                double targetTurretDeg = Math.toDegrees(targetTurretRad);

                // Strictly enforce software limits on target angle
                targetTurretDeg = Range.clip(targetTurretDeg, MIN_TURRET_ANGLE_DEG, MAX_TURRET_ANGLE_DEG);

                aimError = targetTurretDeg - currentAngleDeg;
                if (Math.abs(aimError) > AIM_DEADBAND_DEG) {
                    turretPower = Range.clip(aimError * ODOM_AIM_KP, -MAX_TURRET_POWER, MAX_TURRET_POWER);
                }

                distanceIn = Math.hypot(dx, dy);
                targetVelocity = shooterVelTable.get(distanceIn);
                hoodServoPos = hoodPosTable.get(distanceIn);
            }
        } else {
            // MANUAL CONTROL MODE (Operator gamepad2 right_stick_x or manual fallback)
            if (Math.abs(gamepad2.right_stick_x) > 0.05) {
                turretPower = -gamepad2.right_stick_x * MAX_TURRET_POWER;
            }

            // Manual Shooter RPM adjustment
            if (gamepad1.dpad_up && !previousDpadUp) {
                MANUAL_SHOOTER_VEL += 25;
            }
            if (gamepad1.dpad_down && !previousDpadDown) {
                MANUAL_SHOOTER_VEL -= 25;
            }
            if (gamepad2.dpad_up) {
                MANUAL_SHOOTER_VEL += 5;
            }
            if (gamepad2.dpad_down) {
                MANUAL_SHOOTER_VEL -= 5;
            }

            // Manual Hood Servo position adjustment
            if (gamepad1.dpad_left && !previousDpadLeft) {
                hoodServoPos = Math.max(MIN_HOOD_POS, hoodServoPos - 0.01);
            }
            if (gamepad1.dpad_right && !previousDpadRight) {
                hoodServoPos = Math.min(MAX_HOOD_POS, hoodServoPos + 0.01);
            }

            MANUAL_SHOOTER_VEL = Math.max(0.0, MANUAL_SHOOTER_VEL);
            targetVelocity = MANUAL_SHOOTER_VEL;
        }

        // Save debouncing button states
        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;
        previousDpadLeft = gamepad1.dpad_left;
        previousDpadRight = gamepad1.dpad_right;

        // Turret Soft Limits
        if (currentAngleDeg >= MAX_TURRET_ANGLE_DEG && turretPower > 0) {
            turretPower = 0.0;
        } else if (currentAngleDeg <= MIN_TURRET_ANGLE_DEG && turretPower < 0) {
            turretPower = 0.0;
        }

        targetVelocity = Math.max(0.0, targetVelocity);
        hoodServoPos = Range.clip(hoodServoPos, MIN_HOOD_POS, MAX_HOOD_POS);

        turretMotor.setPower(turretPower);
        shooter.setVelocity(targetVelocity);
        hoodServo.setPosition(hoodServoPos);

        // ==================== 3. INTAKE, PATHWAY, FEEDER & RAMP ====================
        // Toggle Pathway/Intake with A button
        if (gamepad1.a && !previousA) {
            pathwayOn = !pathwayOn;
        }
        previousA = gamepad1.a;

        if (gamepad1.b) {
            pathway.setPower(-1.0); // Eject / Reverse
        } else if (pathwayOn) {
            pathway.setPower(1.0);
        } else {
            pathway.setPower(0.0);
        }

        // Run Feeder on Left Bumper
        if (gamepad1.left_bumper || gamepad2.left_bumper) {
            feeder.setPower(0.8);
        } else if (gamepad1.left_trigger > 0.1) {
            feeder.setPower(-0.8); // Reverse feeder
        } else {
            feeder.setPower(0.0);
        }

        // Toggle Flower Ramp with X button
        if (gamepad1.x && !previousX) {
            flowerRampUp = !flowerRampUp;
            flowerRampServo.setPosition(flowerRampUp ? FLOWER_UP_POS : FLOWER_DOWN_POS);
        }
        previousX = gamepad1.x;

        // ==================== 4. RGB LED STATUS INDICATOR ====================
        double actualShooterVel = shooter.getVelocity();
        boolean readyToFire = validTarget
                && Math.abs(aimError) <= AIM_DEADBAND_DEG
                && Math.abs(actualShooterVel - targetVelocity) <= 35.0;

        // LED Color Status:
        // Green (0.475)     = Ready & Aimed
        // Blue (0.65)       = Target Visible, Aiming/Revving
        // Yellow (0.388)    = Auto-Aim active, no AprilTag seen
        // Red-Orange (0.30) = Manual / Standby Mode
        if (gamepad1.right_bumper) {
            if (readyToFire) {
                rgbLight.setPosition(0.475); // Green
            } else if (validTarget) {
                rgbLight.setPosition(0.65);  // Blue
            } else {
                rgbLight.setPosition(0.388); // Yellow
            }
        } else {
            rgbLight.setPosition(0.30); // Red-Orange (Manual)
        }

        // ==================== 5. TELEMETRY DIAGNOSTICS & PEDRO POSE ====================
        if (follower != null) {
            tele.addData("Pedro Pose X (in)", "%.2f", follower.pose().x());
            tele.addData("Pedro Pose Y (in)", "%.2f", follower.pose().y());
            tele.addData("Pedro Heading (deg)", "%.1f°", Math.toDegrees(follower.pose().heading()));
        }

        String aimModeString = "MANUAL";
        if (gamepad1.right_bumper) {
            aimModeString = usingLimelight ? "LIMELIGHT VISION" : "ODOMETRY FIELD AIM";
        }

        tele.addData("Aim Mode", aimModeString);
        tele.addData("Target Valid", validTarget);
        tele.addData("READY TO FIRE", readyToFire);
        tele.addData("tx / ty / ta", "%.2f / %.2f / %.2f", tx, ty, ta);
        tele.addData("Est. Distance (in)", "%.1f", distanceIn);
        tele.addData("Target RPM", "%.0f", targetVelocity);
        tele.addData("Actual RPM", "%.0f", actualShooterVel);
        tele.addData("Hood Servo Pos", "%.3f", hoodServoPos);
        tele.addData("Turret Angle (deg)", "%.1f°", currentAngleDeg);
        tele.addData("Pathway Active", pathwayOn);
        tele.addData("Flower Ramp", flowerRampUp ? "UP" : "DOWN");
        tele.update();
    }

    @Override
    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    // Field-Centric Mecanum Drive Helper
    private void fieldCentricDrive(double forward, double strafe, double rotate) {
        double botHeading = (follower != null)
                ? follower.pose().heading()
                : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        // Rotate movement vector by robot heading
        double rotX = strafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
        double rotY = strafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

        // Normalize wheel powers
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rotate), 1.0);

        double leftFrontPower  = (rotY + rotX + rotate) / denominator;
        double rightFrontPower = (rotY - rotX - rotate) / denominator;
        double leftBackPower   = (rotY - rotX + rotate) / denominator;
        double rightBackPower  = (rotY + rotX - rotate) / denominator;

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);
    }
}
