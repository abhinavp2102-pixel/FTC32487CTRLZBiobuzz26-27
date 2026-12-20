package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TestRGBLight", group = "Test")
public class RGBLightTest extends OpMode {
    private Servo rgbLight;

    public enum STATES {
        ERROR,
        READY,
        LESS_BALLS,
        NOT_AIMED,
    }

    private STATES states;

    @Override
    public void init() {
        rgbLight = hardwareMap.get(Servo.class, "rgb_light");

        states = STATES.NOT_AIMED;

    }

    @Override
    public void loop() {

       if (gamepad1.a) switchStates(STATES.ERROR);
       else if (gamepad1.b) switchStates(STATES.READY);
       else if (gamepad1.x) switchStates(STATES.NOT_AIMED);
       else if (gamepad1.y) switchStates(STATES.LESS_BALLS);

       updateLED();
       telemetry.update();
    }

    public void switchStates(STATES targetState) {
        states = targetState;
    }

    private void updateLED () {

        if (states != null) {
            switch (states) {
                case ERROR:
                    telemetry.addData("Expected Color:", "Red, Error");
                    rgbLight.setPosition(0.277);
                    break;
                case READY:
                    telemetry.addData("Expected Color:", "Green, Ready");
                    rgbLight.setPosition(0.475);
                    break;
                case LESS_BALLS:
                    telemetry.addData("Expected Color:", "Yellow, Less Balls");
                    rgbLight.setPosition(0.388);
                    break;
                case NOT_AIMED:
                    telemetry.addData("Expected Color:", "Blue, Aiming");
                    rgbLight.setPosition(0.611);
                    break;
            }
        } else {
            telemetry.addData("Expected Color:", "Red, Error");
            rgbLight.setPosition(0.277);
        }
    }
}