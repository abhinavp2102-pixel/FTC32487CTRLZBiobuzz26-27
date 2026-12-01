package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "TestSensor",group="Test")
public class SensorTest extends OpMode {

    private boolean detection;
    private double rawDistance;
    private double distance;
    private DistanceSensor sensor;

    // Variables to track the previous state of the buttons for debouncing

    @Override
    public void init() {
        sensor = hardwareMap.get(DistanceSensor.class, "transfer_sensor");
    }

    @Override
    public void loop() {

        rawDistance = sensor.getDistance(DistanceUnit.MM);

        // Check if sensor reading is valid (not NaN or out of range)
        if (!Double.isNaN(rawDistance)) {
            double distanceMM = Math.round(rawDistance);
            detection = distanceMM <= 15; // 50 mm threshold (~2 inches)

            telemetry.addData("Distance (mm)", distanceMM);
            telemetry.addData("Detected?", detection);
        } else {
            telemetry.addData("Distance (mm)", "Out of Range");
            telemetry.addData("Detected?", false);
        }

    }
}
