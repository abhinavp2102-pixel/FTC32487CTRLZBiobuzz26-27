package org.firstinspires.ftc.teamcode.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@Config
@TeleOp(name = "TestingTurret", group = "Test")
public class TurretTest extends LinearOpMode {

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

    // Limelight Filtering & AprilTag Geometry (Inches & Degrees)
    public static double MIN_TARGET_AREA_TA = 0.15;
    public static double MAX_STALENESS_MS = 150.0;
    public static double LENS_HEIGHT_IN = 14.0;
    public static double APRILTAG_HEIGHT_IN = 36.0;
    public static double LENS_PITCH_DEG = 25.0;

    // --- DISTANCE INTERPOLATION LOOKUP TABLES (Must be sorted low -> high distance) ---
    public static double[] DIST_POINTS_IN     = { 24.0,   48.0,   72.0,   96.0,   120.0 };
    public static double[] SHOOTER_VEL_POINTS = { 1350.0, 1500.0, 1650.0, 1800.0, 1950.0 };
    public static double[] HOOD_POS_POINTS    = { 0.24,   0.36,   0.48,   0.60,   0.72 };

    // Manual Fallback Defaults (Used when not holding Right Bumper)
    public static double MANUAL_SHOOTER_VEL = 1600.0;
    public static double MIN_HOOD_POS = 0.20;
    public static double MAX_HOOD_POS = 0.80;

    // --- HARDWARE ---
    private Limelight3A limelight;
    private DcMotorEx turretMotor;
    private DcMotorEx shooter;
    private DcMotorEx pathway;
    private DcMotorEx feeder;
    private Servo hoodServo;
    private Servo rgbLight;

    // State & Debouncing Variables
    private double targetVelocity = MANUAL_SHOOTER_VEL;
    private double servoPos = 0.24;
    private boolean previousDpadUp = false;
    private boolean previousDpadDown = false;
    private boolean previousDpadRight = false;

    @Override
    public void runOpMode() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        turretMotor = hardwareMap.get(DcMotorEx.class, "turret");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        pathway = hardwareMap.get(DcMotorEx.class, "pathway");
        feeder = hardwareMap.get(DcMotorEx.class, "feeder");
        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
        rgbLight = hardwareMap.get(Servo.class, "rgb_light");

        // Configure Pathway & Feeder
        pathway.setDirection(DcMotorSimple.Direction.REVERSE);
        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
        pathway.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Configure Turret Motor (Ensure turret is centered at 0 deg before Init)
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Configure Shooter Motor
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);

        // Initialize Hood, RGB Light & Limelight
        servoPos = (HOOD_POS_POINTS.length > 0) ? HOOD_POS_POINTS[0] : MIN_HOOD_POS;
        hoodServo.setPosition(servoPos);
        rgbLight.setPosition(0.388); // Yellow default

        limelight.pipelineSwitch(PIPELINE_INDEX);
        limelight.setPollRateHz(100);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        telemetry.addLine("Initialized. Center turret to 0 deg before Start.");
        telemetry.update();

        waitForStart();
        limelight.start();

        while (opModeIsActive()) {
            // Allow live motor direction toggling from FTC Dashboard
            turretMotor.setDirection(INVERT_TURRET_MOTOR
                    ? DcMotorSimple.Direction.REVERSE
                    : DcMotorSimple.Direction.FORWARD);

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

            // --- AUTO-AIM & INTERPOLATION MODE (Hold Right Bumper) ---
            if (gamepad1.right_bumper) {
                LLResult result = limelight.getLatestResult();

                if (result != null
                        && result.isValid()
                        && result.getStaleness() < MAX_STALENESS_MS
                        && result.getTa() >= MIN_TARGET_AREA_TA) {

                    validTarget = true;
                    tx = result.getTx();
                    ty = result.getTy();
                    ta = result.getTa();

                    // 1. Turret Yaw Control using tx
                    // Note: Limelight tx is positive when target is to the RIGHT of crosshair.
                    aimError = tx + CROSSHAIR_BIAS_DEG;
                    if (Math.abs(aimError) > AIM_DEADBAND_DEG) {
                        double pTerm = aimError * TURN_KP;
                        double dTerm = currentVelDegPerSec * TURN_KD;
                        turretPower = Range.clip(pTerm - dTerm, -MAX_TURRET_POWER, MAX_TURRET_POWER);
                    }

                    // 2. AprilTag Distance Calculation using ty
                    double totalAngleRad = Math.toRadians(LENS_PITCH_DEG + ty);
                    double tanAngle = Math.tan(totalAngleRad);
                    if (tanAngle > 0.01) {
                        distanceIn = (APRILTAG_HEIGHT_IN - LENS_HEIGHT_IN) / tanAngle;

                        // 3. Interpolate Shooter Velocity & Hood Position from Distance
                        targetVelocity = interpolate(DIST_POINTS_IN, SHOOTER_VEL_POINTS, distanceIn);
                        servoPos = interpolate(DIST_POINTS_IN, HOOD_POS_POINTS, distanceIn);
                    }
                } else {
                    // --- NO TARGET VISIBLE: Automatically return to Center (0 deg) ---
                    double centerError = 0.0 - currentAngleDeg;
                    if (Math.abs(centerError) > 1.5) {
                        turretPower = Range.clip(centerError * 0.012, -MAX_TURRET_POWER, MAX_TURRET_POWER);
                    }
                }
            } else {
                // --- MANUAL CALIBRATION MODE ---
                turretPower = -gamepad1.right_stick_x * MAX_TURRET_POWER;

                if (gamepad1.dpad_up && !previousDpadUp) {
                    MANUAL_SHOOTER_VEL += 5;
                }
                if (gamepad1.dpad_down && !previousDpadDown) {
                    MANUAL_SHOOTER_VEL -= 5;
                }
                if (gamepad1.dpad_right && !previousDpadRight) {
                    MANUAL_SHOOTER_VEL = 0;
                }
                if (gamepad1.a) {
                    servoPos += 0.005;
                }
                if (gamepad1.b) {
                    servoPos -= 0.005;
                }

                MANUAL_SHOOTER_VEL = Math.max(0.0, MANUAL_SHOOTER_VEL);
                targetVelocity = MANUAL_SHOOTER_VEL;
            }

            // Save button states for debouncing
            previousDpadUp = gamepad1.dpad_up;
            previousDpadDown = gamepad1.dpad_down;
            previousDpadRight = gamepad1.dpad_right;

            // --- SAFETY BOUNDS ---
            if (currentAngleDeg >= MAX_TURRET_ANGLE_DEG && turretPower > 0) {
                turretPower = 0.0;
            } else if (currentAngleDeg <= MIN_TURRET_ANGLE_DEG && turretPower < 0) {
                turretPower = 0.0;
            }

            targetVelocity = Math.max(0.0, targetVelocity);
            servoPos = Range.clip(servoPos, MIN_HOOD_POS, MAX_HOOD_POS);

            // --- APPLY OUTPUTS ---
            turretMotor.setPower(turretPower);
            shooter.setVelocity(targetVelocity);
            hoodServo.setPosition(servoPos);

            // Pathway is ALWAYS ON while active
            pathway.setPower(1.0);

            // Hold LEFT BUMPER to activate Feeder motor
            feeder.setPower(gamepad1.left_bumper ? 0.8 : 0.0);

            // --- TELEMETRY & RGB LIGHT CONTROL ---
            double actualShooterVel = shooter.getVelocity();
            boolean readyToFire = validTarget
                    && Math.abs(aimError) <= AIM_DEADBAND_DEG
                    && Math.abs(actualShooterVel - targetVelocity) <= 35.0;

            // Set RGB Light Status Color:
            // Green (0.475)      = Ready & Aimed
            // Blue (0.65)        = Target Visible, Aiming/Speeding up
            // Yellow (0.388)     = Can't see AprilTag
            // Red-Orange (0.30)  = Manual / Error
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

            telemetry.addData("Mode", gamepad1.right_bumper ? "AUTO-AIM (APRILTAG)" : "MANUAL");
            telemetry.addData("Valid Target", validTarget);
            telemetry.addData("READY TO FIRE", readyToFire);
            telemetry.addData("tx / ty / ta", "%.2f / %.2f / %.2f", tx, ty, ta);
            telemetry.addData("Est. Distance (in)", "%.1f", distanceIn);
            telemetry.addData("Target / Actual Vel", "%.0f / %.0f", targetVelocity, actualShooterVel);
            telemetry.addData("Hood Servo Pos", "%.3f", servoPos);
            telemetry.addData("Turret Angle (deg)", "%.1f", currentAngleDeg);
            telemetry.update();
        }

        limelight.stop();
    }

    private double interpolate(double[] xPoints, double[] yPoints, double x) {
        if (xPoints == null || yPoints == null) return 0.0;
        int n = Math.min(xPoints.length, yPoints.length);
        if (n == 0) return 0.0;
        if (n == 1 || x <= xPoints[0]) return yPoints[0];
        if (x >= xPoints[n - 1]) return yPoints[n - 1];

        for (int i = 0; i < n - 1; i++) {
            if (x >= xPoints[i] && x <= xPoints[i + 1]) {
                double span = xPoints[i + 1] - xPoints[i];
                if (span <= 0.0) return yPoints[i];
                double ratio = (x - xPoints[i]) / span;
                return yPoints[i] + ratio * (yPoints[i + 1] - yPoints[i]);
            }
        }
        return yPoints[n - 1];
    }
}
