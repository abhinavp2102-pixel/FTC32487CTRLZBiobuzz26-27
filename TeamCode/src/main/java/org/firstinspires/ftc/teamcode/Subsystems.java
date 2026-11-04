package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.*;


public class Subsystems { // fill out all subsystems

    private final RobotHardwareMap robot;

    public Subsystems (RobotHardwareMap robot){
        this.robot = robot;
    }

    public boolean resetMaster () {
        intakeOff();
        shooterOff();
        limelightReset();
        blockerReset();
        transferOff();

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

    // *LIMELIGHT SERVO*
    public Command limelightReset () {
        return Command.build()
                .setStart(() -> robot.limelightServo.setPosition(robot.limelightUp));
    }

    // *BLOCKER SERVO*
    public Command blockerReset () {
        return Command.build()
                .setStart(() -> robot.blockerServo.setPosition(1));
    }

}
