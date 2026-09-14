package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class Subsystems { // fill out all subsystems
    public Intake intake;
    public Outtake outtake;
    public Limelight limelight;

    public Subsystems (HardwareMap hardwareMap){
        intake = new Intake();
        outtake = new Outtake();
        limelight = new Limelight();
    }

    public boolean resetMaster () {
        intake.reset();
        outtake.reset();
        limelight.reset();

        return true;
    }
    public class Intake {
        public void startIntake () {

        }
        public void reset () {

        }
    }
    public class Outtake {
        public void startOuttake () {

        }
        public void reset () {
        }
    }
    public class Limelight {
        public void reset () {

        }
    }

}
