//package org.firstinspires.ftc.teamcode.Tests;
//
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//
//@TeleOp(name = "PathwayIntake",group="Test")
//public class PathwayTest extends OpMode {
//
//    private double power;
//    private DcMotorEx intake;
//
//    // Variables to track the previous state of the buttons for debouncing
//
//    @Override
//    public void init() {
//        intake = hardwareMap.get(DcMotorEx.class, "intake");
//        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//
//        // Essential for setVelocity() to work properly using the internal PID coefficients
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        intake.setVelocity(0);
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
//        if (gamepad1.x) {
//            power = -1;
//        }
//
//        // --- SAFETY BOUNDS ---
//        // Don't let target velocity drop below 0
//        if (power < 0) {
//            power = 0;
//        }
//
//        // --- APPLY VELOCITY ---
//        intake.setPower(power);
//
//        // --- TELEMETRY ---
//        // Showing both target vs actual helps you tune or spot a struggling motor
//        telemetry.addData("Power:", power);
//        telemetry.update();
//    }
//}
