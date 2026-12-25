//package org.firstinspires.ftc.teamcode.OpModes.Autonomous;
//
//import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
//
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.Servo;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//@Autonomous(name="Two Auton Basic", group="Autonomous")
//public class TwoAutonClass extends LinearOpMode {
//    private ElapsedTime timer;
//    private DcMotor leftFrontDrive = null;
//    private DcMotor rightFrontDrive = null;
//    private DcMotor leftBackDrive = null;
//    private DcMotor rightBackDrive = null;
//    private DcMotorEx shooter = null;
//    private DcMotor intake = null;
//    private DcMotor transfer = null;
//    private DcMotor feeder = null;
//    private Servo hoodServo = null;
//    private double velocity = 1525;
//    public Servo flowerRampServo = null;
//    public double downPos = 0;
//    public double upPos = 0.5;
//
//    @Override
//    public void runOpMode() {
//        timer = new ElapsedTime();
//        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
//        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
//        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
//        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
//        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
//
//        intake = hardwareMap.get(DcMotor.class, "intake");
//        feeder = hardwareMap.get(DcMotor.class, "transfer_two");
//        transfer = hardwareMap.get(DcMotor.class, "transfer");
//
//        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
//        hoodServo.setPosition(0.07);
//        flowerRampServo = hardwareMap.get(Servo.class, "flower_ramp_servo");
//
//        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
//        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
//        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
//        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
//        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
//        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
//
//        leftFrontDrive.setZeroPowerBehavior(BRAKE);
//        rightFrontDrive.setZeroPowerBehavior(BRAKE);
//        leftBackDrive.setZeroPowerBehavior(BRAKE);
//        rightBackDrive.setZeroPowerBehavior(BRAKE);
//
//        feeder.setZeroPowerBehavior(BRAKE);
//        intake.setZeroPowerBehavior(BRAKE);
//        transfer.setZeroPowerBehavior(BRAKE);
//
//        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
//
//        waitForStart();
//        timer.reset();
//        shooter.setVelocity(velocity);
//
//        while (opModeIsActive() && timer.seconds() < 4) {
//            idle();
//            telemetry.addLine("Waiting for Spin Up");
//            telemetry.update();
//        }
//        if (opModeIsActive()) {
////            intake.setPower(1);
////            transfer.setPower(1);
////            feeder.setPower(0.7);
////
////            timer.reset();
////            while(timer.seconds() < 3){
////                idle();
////            }
////
////            feeder.setPower(0);
////
////            //Turn Right
////            leftFrontDrive.setPower(0.5);
////            rightBackDrive.setPower(0.5);
////            rightFrontDrive.setPower(-0.5);
////            leftBackDrive.setPower(-0.5);
////
////            timer.reset();
////
////            while(timer.seconds() < 2){
////                idle();
////            }
////
////            //Forward for Balls on the Side
////            leftFrontDrive.setPower(0.5);
////            rightBackDrive.setPower(0.5);
////            rightFrontDrive.setPower(0.5);
////            leftBackDrive.setPower(0.5);
////
////            timer.reset();
////            while(timer.seconds() < 2.44){
////                idle();
////            }
////
////            leftFrontDrive.setPower(0.25);
////            rightBackDrive.setPower(0.25);
////            rightFrontDrive.setPower(0.25);
////            leftBackDrive.setPower(0.25);
////
////            timer.reset();
////
////            while(timer.seconds() < 1.46){
////                idle();
////            }
////
////            //Backwards after the row of balls on wall
////            leftFrontDrive.setPower(-0.5);
////            rightBackDrive.setPower(-0.5);
////            rightFrontDrive.setPower(-0.5);
////            leftBackDrive.setPower(-0.5);
////
////            timer.reset();
////
////            while(timer.seconds() < 3.17){
////                idle();
////            }
////            intake.setPower(0);
////            transfer.setPower(0);
////
////            //
////            leftFrontDrive.setPower(0.5);
////            rightBackDrive.setPower(0.5);
////            rightFrontDrive.setPower(-0.5);
////            leftBackDrive.setPower(-0.5);
////
////
////
////            timer.reset();
////
////            while(timer.seconds() < 0.375){
////                idle();
////            }
////
////
////
////            leftFrontDrive.setPower(0.75);
////            rightBackDrive.setPower(0.75);
////            rightFrontDrive.setPower(0.75);
////            leftBackDrive.setPower(0.75);
////
////            timer.reset();
////
////            while(timer.seconds() < 5.955){
////                idle();
////            }
//
//            intake.setPower(1);
//            transfer.setPower(1);
//            feeder.setPower(0.8);
//
//            timer.reset();
//
//            while(timer.seconds() < 2){
//                idle();
//            }
//            flowerRampServo.setPosition(downPos);
//
//
//            leftFrontDrive.setPower(-0.5);
//            rightBackDrive.setPower(-0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 1.7){
//                idle();
//            }
//
//            intake.setPower(1);
//
//            leftFrontDrive.setPower(0.5);
//            rightFrontDrive.setPower(0.5);
//            leftBackDrive.setPower(0.5);
//            rightBackDrive.setPower(0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 0.6){
//                idle();
//            }
//
//
//            leftFrontDrive.setPower(0);
//            rightFrontDrive.setPower(0);
//            leftBackDrive.setPower(0);
//            rightBackDrive.setPower(0);
//
//            timer.reset();
//
//            while(timer.seconds() < 3){ ///TODO Change Time
//                idle();
//            }
//            leftFrontDrive.setPower(-0.5);
//            rightFrontDrive.setPower(-0.5);
//            leftBackDrive.setPower(-0.5);
//            rightBackDrive.setPower(-0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 0.6){ ///TODO Change Time
//                idle();
//            }
//
//            flowerRampServo.setPosition(upPos);
//            rightFrontDrive.setPower(0);
//            leftBackDrive.setPower(0);
//
//            leftFrontDrive.setPower(0.5);
//            rightBackDrive.setPower(0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 1.7){
//                idle();
//            }
//
//            leftFrontDrive.setPower(0);
//            rightBackDrive.setPower(0);
//
//
//            transfer.setPower(1);
//            feeder.setPower(0.8);
//
//            timer.reset();
//
//            while(timer.seconds() < 2){ ///TODO Change Time
//                idle();
//            }
//
//
//
//            intake.setPower(0);
//            transfer.setPower(0);
//            feeder.setPower(0);
//
//            leftFrontDrive.setPower(-0.5);
//            rightBackDrive.setPower(-0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 2.1){
//                idle();
//            }
//
//            leftFrontDrive.setPower(-0.5);
//            rightBackDrive.setPower(-0.5);
//            rightFrontDrive.setPower(0.5);
//            leftBackDrive.setPower(0.5);
//
//            timer.reset();
//
//            while(timer.seconds() < 1.6){
//                idle();
//            }
//
//            leftFrontDrive.setPower(0);
//            rightBackDrive.setPower(0);
//            rightFrontDrive.setPower(0);
//            leftBackDrive.setPower(0);
//
//
//            // *test*
//
//            shooter.setPower(0);
//        }
//    }
//}
