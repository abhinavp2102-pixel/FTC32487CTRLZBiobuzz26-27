package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp(name = "TestLimelight",group="Test")
public class LimelightTest extends OpMode {

    public Limelight3A limelight = null;

    private int index = 0;

    public Servo light;
    private float currentColor;

    private boolean lastDpadUp = false;

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();

        light = hardwareMap.get(Servo.class, "rgb_light");

    }

    @Override
    public void loop() {

        if (gamepad1.dpad_up && !lastDpadUp) {
            index += 1;
            if (index > 3) index = 0;
            setLimelightPipeline(index);
        }

        lastDpadUp = gamepad1.dpad_up;

        if (hasTarget()) light.setPosition(0.45);
        else light.setPosition(0.75);

        telemetry.addData("Light?:","%s",light != null, light.getPosition());
        telemetry.addData("X Error: ", getTargetTx());
        telemetry.addData("Y Error: ", getTargetTy());
        telemetry.addData("Scale Error: ", getTargetTa());

        displayPipeline();

    }

    @Override
    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    public boolean hasTarget() {
        if (limelight == null) return false;
        LLResult result = limelight.getLatestResult();
        return result != null && result.isValid();
    }

    public double getTargetTx() {
        if (!hasTarget()) return 0.0;
        return limelight.getLatestResult().getTx();
    }

    public double getTargetTy() {
        if (!hasTarget()) return 0.0;
        return limelight.getLatestResult().getTy();
    }

    public double getTargetTa() {
        if (!hasTarget()) return 0.0;
        return limelight.getLatestResult().getTa();
    }

    public Pose3D getBotPose3D() {
        if (!hasTarget()) return null;
        return limelight.getLatestResult().getBotpose();
    }

    public void setLimelightPipeline(int pipelineIndex) {
        if (limelight != null) {
            limelight.pipelineSwitch(pipelineIndex);
        }
    }

    /*
    Limelight Pipelines:
    Pipeline 0 -> BlueAlliance, ID 39
    Pipeline 1 -> BlueAlliance, ID 43
    Pipeline 2 -> RedAlliance, ID 35
    Pipeline 3 -> RedAlliance, ID 31
    */

    String details;
    public void displayPipeline () {

        details = "NA";

        if (index == 0) details = "BlueAlliance, ID 39";
        if (index == 1) details = "BlueAlliance, ID 43";
        if (index == 2) details = "RedAlliance, ID 35";
        if (index == 3) details = "RedAlliance, ID 31";

        telemetry.addData("Pipeline: ", "%s (Index: %d)", details, index);
    }
}
