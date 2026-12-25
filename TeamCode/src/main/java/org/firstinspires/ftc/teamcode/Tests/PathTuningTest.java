package org.firstinspires.ftc.teamcode.Tests;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "TestPathTuning", group = "Test")
public class PathTuningTest extends OpMode {

    private Follower follower;
    private int currentPathStep = 0;

    private boolean lastA = false;
    private boolean lastB = false;
    private boolean lastX = false;
    private boolean lastY = false;

    // Poses matching TwoTipAutonPath
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(53, 8.6, 270);
    private final Pose shoot1 = poseFactory.of(58, 10.6, 270);
    private final Pose flowerFront1 = poseFactory.of(16.75, 46.75, 180);
    private final Pose flowerCollect1 = poseFactory.of(14.75, 46.75, 180);
    private final Pose shoot2 = poseFactory.of(58, 119, 90);
    private final Pose shoot2Control = poseFactory.of(16.75, 130.75, 0);
    private final Pose flowerFront2 = poseFactory.of(46.75, 124.75, 0);
    private final Pose flowerCollect2 = poseFactory.of(46.75, 122.75, 0);
    private final Pose park = poseFactory.of(7.75, 118.75, 0);

    private String stepDescription = "None (Press A to Start)";

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
    }

    @Override
    public void loop() {
        follower.update();

        // Button Controls:
        // gamepad1.a -> Next Step
        // gamepad1.b -> Previous Step
        // gamepad1.x -> Re-run Current Step
        // gamepad1.y -> Reset Pose to Start

        if (gamepad1.a && !lastA) {
            currentPathStep = (currentPathStep % 10) + 1; // 1 to 10
            runStep(currentPathStep);
        }
        if (gamepad1.b && !lastB) {
            currentPathStep = (currentPathStep <= 1) ? 10 : currentPathStep - 1;
            runStep(currentPathStep);
        }
        if (gamepad1.x && !lastX) {
            runStep(currentPathStep);
        }
        if (gamepad1.y && !lastY) {
            follower.setPose(start);
            currentPathStep = 0;
            stepDescription = "Pose Reset to Start";
        }

        lastA = gamepad1.a;
        lastB = gamepad1.b;
        lastX = gamepad1.x;
        lastY = gamepad1.y;

        // Telemetry Diagnostics
        telemetry.addData("--- CONTROLS ---", "A: Next | B: Prev | X: Re-run | Y: Reset");
        telemetry.addData("Current Step", "%d / 10", currentPathStep);
        telemetry.addData("Description", stepDescription);
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("Is Busy?", follower.isBusy());
        telemetry.addData("Dist Remaining (in)", "%.2f", follower.distanceToEndpoint());
        telemetry.addData("Pose X", "%.2f", follower.pose().x());
        telemetry.addData("Pose Y", "%.2f", follower.pose().y());
        telemetry.addData("Heading (deg)", "%.1f°", Math.toDegrees(follower.pose().heading()));
        telemetry.update();
    }

    private void runStep(int step) {
        Path path = null;

        switch (step) {
            case 1:
                stepDescription = "1: Move to Shoot 1";
                path = Paths.line(start, shoot1).linear(start, shoot1);
                break;
            case 2:
                stepDescription = "2: Move to Flower Ready 1";
                path = Paths.line(shoot1, flowerFront1).linear(shoot1, flowerFront1);
                break;
            case 3:
                stepDescription = "3: Move to Flower Collect 1";
                path = Paths.line(flowerFront1, flowerCollect1).constant(flowerFront1);
                break;
            case 4:
                stepDescription = "4: Back Up 1";
                path = Paths.line(flowerCollect1, flowerFront1).constant(flowerCollect1);
                break;
            case 5:
                stepDescription = "5: Move to Shoot 2";
                path = Paths.curve(flowerFront1, shoot2Control, shoot2).linear(flowerFront1, shoot2);
                break;
            case 6:
                stepDescription = "6: Move to Flower Ready 2";
                path = Paths.line(shoot2, flowerFront2).constant(flowerFront2);
                break;
            case 7:
                stepDescription = "7: Move to Flower Collect 2";
                path = Paths.line(flowerFront2, flowerCollect2).constant(flowerFront2);
                break;
            case 8:
                stepDescription = "8: Back Up 2";
                path = Paths.line(flowerCollect2, flowerFront2).constant(flowerCollect2);
                break;
            case 9:
                stepDescription = "9: Move to Shoot 3 (Flower to Shoot 2)";
                path = Paths.line(flowerFront2, shoot2).constant(flowerFront2);
                break;
            case 10:
                stepDescription = "10: Park";
                path = Paths.line(shoot2, park).constant(park);
                break;
        }

        if (path != null) {
            follower.follow(path);
        }
    }
}
