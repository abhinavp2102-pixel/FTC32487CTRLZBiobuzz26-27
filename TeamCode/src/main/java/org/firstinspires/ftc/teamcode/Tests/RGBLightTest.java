package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "RGBLightTest", group = "Test")
public class RGBLightTest extends OpMode {
    private Servo rgbLight;
    private double pos = 0.0;
    private double direction = 1.0;
    private final double speed = 0.002;

    @Override
    public void init() {
        rgbLight = hardwareMap.get(Servo.class, "rgb_light");
        rgbLight.setPosition(pos);
    }

    @Override
    public void loop() {
        pos += direction * speed;

        if (pos >= 1.0) {
            pos = 1.0;
            direction = -1.0;
        } else if (pos <= 0.0) {
            pos = 0.0;
            direction = 1.0;
        }

        rgbLight.setPosition(pos);

        telemetry.addData("Position (0.0 - 1.0)", String.format("%.3f", pos));
        telemetry.addData("Sweep Direction", direction > 0 ? "Up (0 -> 1)" : "Down (1 -> 0)");
        telemetry.update();
    }
}