package org.firstinspires.ftc.teamcode.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "TestSensor",group="Test")
public class SensorTest extends OpMode {
    private boolean detection;
    private double intakeDistance, shooterDistance;
    private RevColorSensorV3 intakeSensor, shooterSensor;
    public MultipleTelemetry tele= new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    @Override
    public void init() {
        intakeSensor = hardwareMap.get(RevColorSensorV3.class, "intake_sensor");
        shooterSensor = hardwareMap.get(RevColorSensorV3.class, "shooter_sensor");
        tele.addData("Init: ", "Ready");
    }

    @Override
    public void loop() {

        intakeDistance = intakeSensor.getDistance(DistanceUnit.MM);

        // Check if sensor reading is valid (not NaN or out of range)
        if (!Double.isNaN(intakeDistance)) {
            double distanceMM = intakeDistance;
//          detection = distanceMM <= 15; // 50 mm threshold (~2 inches)
            tele.addData("Intake Distance (mm)", distanceMM);
//            telemetry.addData("Detected?", detection);
        }

        shooterDistance = shooterSensor.getDistance(DistanceUnit.MM);

        // Check if sensor reading is valid (not NaN or out of range)
        if (!Double.isNaN(shooterDistance)) {
            double distanceMM = shooterDistance;
//          detection = distanceMM <= 15; // 50 mm threshold (~2 inches)
            tele.addData("Shooter Distance (mm)", distanceMM);
//            telemetry.addData("Detected?", detection);
        }

        tele.update();
    }
}
