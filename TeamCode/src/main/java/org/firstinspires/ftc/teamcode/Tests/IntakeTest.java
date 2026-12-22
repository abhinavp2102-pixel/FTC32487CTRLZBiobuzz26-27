//package org.firstinspires.ftc.teamcode.Tests;
//
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//
//@TeleOp(name = "TestIntake",group="Test")
//public class IntakeTest extends OpMode {
//
//    private double intakePower;
//    private DcMotorEx intake;
//
//    private double transferPower;
//    private DcMotorEx transfer;
//
//    private DcMotorEx feeder;
//
//    // Variables to track the previous state of the buttons for debouncing
//
//    @Override
//    public void init() {
//        intake = hardwareMap.get(DcMotorEx.class, "intake");
//        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
//        feeder = hardwareMap.get(DcMotorEx.class, "feeder");
//        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//
//        // Essential for setVelocity() to work properly using the internal PID coefficients
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        intake.setVelocity(0);
//
//        intakePower = 0;
//        transferPower = 0;
//    }
//
//    @Override
//    public void loop() {
//        // --- BUTTON DEBOUNCING LOGIC ---
//        // (gamepad1.dpad_up && !previousDpadUp) is true ONLY on the exact frame the button is pressed
//        // Save current states for the next loop compariso
//
//        if (gamepad1.a) {
//            intakePower = 1;
//        }
//
//        if (gamepad1.b){
//            intakePower = 0;
//        }
//
//        if (gamepad1.x) {
//            intakePower = -1;
//        }
//
//        if (gamepad1.dpad_up) {
//            transferPower = 1;
//        }
//
//        if (gamepad1.dpad_down){
//            transferPower = 0;
//        }
//
//        if (gamepad1.dpad_right) {
//            feeder.setPower(1);
//        }
//
//        if (gamepad1.dpad_left) {
//            feeder.setPower(0);
//        }
//
//
//        // --- SAFETY BOUNDS ---
//        // Don't let target velocity drop below 0
//        if (intakePower < 0) {
//            intakePower = 0;
//        }
//
//        if (transferPower < 1) {
//            transferPower = 0;
//        }
//
//
//        // --- APPLY VELOCITY ---
//        intake.setPower(intakePower);
//        transfer.setPower(transferPower);
//
//        // --- TELEMETRY ---
//        // Showing both target vs actual helps you tune or spot a struggling motor
//        telemetry.addData("Intake Power:", intakePower);
//        telemetry.addData("Transfer Power:", transferPower);
//        telemetry.update();
//    }
//}
