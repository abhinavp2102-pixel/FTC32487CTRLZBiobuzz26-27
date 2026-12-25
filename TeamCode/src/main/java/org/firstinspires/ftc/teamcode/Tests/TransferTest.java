//package org.firstinspires.ftc.teamcode.Tests;
//
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//
//@TeleOp(name = "TestTransfer",group="Test")
//public class TransferTest extends OpMode {
//
//    private double power;
//    private DcMotorEx transfer;
//
//    // Variables to track the previous state of the buttons for debouncing
//
//    @Override
//    public void init() {
//        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
//        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//
//        // Essential for setVelocity() to work properly using the internal PID coefficients
//        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
//        transfer.setVelocity(0);
//
//        power = 1;
//    }
//
//    @Override
//    public void loop() {
//        // --- BUTTON DEBOUNCING LOGIC ---
//        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed
//        // Save current states for the next loop compariso
//
//        if (gamepad1.a) {
//            power = 1;
//        }
//
//        if (gamepad1.b){
//            power = 0;
//        }
//
//        // --- SAFETY BOUNDS ---
//        // Don't let target velocity drop below 0
//        if (power < 0) {
//            power = 0;
//        }
//
//        // --- APPLY VELOCITY ---
//        transfer.setPower(power);
//
//        // --- TELEMETRY ---
//        // Showing both target vs actual helps you tune or spot a struggling motor
//        telemetry.addData("Power:", power);
//        telemetry.update();
//    }
//}
