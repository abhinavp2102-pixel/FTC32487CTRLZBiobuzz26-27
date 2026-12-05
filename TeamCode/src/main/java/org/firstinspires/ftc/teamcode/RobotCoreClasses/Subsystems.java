package org.firstinspires.ftc.teamcode.RobotCoreClasses;

import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import com.qualcomm.hardware.limelightvision.LLResult;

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

    // *FLOWER RAMP SERVO*
    public Command down() {
        return Command.build()
                .setStart(() -> robot.flowerRampServo.setPosition(robot.downPos));
    }

    public Command up() {
        return Command.build()
                .setStart(() -> robot.flowerRampServo.setPosition(robot.upPos));
    }



    // *COMPOUND COMMANDS*
    public boolean isShooting = false;
    public Command shoot() {
        return sequential(
                Command.build().setStart(() -> isShooting = true),
           openTurret(),
           waitMs(500),
           transferOn()
        );
    }

    public Command stopShoot() {
        return sequential(
                transferOff(),
                waitMs(500),
                blockTurret(),
                Command.build().setStart(() -> isShooting = false)
        );
    }

    // *GETTER METHODS*

    public boolean ballPassed() {
        return robot.transferSensor != null && robot.transferSensor.getDistance(DistanceUnit.MM) < robot.openTransferDistance;
    }

    public boolean ballAtShooter() {
        return robot.shooterSensor != null && robot.shooterSensor.getDistance(DistanceUnit.MM) < robot.openShooterDistance;
    }

    public void updateNumBalls() {
        boolean currentlyTransfer = ballPassed();
        boolean currentlyShooter = ballAtShooter();

        // 1. Ball entered transfer -> Increment
        if (currentlyTransfer && !robot.lastTransferDetected) {
            robot.ballCount++;
        }

        // 2. Guarantee at least 1 ball if sitting at shooter
        if (currentlyShooter) {
            robot.ballCount = Math.max(1, robot.ballCount);
        }

        // 3. Ball left the shooter -> Decrement (Optional)
        if (isShooting && !currentlyShooter && robot.lastShooterDetected) {
            robot.ballCount = Math.max(0, robot.ballCount - 1);
        }

        robot.lastTransferDetected = currentlyTransfer;
        robot.lastShooterDetected = currentlyShooter;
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
