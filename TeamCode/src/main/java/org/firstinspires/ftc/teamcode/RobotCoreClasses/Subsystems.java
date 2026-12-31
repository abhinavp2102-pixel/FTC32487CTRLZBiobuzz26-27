package org.firstinspires.ftc.teamcode.RobotCoreClasses;

import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;


public class Subsystems { // fill out all subsystems

    public double hoodPos = 0.08;
    public boolean lastTransferDetected = false;
    public boolean isShooterReady = false;
    public boolean lastShooterDetected = false;
    public int ballCount = 0; // uses both Transfer and Shooter sensors.

    private final ElapsedTime intakeHoldTimer = new ElapsedTime();
    private boolean intakeHoldTimerStarted = false;

    private final RobotHardwareMap robot;

    public Subsystems (RobotHardwareMap robot){
        this.robot = robot;
    }

    public boolean resetMaster () {
        robot.pathway.setPower(0);
        robot.shooter.setPower(0);
        return true;
    }

    // *INTAKE*
    public Command intakeOn() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(1))
                .setDone(() -> true);
    }
    public Command intakeReverse() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(-0.5))
                .setDone(() -> true);
    }
    public Command intakeOff() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(0))
                .setDone(() -> true);
    }


    // *SHOOTER*
    public Command shooterOn(double target) {
        return Command.build()
                .setStart(() -> robot.shooter.setVelocity(target))
                .setDone(() -> true);
    }
    public Command shooterOff() {
        return Command.build()
                .setStart(() -> robot.shooter.setVelocity(0))
                .setDone(() -> true);
    }

    // *TRANSFER / PATHWAY*
    public Command transferOn() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(0.75))
                .setDone(() -> true);
    }
    public Command transferOff() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(0))
                .setDone(() -> true);
    }
    public Command transferReverse() {
        return Command.build()
                .setStart(() -> robot.pathway.setPower(-1))
                .setDone(() -> true);
    }

    // *FEEDER*
    public Command feederOn() {
        return Command.build()
                .setStart(() -> robot.feeder.setPower(0.7))
                .setDone(() -> true);
    }
    public Command feederOff() {
        return Command.build()
                .setStart(() -> robot.feeder.setPower(0))
                .setDone(() -> true);
    }
    public Command feederReverse() {
        return Command.build()
                .setStart(() -> robot.feeder.setPower(-1))
                .setDone(() -> true);
    }

    // *FLOWER RAMP SERVO*
    public Command flowerDown() {
        return Command.build()
                .setStart(() -> robot.flowerRampServo.setPosition(RobotHardwareMap.DOWN_POS))
                .setDone(() -> true);
    }

    public Command flowerUp() {
        return Command.build()
                .setStart(() -> robot.flowerRampServo.setPosition(RobotHardwareMap.UP_POS))
                .setDone(() -> true);
    }

    // *HOOD SERVO*
    public Command hoodUp() {
        return Command.build()
                .setStart(() -> robot.hoodServo.setPosition(0.035))
                .setDone(() -> true);
    }

    public Command rgbLight(int color) {
        double targetColor;
        switch (color) {
            case 0:
                targetColor = 0.29;
                break; // red
            case 1:
                targetColor = 0.475;
                break; // green
            case 2:
                targetColor = 0.388;
                break; // yellow
            case 3:
                targetColor = 0.65;
                break; // blue
            default:
                targetColor = 0.65;
                break; // default blue

        }
        return Command.build()
                .setStart(() -> robot.rgbLight.setPosition(targetColor))
                .setDone(() -> true);
    }


    // *COMPOUND COMMANDS*
    public boolean isShooting = false;

    public Command spinUp() { return shooterOn(RobotHardwareMap.BASE_VELOCITY); }
    public Command resetAll() {
        return sequential(
          intakeOff(),
          transferOff(),
          feederOff(),
          shooterOff(),
          flowerUp()
        );
    }
    public Command stopSpin() {
        return shooterOff();
    }
    public Command shoot() {
        return sequential(
                Command.build().setStart(() -> isShooting = true).setDone(() -> true),
                intakeOn(),
                transferOn(),
                feederOn()
        );
    }

    public Command stopShoot() {
        return sequential(
                feederOff(),
                intakeOff(),
                transferOff(),
                Command.build().setStart(() -> isShooting = false).setDone(() -> true)
        );
    }

    public Command ejectBalls() {
        return sequential(
                intakeReverse(),
                transferReverse(),
                feederReverse(),
                waitMs(500),
                pathwayOff()
        );
    }

    public Command pathwayOn() {
        return sequential(
                intakeOn(),
                transferOn()
        );
    }

    public Command pathwayOff() {
        return sequential(
                intakeOff(),
                transferOff()
        );
    }


    // *GETTER METHODS*

    public boolean ballPassed() {
        return robot.intakeSensor != null && robot.intakeSensor.getDistance(DistanceUnit.MM) < RobotHardwareMap.OPEN_TRANSFER_DISTANCE;
    }

    public boolean ballAtShooter() {
        return robot.shooterSensor != null && robot.shooterSensor.getDistance(DistanceUnit.MM) < RobotHardwareMap.OPEN_SHOOTER_DISTANCE;
    }

    public void updateNumBalls() {
        boolean currentlyTransfer = ballPassed();
        boolean currentlyShooter = ballAtShooter();

        // 1. Intake sensor hold timer (>= 75 ms -> ballCount = 4, stop pathway)
        if (currentlyTransfer) {
            if (!intakeHoldTimerStarted) {
                intakeHoldTimer.reset();
                intakeHoldTimerStarted = true;
            }
            if (intakeHoldTimer.milliseconds() >= 75.0) {
                ballCount = 4;
                robot.pathway.setPower(0); // Auto-stop pathway when full
            }
        } else {
            intakeHoldTimerStarted = false;
        }

        // 2. Ball entered transfer -> Increment
        if (currentlyTransfer && !lastTransferDetected) {
            ballCount++;
        }

        // 3. Guarantee at least 1 ball if sitting at shooter
        if (currentlyShooter) {
            ballCount = Math.max(1, ballCount);
        }

        // 4. Ball left the shooter -> Decrement
        if (isShooting && !currentlyShooter && lastShooterDetected) {
            ballCount = Math.max(0, ballCount - 1);
        }

        lastTransferDetected = currentlyTransfer;
        lastShooterDetected = currentlyShooter;
    }

    public int getNumBalls() { // Returns number of balls stored
        return ballCount;
    }

    public void resetBallCount (int resetNum) { // Should be 4 or 0;
        ballCount = resetNum;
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
