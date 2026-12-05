package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "IntakeandTransferTest",group="Test")
public class IntakeandTransferTest extends OpMode {
    private DcMotor intake;
    private DcMotor transfer1;
    private DcMotor transfer2;
    // Variables to track the previous state of the buttons for debouncing

    @Override
    public void init() {
        transfer1 = hardwareMap.get(DcMotor.class, "transfer1");
        transfer1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        transfer1.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer1.setPower(0);

        transfer2 = hardwareMap.get(DcMotor.class, "transfer2");
        transfer2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        transfer2.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer2.setPower(0);

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Essential for setVelocity() to work properly using the internal PID coefficients
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setPower(0);
    }

    @Override
    public void loop() {
        // --- BUTTON DEBOUNCING LOGIC ---
        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed
        // Save current states for the next loop compariso

        if (gamepad1.aWasPressed()) {
            transfer1.setPower(1);
        }

        if (gamepad1.bWasPressed()){
            transfer1.setPower(0);
        }
        if(gamepad1.xWasPressed()){
            transfer1.setPower(-1);
        }

        if (gamepad2.aWasPressed()) {
            transfer2.setPower(1);
        }

        if (gamepad2.bWasPressed()){
            transfer2.setPower(0);
        }
        if(gamepad2.xWasPressed()){
            transfer2.setPower(-1);
        }

        if (gamepad1.dpadUpWasPressed()) {
            intake.setPower(1);
        }

        if (gamepad2.dpadRightWasPressed()){
            intake.setPower(0);
        }
        if(gamepad2.dpadDownWasPressed()){
            intake.setPower(-1);
        }

        // --- TELEMETRY ---
        // Showing both target vs actual helps you tune or spot a struggling motor
        telemetry.addData("Intake Motor Power: ", Math.abs(intake.getPower()));
        telemetry.addData("First Transfer Row Motor Power: ", Math.abs(transfer1.getPower()));
        telemetry.addData("Second Transfer Row Motor Power: ", Math.abs(transfer2.getPower()));
        telemetry.update();
    }
}
