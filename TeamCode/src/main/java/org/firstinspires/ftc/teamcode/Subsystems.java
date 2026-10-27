package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.*;


public class Subsystems { // fill out all subsystems

    private final RobotHardwareMap robot;
    public Intake intake;
    public Outtake outtake;
    public Transfer transfer;
    public Limelight limelight;

    public Subsystems (RobotHardwareMap robot){
        this.robot = robot;
    }

    public boolean resetMaster () {
        intake.off();
        outtake.off();
        limelight.reset(); // change limelight to commands
        transfer.off();

        return true;
    }
    public class Intake {
        RobotHardwareMap motors;
        public Intake (RobotHardwareMap robot) {
            motors=robot;
        }
        public Command on() {
            return Command.build()
                    .setStart(() -> motors.intake.setPower(1));
        }
        public Command off() {
            return Command.build()
                    .setStart(() -> motors.intake.setPower(0));
        }
    }
    public class Outtake {
        RobotHardwareMap motors;
        public Outtake (RobotHardwareMap robot) {
            motors=robot;
        }
        public Command on(double target) {
            return Command.build()
                    .setStart(() -> motors.shooter.setVelocity(28*target)); // 28 ticks per rotation
        }
        public Command off() {
            return Command.build()
                    .setStart(() -> motors.shooter.setVelocity(0));
        }
    }
    public class Transfer {
        RobotHardwareMap motors;
        public Transfer (RobotHardwareMap robot) {
            motors=robot;
        }
        public Command on() {
            return Command.build()
                    .setStart(() -> motors.transfer.setPower(1));
        }
        public Command off() {
            return Command.build()
                    .setStart(() -> motors.transfer.setPower(0));
        }
    }
    public class Limelight {
        public void reset () {
            // add servos
        }
    }

}
