package org.firstinspires.ftc.teamcode.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "TestSensor",group="Test")
public class SensorTest extends OpMode {
    private boolean detection;
    private double distance;
    private RevColorSensorV3 sensor;
    public MultipleTelemetry tele= new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    @Override
    public void init() {
        sensor = hardwareMap.get(RevColorSensorV3.class, "intake_sensor");
        tele.addData("Init: ", "Ready");
    }

    @Override
    public void loop() {

        distance = sensor.getDistance(DistanceUnit.MM);

        // Check if sensor reading is valid (not NaN or out of range)
        if (!Double.isNaN(distance)) {
            double distanceMM = distance;
//          detection = distanceMM <= 15; // 50 mm threshold (~2 inches)
            tele.addData("Distance (mm)", distanceMM);
//            telemetry.addData("Detected?", detection);
        }
    }
}
