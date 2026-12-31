package org.firstinspires.ftc.teamcode.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "TestSensor", group = "Test")
public class SensorTest extends OpMode {
    private boolean intakeDetection, shooterDetection;
    private double intakeDistance, shooterDistance;
    private RevColorSensorV3 intakeSensor, shooterSensor;

    // Ball counting & timer variables
    private int intakeBallCount = 0;
    private final ElapsedTime intakeTimer = new ElapsedTime();
    private boolean intakeTimerStarted = false;

    private DcMotor pathway;
    public MultipleTelemetry tele = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

    @Override
    public void init() {
        intakeSensor = hardwareMap.get(RevColorSensorV3.class, "intake_sensor");
        shooterSensor = hardwareMap.get(RevColorSensorV3.class, "shooter_sensor");
        pathway = hardwareMap.get(DcMotor.class, "pathway");
        pathway.setDirection(DcMotorSimple.Direction.REVERSE);
        pathway.setPower(1);
        tele.addData("Init: ", "Ready");
    }

    @Override
    public void loop() {

        intakeDistance = intakeSensor.getDistance(DistanceUnit.MM);

        // Check if ball is present at intake sensor (distance <= 41 mm)
        if (!Double.isNaN(intakeDistance) && intakeDistance <= 45.0) {
            intakeDetection = true;

            // Start timer when ball first arrives
            if (!intakeTimerStarted) {
                intakeTimer.reset();
                intakeTimerStarted = true;
            }

            // If ball is detected continuously for >= 250 ms: set ball count to 4 & stop pathway
            if (intakeTimer.milliseconds() >= 75) {
                intakeBallCount = 4;
                pathway.setPower(0.0); // Stop pathway motor
            }

            tele.addData("Intake Distance (mm)", intakeDistance);
            tele.addData("Intake Detected?", true);
            tele.addData("Hold Time (ms)", (int) intakeTimer.milliseconds());
            tele.addData("Intake Ball Count", intakeBallCount);
        } else {
            // Ball cleared / no longer detected: reset timer & turn pathway back ON
            intakeDetection = false;
            intakeTimerStarted = false;
            pathway.setPower(1.0); // Turn pathway motor back ON

            tele.addData("Intake Distance (mm)", Double.isNaN(intakeDistance) ? "Out of Range" : intakeDistance);
            tele.addData("Intake Detected?", false);
            tele.addData("Hold Time (ms)", 0);
            tele.addData("Intake Ball Count", intakeBallCount);
        }

        shooterDistance = shooterSensor.getDistance(DistanceUnit.MM);

        // Check if shooter sensor reading is valid (not NaN or out of range)
        if (!Double.isNaN(shooterDistance)) {
            double distanceMM = shooterDistance;
            shooterDetection = distanceMM <= 30.0; // 30 mm threshold (~1.2 inches)
            tele.addData("Shooter Distance (mm)", distanceMM);
            tele.addData("Shooter Detected?", shooterDetection);
        }

        tele.update();
    }
}
