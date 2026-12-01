package org.firstinspires.ftc.teamcode.RobotCoreClasses;

import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLStatus;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;


public class Subsystems { // fill out all subsystems

    private final RobotHardwareMap robot;

    public Subsystems (RobotHardwareMap robot){
        this.robot = robot;
    }

    public boolean resetMaster () {
        robot.intake.setPower(0);
        robot.shooter.setPower(0);
        robot.transfer.setPower(0);
        robot.blockerServo.setPosition(robot.blockPos);
        return true;
    }

    // *INTAKE*
    public Command intakeOn() {
        return Command.build()
                .setStart(() -> robot.intake.setPower(1));
    }
    public Command intakeReverse() {
        return Command.build()
                .setStart(() -> robot.intake.setPower(-1));
    }
    public Command intakeOff() {
        return Command.build()
                .setStart(() -> robot.intake.setPower(0));
    }

    // *SHOOTER*
    public Command shooterOn(double target) {
        return Command.build()
                .setStart(() -> robot.shooter.setVelocity(28*target)); // 28 ticks per rotation
    }
    public Command shooterOff() {
        return Command.build()
                .setStart(() -> robot.shooter.setVelocity(0));
    }

    // *TRANSFER*
    public Command transferOn() {
        return Command.build()
                .setStart(() -> robot.transfer.setPower(1));
    }
    public Command transferOff() {
        return Command.build()
                .setStart(() -> robot.transfer.setPower(0));
    }

    // *BLOCKER SERVO*
    public Command blockTurret() {
        return Command.build()
                .setStart(() -> robot.blockerServo.setPosition(robot.blockPos));
    }

    public Command openTurret() {
        return Command.build()
                .setStart(() -> robot.blockerServo.setPosition(robot.openPos));
    }



    // *COMPOUND COMMANDS*

    public Command shoot() {
        return sequential(
           openTurret(),
           waitMs(500),
           transferOn()
        );
    }

    public Command stopShoot() {
        return sequential(
                transferOff(),
                waitMs(500),
                blockTurret()
        );
    }

    // *GETTER METHODS*

    public boolean ballDetected() {
        return robot.transferSensor != null && robot.transferSensor.getDistance(DistanceUnit.MM) < robot.openDistance;
    }

    public void updateNumBalls() { // To be looped
        boolean currentlyDetected = ballDetected();

        if (currentlyDetected && !robot.lastBallDetected) {
            robot.ballCount++;
        }

        robot.lastBallDetected = currentlyDetected;
    }

    public int getNumBalls() { // Returns number of balls stored
        return robot.ballCount;
    }

    public void resetBallCount (int resetNum) { // Should be 4 or 0;
        robot.ballCount = resetNum;
    }

    // *LIMELIGHT METHODS AND COMMANDS*

    public boolean hasTarget() {
        if (robot.limelight == null) return false;
        LLResult result = robot.limelight.getLatestResult();
        return result != null && result.isValid();
    }

    public double getTargetTx() {
        if (!hasTarget()) return 0.0;
        return robot.limelight.getLatestResult().getTx();
    }

    public double getTargetTy() {
        if (!hasTarget()) return 0.0;
        return robot.limelight.getLatestResult().getTy();
    }

    public Pose3D getBotPose3D() {
        if (!hasTarget()) return null;
        return robot.limelight.getLatestResult().getBotpose();
    }

    public void setLimelightPipeline(int pipelineIndex) {
        if (robot.limelight != null) {
            robot.limelight.pipelineSwitch(pipelineIndex);
        }
    }

    /*
    Limelight Pipelines:
    Pipeline 0 -> BlueAlliance, ID 39
    Pipeline 1 -> BlueAlliance, ID 43
    Pipeline 2 -> RedAlliance, ID 35
    Pipeline 3 -> RedAlliance, ID 31
    */


}
